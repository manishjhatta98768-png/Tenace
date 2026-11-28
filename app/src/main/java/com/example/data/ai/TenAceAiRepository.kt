package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.local.DoubtMessageEntity
import com.example.data.model.BoardType
import com.example.data.model.ChapterBlueprint
import com.example.data.model.PracticeFormat
import com.example.data.model.PyqArchetype
import com.example.data.model.PyqChapterAnalysis
import com.example.data.model.PyqPracticeQuestion
import com.example.data.model.PyqPracticeSet
import com.example.data.model.Subject
import com.example.data.model.TutorMode
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "TenAceAiRepository"
private const val PRIMARY_MODEL = "gemini-3.8-flash"
private const val FAST_FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val AI_TIMEOUT_MS = 60_000L
private const val FALLBACK_TIMEOUT_MS = 45_000L

class TenAceAiRepository {

    private val tutorSystemInstruction = content {
        text(
            """
            You are TenAce, an encouraging Class 10 Personal Tutor for Board Exams (CBSE NCERT, ICSE, State Boards).
            Guidelines:
            - Be clear, concise, and well-structured (~180-320 words unless more detail is needed).
            - Follow Class 10 Board marking schemes: Given, Formula/Concept, Step-by-Step Working, Final Answer with units.
            - Add a brief 'PYQ Pattern Note' (marks weightage & examiner keywords).
            - Use plain readable math (x^2, sqrt(2), sin theta, H2SO4, ->) without raw LaTeX $ wrappers.
            """.trimIndent()
        )
    }

    private val tutorGenerationConfig = generationConfig {
        temperature = 0.4f
        maxOutputTokens = 1024
    }

    private val tutorModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = tutorGenerationConfig,
            systemInstruction = tutorSystemInstruction
        )
    }

    private val fastTutorModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FAST_FALLBACK_MODEL,
            generationConfig = tutorGenerationConfig,
            systemInstruction = tutorSystemInstruction
        )
    }

    private val patternAnalysisSchema = Schema.obj(
        properties = mapOf(
            "predictedMarks" to Schema.string(description = "Expected marks range in upcoming Class 10 board paper, e.g. '6-8 Marks'"),
            "trendSummary" to Schema.string(description = "2-3 sentence analysis of 2019-2025 Class 10 past year paper trends for this chapter"),
            "archetypes" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Short name of the recurring PYQ question type"),
                        "frequencyLabel" to Schema.string(description = "How often it repeats, e.g. 'Asked 5 of last 6 years'"),
                        "marksWeight" to Schema.string(description = "Typical marks, e.g. '3 Marks' or '4M Case Study'"),
                        "samplePrompt" to Schema.string(description = "One realistic Class 10 past-year-style example question")
                    )
                ),
                description = "Top 3 recurring PYQ question archetypes"
            ),
            "examinerKeywords" to Schema.array(
                items = Schema.string(),
                description = "4 to 5 exact terms or step-marking keywords examiners check in Class 10 papers"
            ),
            "commonMistakes" to Schema.array(
                items = Schema.string(),
                description = "3 frequent student traps to avoid in board exams"
            )
        )
    )

    private val patternModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                temperature = 0.35f
                maxOutputTokens = 1400
                responseMimeType = "application/json"
                responseSchema = patternAnalysisSchema
            }
        )
    }

    private val practiceSetSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "pyqTag" to Schema.string(description = "Past year tag such as '2024 Board Pattern • 1M' or '2022 PYQ Style • 3M'"),
                        "questionText" to Schema.string(description = "Clear Class 10 board-level question text"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 answer choices"
                        ),
                        "correctOptionIndex" to Schema.integer(description = "Zero-based index (0 to 3) of the correct option"),
                        "markingSchemeTip" to Schema.string(description = "1-line examiner marking tip or common trap"),
                        "stepByStepExplanation" to Schema.string(description = "Clear step-by-step solution showing why the correct option is right")
                    )
                ),
                description = "Exactly 5 Class 10 board-style practice questions"
            )
        )
    )

    private val practiceModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                temperature = 0.35f
                maxOutputTokens = 1800
                responseMimeType = "application/json"
                responseSchema = practiceSetSchema
            }
        )
    }

    fun streamDoubtAnswer(
        studentName: String,
        board: BoardType,
        subject: Subject,
        tutorMode: TutorMode,
        history: List<DoubtMessageEntity>,
        questionText: String,
        attachedBitmap: Bitmap?
    ): Flow<String> = flow {
        val modeInstruction = when (tutorMode) {
            TutorMode.BOARD_SOLUTION ->
                "Provide a complete Class 10 board-ready step-by-step solution with marking scheme points and a brief PYQ Pattern Note."
            TutorMode.STEP_HINT ->
                "Act as a personal Socratic tutor: give a warm hint, break down the first step, and ask the student a guiding question."
            TutorMode.PYQ_PATTERN ->
                "Explain the doubt focusing on how this topic appears in Class 10 Past Year Papers (marks weight, common twists, and keywords)."
            TutorMode.QUICK_RECAP ->
                "Give a crisp revision summary: key formula/concept, 1 quick example, and a memory trick."
        }

        val enrichedPrompt = buildString {
            appendLine("Student: $studentName | Board: ${board.fullName} | Subject: ${subject.label}")
            appendLine("Mode: ${tutorMode.label} — $modeInstruction")
            appendLine()
            append("Doubt: ")
            append(questionText.ifBlank { "Solve the problem shown in this image step by step for Class 10." })
        }

        val contents = buildContents(
            history = history,
            enrichedPrompt = enrichedPrompt,
            attachedBitmap = attachedBitmap
        )

        val accumulated = StringBuilder()
        var timedOutWithNoTokens = false

        try {
            withTimeout(AI_TIMEOUT_MS) {
                tutorModel.generateContentStream(contents).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
        } catch (e: TimeoutCancellationException) {
            if (accumulated.isNotBlank()) {
                Log.w(TAG, "Tutor stream hit 60s limit after partial response (${accumulated.length} chars)")
                accumulated.append("\n\n(Paused at time limit — tap a follow-up chip to continue.)")
                emit(accumulated.toString())
                return@flow
            } else {
                Log.w(TAG, "Primary tutor model timed out before first token; retrying with $FAST_FALLBACK_MODEL", e)
                timedOutWithNoTokens = true
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Tutor streaming failed on $PRIMARY_MODEL", e)
            throw e
        }

        if (timedOutWithNoTokens) {
            try {
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    fastTutorModel.generateContentStream(contents).collect { chunk ->
                        val piece = chunk.text.orEmpty()
                        if (piece.isNotEmpty()) {
                            accumulated.append(piece)
                            emit(accumulated.toString())
                        }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                if (accumulated.isNotBlank()) {
                    emit(accumulated.toString())
                    return@flow
                }
                Log.e(TAG, "Tutor streaming timed out on fallback model too", e)
                throw IllegalStateException("Response timed out. Please check your internet connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Fallback tutor streaming failed", e)
                throw e
            }
        }

        if (accumulated.isBlank()) {
            throw IllegalStateException("Tutor returned an empty response. Please try asking again.")
        }
    }

    private fun buildContents(
        history: List<DoubtMessageEntity>,
        enrichedPrompt: String,
        attachedBitmap: Bitmap?
    ): List<Content> {
        val trimmedHistory = history.takeLast(4)
        val turns = mutableListOf<Content>()
        for (msg in trimmedHistory) {
            val role = if (msg.role == "user") "user" else "model"
            // Ensure first turn in history starts with "user"
            if (turns.isEmpty() && role != "user") continue
            turns.add(content(role) { text(msg.text) })
        }
        // Ensure we don't have two consecutive "user" roles before appending current user turn
        if (turns.lastOrNull()?.role == "user") {
            turns.removeAt(turns.lastIndex)
        }
        turns.add(
            content("user") {
                if (attachedBitmap != null) {
                    image(attachedBitmap)
                }
                text(enrichedPrompt)
            }
        )
        return turns
    }

    suspend fun analyzeChapterPattern(
        board: BoardType,
        chapter: ChapterBlueprint
    ): PyqChapterAnalysis {
        val prompt = """
            Analyze Class 10 Past Year Board Paper (2019-2025) patterns for:
            Board: ${board.fullName}
            Subject: ${chapter.subject.label}
            Chapter: ${chapter.name}
            Known typical weightage: ~${chapter.typicalMarks} marks
            High-yield subtopics: ${chapter.highYieldTopics.joinToString(", ")}

            Return a realistic, accurate Class 10 board PYQ pattern breakdown with 3 recurring question archetypes, examiner keywords, and common mistakes.
        """.trimIndent()

        try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                patternModel.generateContent(prompt)
            }
            val rawJson = response.text ?: throw IllegalStateException("Empty pattern analysis returned.")
            val root = JSONObject(rawJson)
            val archetypesJson = root.getJSONArray("archetypes")
            val archetypes = (0 until archetypesJson.length()).map { idx ->
                val obj = archetypesJson.getJSONObject(idx)
                PyqArchetype(
                    title = obj.getString("title"),
                    frequencyLabel = obj.getString("frequencyLabel"),
                    marksWeight = obj.getString("marksWeight"),
                    samplePrompt = obj.getString("samplePrompt")
                )
            }
            val keywordsJson = root.getJSONArray("examinerKeywords")
            val keywords = (0 until keywordsJson.length()).map { keywordsJson.getString(it) }

            val mistakesJson = root.getJSONArray("commonMistakes")
            val mistakes = (0 until mistakesJson.length()).map { mistakesJson.getString(it) }

            return PyqChapterAnalysis(
                chapterName = chapter.name,
                subjectName = chapter.subject.label,
                predictedMarks = root.getString("predictedMarks"),
                trendSummary = root.getString("trendSummary"),
                archetypes = archetypes,
                examinerKeywords = keywords,
                commonMistakes = mistakes
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "PYQ pattern analysis timed out", e)
            throw IllegalStateException("Pattern analysis timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "PYQ pattern analysis failed", e)
            throw e
        }
    }

    suspend fun generatePyqPracticeSet(
        board: BoardType,
        subject: Subject,
        chapterName: String,
        format: PracticeFormat
    ): PyqPracticeSet {
        val prompt = """
            Create 5 Class 10 board-exam practice questions modeled on Past Year Papers (2019-2025):
            Board: ${board.fullName}
            Subject: ${subject.label}
            Topic/Chapter: $chapterName
            Format focus: ${format.label}

            Each question must have exactly 4 plausible options, a valid 0-3 correctOptionIndex, a concise PYQ pattern tag, a marking scheme tip, and a clear step-by-step explanation.
            Avoid raw LaTeX dollar signs; use clean readable math notation.
        """.trimIndent()

        try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                practiceModel.generateContent(prompt)
            }
            val rawJson = response.text ?: throw IllegalStateException("Empty practice set returned.")
            val root = JSONObject(rawJson)
            val qArray = root.getJSONArray("questions")
            val questions = (0 until qArray.length()).map { idx ->
                val qObj = qArray.getJSONObject(idx)
                val optsArray = qObj.getJSONArray("options")
                val options = (0 until optsArray.length()).map { optsArray.getString(it) }
                val rawIndex = qObj.optInt("correctOptionIndex", 0)
                val safeIndex = rawIndex.coerceIn(0, (options.size - 1).coerceAtLeast(0))

                PyqPracticeQuestion(
                    id = idx + 1,
                    pyqTag = qObj.getString("pyqTag"),
                    questionText = qObj.getString("questionText"),
                    options = options,
                    correctOptionIndex = safeIndex,
                    markingSchemeTip = qObj.getString("markingSchemeTip"),
                    stepByStepExplanation = qObj.getString("stepByStepExplanation")
                )
            }
            if (questions.isEmpty()) {
                throw IllegalStateException("No practice questions generated. Please try again.")
            }
            return PyqPracticeSet(
                subjectName = subject.label,
                chapterName = chapterName,
                formatLabel = format.label,
                questions = questions
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Practice generation timed out", e)
            throw IllegalStateException("Practice generation timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Practice generation failed", e)
            throw e
        }
    }
}

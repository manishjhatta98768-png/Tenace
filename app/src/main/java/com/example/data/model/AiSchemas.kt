package com.example.data.model

data class PyqArchetype(
    val title: String,
    val frequencyLabel: String,
    val marksWeight: String,
    val samplePrompt: String
)

data class PyqChapterAnalysis(
    val chapterName: String,
    val subjectName: String,
    val predictedMarks: String,
    val trendSummary: String,
    val archetypes: List<PyqArchetype>,
    val examinerKeywords: List<String>,
    val commonMistakes: List<String>
)

data class PyqPracticeQuestion(
    val id: Int,
    val pyqTag: String,
    val questionText: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val markingSchemeTip: String,
    val stepByStepExplanation: String
)

data class PyqPracticeSet(
    val subjectName: String,
    val chapterName: String,
    val formatLabel: String,
    val questions: List<PyqPracticeQuestion>
)

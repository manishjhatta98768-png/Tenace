package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.TenAceAiRepository
import com.example.data.local.StudyRepository
import com.example.data.local.TenAceDatabase
import com.example.data.model.BoardType
import com.example.data.model.Class10SyllabusCatalog
import com.example.data.model.PracticeFormat
import com.example.data.model.PyqPracticeSet
import com.example.data.model.Subject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "PracticeViewModel"

sealed interface PracticeUiState {
    data object Setup : PracticeUiState
    data object Loading : PracticeUiState
    data class ActiveQuiz(
        val practiceSet: PyqPracticeSet,
        val currentIndex: Int = 0,
        val selectedAnswers: Map<Int, Int> = emptyMap(),
        val revealedQuestions: Set<Int> = emptySet(),
        val isCompleted: Boolean = false
    ) : PracticeUiState
    data class Error(val message: String) : PracticeUiState
}

class PracticeViewModel(application: Application) : AndroidViewModel(application) {
    private val aiRepository = TenAceAiRepository()
    private val studyRepository = StudyRepository(TenAceDatabase.getInstance(application).tenAceDao())

    private val _selectedSubject = MutableStateFlow(Subject.MATH)
    val selectedSubject: StateFlow<Subject> = _selectedSubject.asStateFlow()

    private val _selectedChapterName = MutableStateFlow("Full Syllabus Mixed")
    val selectedChapterName: StateFlow<String> = _selectedChapterName.asStateFlow()

    private val _selectedFormat = MutableStateFlow(PracticeFormat.MIXED)
    val selectedFormat: StateFlow<PracticeFormat> = _selectedFormat.asStateFlow()

    private val _uiState = MutableStateFlow<PracticeUiState>(PracticeUiState.Setup)
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    fun selectSubject(subject: Subject) {
        _selectedSubject.value = subject
        _selectedChapterName.value = "Full Syllabus Mixed"
    }

    fun selectChapterName(name: String) {
        _selectedChapterName.value = name
    }

    fun selectFormat(format: PracticeFormat) {
        _selectedFormat.value = format
    }

    fun availableChapterOptions(subject: Subject): List<String> =
        listOf("Full Syllabus Mixed") + Class10SyllabusCatalog.chaptersFor(subject).map { it.name }

    fun startPractice(
        board: BoardType,
        subject: Subject = _selectedSubject.value,
        chapterName: String = _selectedChapterName.value,
        format: PracticeFormat = _selectedFormat.value
    ) {
        _selectedSubject.value = subject
        _selectedChapterName.value = chapterName
        _selectedFormat.value = format

        viewModelScope.launch {
            _uiState.value = PracticeUiState.Loading
            try {
                val practiceSet = aiRepository.generatePyqPracticeSet(
                    board = board,
                    subject = subject,
                    chapterName = chapterName,
                    format = format
                )
                _uiState.value = PracticeUiState.ActiveQuiz(practiceSet = practiceSet)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Practice generation failed", e)
                _uiState.value = PracticeUiState.Error(
                    e.localizedMessage ?: "Failed to generate practice questions."
                )
            }
        }
    }

    fun selectOption(questionId: Int, optionIndex: Int) {
        val current = _uiState.value as? PracticeUiState.ActiveQuiz ?: return
        if (questionId in current.revealedQuestions) return
        val updatedAnswers = current.selectedAnswers.toMutableMap().apply {
            put(questionId, optionIndex)
        }
        val updatedRevealed = current.revealedQuestions + questionId
        _uiState.value = current.copy(
            selectedAnswers = updatedAnswers,
            revealedQuestions = updatedRevealed
        )
    }

    fun nextQuestion() {
        val current = _uiState.value as? PracticeUiState.ActiveQuiz ?: return
        val lastIndex = current.practiceSet.questions.lastIndex
        if (current.currentIndex < lastIndex) {
            _uiState.value = current.copy(currentIndex = current.currentIndex + 1)
        } else {
            val correctCount = current.practiceSet.questions.count { q ->
                current.selectedAnswers[q.id] == q.correctOptionIndex
            }
            _uiState.value = current.copy(isCompleted = true)
            viewModelScope.launch {
                studyRepository.recordPracticeAttempt(
                    subject = current.practiceSet.subjectName,
                    chapter = current.practiceSet.chapterName,
                    formatLabel = current.practiceSet.formatLabel,
                    totalQuestions = current.practiceSet.questions.size,
                    correctCount = correctCount
                )
            }
        }
    }

    fun previousQuestion() {
        val current = _uiState.value as? PracticeUiState.ActiveQuiz ?: return
        if (current.currentIndex > 0) {
            _uiState.value = current.copy(currentIndex = current.currentIndex - 1)
        }
    }

    fun resetToSetup() {
        _uiState.value = PracticeUiState.Setup
    }
}

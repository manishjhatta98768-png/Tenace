package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ImageUtils
import com.example.data.ai.TenAceAiRepository
import com.example.data.local.DoubtMessageEntity
import com.example.data.local.DoubtSessionEntity
import com.example.data.local.PracticeAttemptEntity
import com.example.data.local.StudyRepository
import com.example.data.local.TenAceDatabase
import com.example.data.local.UserPrefsRepository
import com.example.data.local.UserProfilePrefs
import com.example.data.model.BoardType
import com.example.data.model.Subject
import com.example.data.model.TutorMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "TutorViewModel"

sealed interface TutorResponseUiState {
    data object Idle : TutorResponseUiState
    data class Loading(val pendingQuestion: String, val hasImage: Boolean) : TutorResponseUiState
    data class Streaming(val pendingQuestion: String, val hasImage: Boolean, val text: String) : TutorResponseUiState
    data class Error(
        val message: String,
        val failedQuestion: String,
        val failedBitmap: Bitmap?
    ) : TutorResponseUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class TutorViewModel(application: Application) : AndroidViewModel(application) {
    private val db = TenAceDatabase.getInstance(application)
    private val studyRepository = StudyRepository(db.tenAceDao())
    private val prefsRepository = UserPrefsRepository(application)
    private val aiRepository = TenAceAiRepository()

    val profile: StateFlow<UserProfilePrefs> = prefsRepository.profileFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserProfilePrefs()
    )

    val sessions: StateFlow<List<DoubtSessionEntity>> = studyRepository.sessions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val bookmarkedDoubts: StateFlow<List<DoubtMessageEntity>> = studyRepository.bookmarkedDoubts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val solvedDoubtsCount: StateFlow<Int> = studyRepository.solvedDoubtsCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val practiceAttempts: StateFlow<List<PracticeAttemptEntity>> = studyRepository.practiceAttempts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _currentSessionId = MutableStateFlow(UUID.randomUUID().toString())
    val currentSessionId: StateFlow<String> = _currentSessionId.asStateFlow()

    val currentMessages: StateFlow<List<DoubtMessageEntity>> = _currentSessionId
        .flatMapLatest { sessionId -> studyRepository.messagesForSession(sessionId) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedSubject = MutableStateFlow(Subject.MATH)
    val selectedSubject: StateFlow<Subject> = _selectedSubject.asStateFlow()

    private val _selectedTutorMode = MutableStateFlow(TutorMode.BOARD_SOLUTION)
    val selectedTutorMode: StateFlow<TutorMode> = _selectedTutorMode.asStateFlow()

    private val _draftInput = MutableStateFlow("")
    val draftInput: StateFlow<String> = _draftInput.asStateFlow()

    private val _attachedBitmap = MutableStateFlow<Bitmap?>(null)
    val attachedBitmap: StateFlow<Bitmap?> = _attachedBitmap.asStateFlow()

    private val _responseState = MutableStateFlow<TutorResponseUiState>(TutorResponseUiState.Idle)
    val responseState: StateFlow<TutorResponseUiState> = _responseState.asStateFlow()

    fun updateDraftInput(text: String) {
        _draftInput.value = text
    }

    fun selectSubject(subject: Subject) {
        _selectedSubject.value = subject
    }

    fun selectTutorMode(mode: TutorMode) {
        _selectedTutorMode.value = mode
    }

    fun updateProfile(name: String, board: BoardType) {
        viewModelScope.launch {
            prefsRepository.updateProfile(name, board)
        }
    }

    fun startNewSession(subject: Subject = _selectedSubject.value) {
        _currentSessionId.value = UUID.randomUUID().toString()
        _selectedSubject.value = subject
        _responseState.value = TutorResponseUiState.Idle
        _attachedBitmap.value = null
    }

    fun openSession(session: DoubtSessionEntity) {
        _currentSessionId.value = session.sessionId
        Subject.entries.firstOrNull { it.label == session.subject }?.let {
            _selectedSubject.value = it
        }
        _responseState.value = TutorResponseUiState.Idle
        _attachedBitmap.value = null
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            studyRepository.deleteSession(sessionId)
            if (_currentSessionId.value == sessionId) {
                startNewSession()
            }
        }
    }

    fun attachImageFromUri(uri: Uri) {
        viewModelScope.launch {
            val bitmap = ImageUtils.loadScaledBitmap(getApplication(), uri)
            if (bitmap != null) {
                _attachedBitmap.value = bitmap
            } else {
                _responseState.value = TutorResponseUiState.Error(
                    message = "Could not load selected image. Try another photo.",
                    failedQuestion = _draftInput.value,
                    failedBitmap = null
                )
            }
        }
    }

    fun clearAttachedImage() {
        _attachedBitmap.value = null
    }

    fun clearError() {
        if (_responseState.value is TutorResponseUiState.Error) {
            _responseState.value = TutorResponseUiState.Idle
        }
    }

    fun retryLastFailed() {
        val errorState = _responseState.value as? TutorResponseUiState.Error ?: return
        _attachedBitmap.value = errorState.failedBitmap
        sendDoubt(overridePrompt = errorState.failedQuestion)
    }

    fun toggleBookmark(message: DoubtMessageEntity) {
        viewModelScope.launch {
            studyRepository.toggleBookmark(message.id, message.isBookmarked)
        }
    }

    fun prefillAndSend(question: String, subject: Subject, mode: TutorMode = TutorMode.BOARD_SOLUTION) {
        _selectedSubject.value = subject
        _selectedTutorMode.value = mode
        _draftInput.value = question
        sendDoubt()
    }

    fun sendDoubt(overridePrompt: String? = null) {
        val textToSend = (overridePrompt ?: _draftInput.value).trim()
        val bitmapToSend = _attachedBitmap.value
        if (textToSend.isEmpty() && bitmapToSend == null) return
        if (_responseState.value is TutorResponseUiState.Loading ||
            _responseState.value is TutorResponseUiState.Streaming
        ) return

        val displayQuestion = textToSend.ifEmpty { "Solved from attached question photo" }
        val activeSessionId = _currentSessionId.value
        val activeSubject = _selectedSubject.value
        val activeMode = _selectedTutorMode.value
        val currentProfile = profile.value
        val historySnapshot = currentMessages.value

        if (overridePrompt == null) {
            _draftInput.value = ""
        }
        _attachedBitmap.value = null

        viewModelScope.launch {
            _responseState.value = TutorResponseUiState.Loading(
                pendingQuestion = displayQuestion,
                hasImage = bitmapToSend != null
            )
            var finalAnswer = ""
            try {
                aiRepository.streamDoubtAnswer(
                    studentName = currentProfile.studentName,
                    board = currentProfile.board,
                    subject = activeSubject,
                    tutorMode = activeMode,
                    history = historySnapshot,
                    questionText = displayQuestion,
                    attachedBitmap = bitmapToSend
                ).collect { partialText ->
                    finalAnswer = partialText
                    _responseState.value = TutorResponseUiState.Streaming(
                        pendingQuestion = displayQuestion,
                        hasImage = bitmapToSend != null,
                        text = partialText
                    )
                }

                val existingSession = sessions.value.firstOrNull { it.sessionId == activeSessionId }
                val sessionTitle = existingSession?.title ?: displayQuestion.take(48).ifBlank {
                    "${activeSubject.shortLabel} Photo Doubt"
                }

                studyRepository.saveUserAndTutorTurn(
                    sessionId = activeSessionId,
                    sessionTitle = sessionTitle,
                    subject = activeSubject.label,
                    board = currentProfile.board.label,
                    tutorMode = activeMode.label,
                    userText = displayQuestion,
                    hasImage = bitmapToSend != null,
                    tutorText = finalAnswer
                )
                _responseState.value = TutorResponseUiState.Idle
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error streaming tutor response", e)
                _responseState.value = TutorResponseUiState.Error(
                    message = e.localizedMessage ?: "Failed to get response from tutor. Please try again.",
                    failedQuestion = displayQuestion,
                    failedBitmap = bitmapToSend
                )
            }
        }
    }
}

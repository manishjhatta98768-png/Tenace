package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.TenAceAiRepository
import com.example.data.model.BoardType
import com.example.data.model.ChapterBlueprint
import com.example.data.model.Class10SyllabusCatalog
import com.example.data.model.PyqChapterAnalysis
import com.example.data.model.Subject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "PyqAnalyzerViewModel"

sealed interface PyqAnalysisUiState {
    data object Idle : PyqAnalysisUiState
    data object Loading : PyqAnalysisUiState
    data class Success(val analysis: PyqChapterAnalysis) : PyqAnalysisUiState
    data class Error(val message: String) : PyqAnalysisUiState
}

class PyqAnalyzerViewModel : ViewModel() {
    private val aiRepository = TenAceAiRepository()

    private val _selectedSubject = MutableStateFlow(Subject.MATH)
    val selectedSubject: StateFlow<Subject> = _selectedSubject.asStateFlow()

    private val _selectedChapter = MutableStateFlow(
        Class10SyllabusCatalog.chaptersFor(Subject.MATH).first()
    )
    val selectedChapter: StateFlow<ChapterBlueprint> = _selectedChapter.asStateFlow()

    private val _analysisState = MutableStateFlow<PyqAnalysisUiState>(PyqAnalysisUiState.Idle)
    val analysisState: StateFlow<PyqAnalysisUiState> = _analysisState.asStateFlow()

    private val cachedAnalyses = mutableMapOf<String, PyqChapterAnalysis>()

    fun selectSubject(subject: Subject) {
        _selectedSubject.value = subject
        val firstChapter = Class10SyllabusCatalog.chaptersFor(subject).firstOrNull()
        if (firstChapter != null) {
            selectChapter(firstChapter)
        }
    }

    fun selectChapter(chapter: ChapterBlueprint) {
        _selectedChapter.value = chapter
        val cached = cachedAnalyses[chapter.id]
        _analysisState.value = if (cached != null) {
            PyqAnalysisUiState.Success(cached)
        } else {
            PyqAnalysisUiState.Idle
        }
    }

    fun analyzeSelectedChapter(board: BoardType, forceRefresh: Boolean = false) {
        val chapter = _selectedChapter.value
        val cacheKey = "${board.name}_${chapter.id}"
        if (!forceRefresh && cachedAnalyses.containsKey(cacheKey)) {
            _analysisState.value = PyqAnalysisUiState.Success(cachedAnalyses.getValue(cacheKey))
            return
        }

        viewModelScope.launch {
            _analysisState.value = PyqAnalysisUiState.Loading
            try {
                val result = aiRepository.analyzeChapterPattern(board, chapter)
                cachedAnalyses[cacheKey] = result
                cachedAnalyses[chapter.id] = result
                _analysisState.value = PyqAnalysisUiState.Success(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed PYQ analysis", e)
                _analysisState.value = PyqAnalysisUiState.Error(
                    e.localizedMessage ?: "Unable to analyze past year patterns right now."
                )
            }
        }
    }
}

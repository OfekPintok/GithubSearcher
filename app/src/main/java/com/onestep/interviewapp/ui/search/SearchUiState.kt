package com.onestep.interviewapp.ui.search

import com.onestep.interviewapp.domain.model.Repository

sealed class SearchUiState {
    data object Initial : SearchUiState()
    data object Loading : SearchUiState()
    data object Empty : SearchUiState()
    data class Success(val repositories: List<Repository>) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}

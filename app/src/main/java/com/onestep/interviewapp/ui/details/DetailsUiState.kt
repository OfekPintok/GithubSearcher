package com.onestep.interviewapp.ui.details

import com.onestep.interviewapp.domain.model.Repository

sealed class DetailsUiState {
    data object Loading : DetailsUiState()
    data class Success(val repository: Repository) : DetailsUiState()
    data class Error(val message: String) : DetailsUiState()
}

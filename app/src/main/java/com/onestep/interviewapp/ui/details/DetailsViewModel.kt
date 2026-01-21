package com.onestep.interviewapp.ui.details

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onestep.interviewapp.data.remote.NetworkResult
import com.onestep.interviewapp.data.repository.GitHubRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailsViewModel(
    private val repository: GitHubRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val owner: String = savedStateHandle["owner"] ?: ""
    private val repo: String = savedStateHandle["repo"] ?: ""
    private val repositoryId: Long = savedStateHandle["id"] ?: 0L

    private val _uiState = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    val isStarred: StateFlow<Boolean> = repository.isRepositoryStarred(repositoryId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    init {
        loadDetails()
    }

    fun loadDetails(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = DetailsUiState.Loading
            repository.getRepositoryDetails(owner, repo, forceRefresh)
                .collect { result ->
                    _uiState.value = when (result) {
                        is NetworkResult.Success -> DetailsUiState.Success(result.data)
                        is NetworkResult.Error -> DetailsUiState.Error(result.toErrorMessage())
                    }
                }
        }
    }

    fun toggleStar() {
        Log.d("Zivi", "$repositoryId")

        viewModelScope.launch {
            repository.toggleStar(repositoryId)
        }
    }

    fun refresh() {
        loadDetails(forceRefresh = true)
    }
}

package com.onestep.interviewapp.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onestep.interviewapp.data.remote.NetworkResult
import com.onestep.interviewapp.data.repository.GitHubRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class SearchViewModel(
    private val repository: GitHubRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Initial)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var lastQuery: String = ""

    fun search(query: String) {
        if (query.isBlank()) {
            _uiState.value = SearchUiState.Initial
            return
        }

        lastQuery = query
        performSearch(query, forceRefresh = false)
    }

    fun refresh() {
        if (lastQuery.isNotBlank()) {
            performSearch(lastQuery, forceRefresh = true)
        }
    }

    private fun performSearch(query: String, forceRefresh: Boolean) {
        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            repository.searchRepositories(query, forceRefresh)
                .catch { e ->
                    _uiState.value = SearchUiState.Error(e.message ?: "Unknown error")
                }
                .collect { result ->
                    _uiState.value = when (result) {
                        is NetworkResult.Success -> {
                            if (result.data.isEmpty()) {
                                SearchUiState.Empty
                            } else {
                                SearchUiState.Success(result.data)
                            }
                        }
                        is NetworkResult.Error -> SearchUiState.Error(result.toErrorMessage())
                    }
                }
        }
    }
}

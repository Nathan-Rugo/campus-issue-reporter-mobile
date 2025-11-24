package com.project.campusissuereporter.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.campusissuereporter.domain.model.Issue
import com.project.campusissuereporter.domain.repository.IssueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for managing Issue-related UI state
 */
class IssueViewModel(
    private val issueRepository: IssueRepository
) : ViewModel() {

    // UI State for all issues
    private val _allIssues = MutableStateFlow<List<Issue>>(emptyList())
    val allIssues: StateFlow<List<Issue>> = _allIssues.asStateFlow()

    // UI State for user's issues
    private val _myIssues = MutableStateFlow<List<Issue>>(emptyList())
    val myIssues: StateFlow<List<Issue>> = _myIssues.asStateFlow()

    // Loading state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Error state
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadAllIssues()
    }

    /**
     * Load all issues from repository
     */
    fun loadAllIssues() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                issueRepository.getAllIssues().collect { issues ->
                    _allIssues.value = issues
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load issues"
                _isLoading.value = false
            }
        }
    }

    /**
     * Load issues for a specific user
     */
    fun loadMyIssues(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                issueRepository.getIssuesForUser(userId).collect { issues ->
                    _myIssues.value = issues
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load your issues"
                _isLoading.value = false
            }
        }
    }

    /**
     * Create a new issue
     */
    fun createIssue(issue: Issue, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = issueRepository.insertIssue(issue)
            _isLoading.value = false
            onResult(result)
        }
    }

    /**
     * Delete an issue
     */
    fun deleteIssue(issue: Issue, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = issueRepository.deleteIssue(issue)
            _isLoading.value = false
            onResult(result)
        }
    }

    /**
     * Update an issue
     */
    fun updateIssue(issue: Issue, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = issueRepository.updateIssue(issue)
            _isLoading.value = false
            onResult(result)
        }
    }
}

package com.project.campusissuereporter.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.campusissuereporter.domain.model.Issue
import com.project.campusissuereporter.domain.model.IssueStatus
import com.project.campusissuereporter.domain.model.User
import com.project.campusissuereporter.domain.repository.IssueRepository
import com.project.campusissuereporter.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

/**
 * ViewModel for Admin operations
 * Manages all issues, statistics, filtering, and status updates
 */
class AdminViewModel(
    private val issueRepository: IssueRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    // All issues from Firestore
    private val _allIssues = MutableStateFlow<List<Issue>>(emptyList())
    val allIssues: StateFlow<List<Issue>> = _allIssues.asStateFlow()

    // Filtered issues based on selected status
    private val _filteredIssues = MutableStateFlow<List<Issue>>(emptyList())
    val filteredIssues: StateFlow<List<Issue>> = _filteredIssues.asStateFlow()

    // Search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Selected filter (String for UI compatibility) - Default is "Pending"
    private val _selectedFilter = MutableStateFlow("Pending")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    // Statistics
    private val _statistics = MutableStateFlow(IssueStatistics())
    val statistics: StateFlow<IssueStatistics> = _statistics.asStateFlow()

    // Loading state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Error state
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Update status result
    private val _updateResult = MutableStateFlow<Result<Unit>?>(null)
    val updateResult: StateFlow<Result<Unit>?> = _updateResult.asStateFlow()

    init {
        loadAllIssues()
    }

    /**
     * Load all issues from repository
     */
    fun loadAllIssues() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                issueRepository.getAllIssues().collect { issues ->
                    _allIssues.value = issues
                    calculateStatistics(issues)
                    applyFiltersAndSearch()
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load issues"
                _isLoading.value = false
            }
        }
    }

    /**
     * Calculate statistics from issues
     */
    private fun calculateStatistics(issues: List<Issue>) {
        val total = issues.size
        val pending = issues.count { it.issueStatus == IssueStatus.PENDING || it.issueStatus == IssueStatus.REPORTED }
        val inProgress = issues.count { it.issueStatus == IssueStatus.IN_PROGRESS }
        val resolved = issues.count { it.issueStatus == IssueStatus.RESOLVED }

        _statistics.value = IssueStatistics(
            totalIssues = total,
            openIssues = pending + inProgress,
            pendingIssues = pending,
            inProgressIssues = inProgress,
            resolvedIssues = resolved
        )
    }

    /**
     * Update filter by string name (for UI compatibility)
     */
    fun updateFilter(filterName: String) {
        _selectedFilter.value = filterName
        applyFiltersAndSearch()
    }

    /**
     * Update search query
     */
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        applyFiltersAndSearch()
    }

    /**
     * Apply filters and search to issues
     */
    private fun applyFiltersAndSearch() {
        var filtered = _allIssues.value

        // Apply status filter (only 3 filters: Pending, In Progress, Resolved)
        when (_selectedFilter.value) {
            "Pending" -> {
                filtered = filtered.filter { issue ->
                    issue.issueStatus == IssueStatus.PENDING || issue.issueStatus == IssueStatus.REPORTED
                }
            }
            "In Progress" -> {
                filtered = filtered.filter { issue ->
                    issue.issueStatus == IssueStatus.IN_PROGRESS
                }
            }
            "Resolved" -> {
                filtered = filtered.filter { issue ->
                    issue.issueStatus == IssueStatus.RESOLVED
                }
            }
        }

        // Apply search query
        if (_searchQuery.value.isNotBlank()) {
            val query = _searchQuery.value.lowercase()
            filtered = filtered.filter { issue ->
                issue.issueCategory.lowercase().contains(query) ||
                        issue.issueLocation.lowercase().contains(query) ||
                        issue.issueDescription.lowercase().contains(query)
            }
        }

        _filteredIssues.value = filtered
    }

    /**
     * Get issue by ID
     * UPDATED: Uses .firstOrNull() because repo returns a Flow
     */
    suspend fun getIssueById(issueId: String): Issue? {
        return try {
            issueRepository.getIssueById(issueId).firstOrNull()
        } catch (e: Exception) {
            _error.value = e.message ?: "Failed to load issue"
            null
        }
    }

    /**
     * Get user by ID
     */
    suspend fun getUserById(userId: String): User? {
        return try {
            userRepository.getUserById(userId).getOrNull()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Update issue status
     * UPDATED: properly collects Flow, creates a copy, and uses insertIssue
     */
    fun updateIssueStatus(issueId: String, newStatus: IssueStatus) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 1. Get the current issue from the Flow (wait for first emission)
                val currentIssue = issueRepository.getIssueById(issueId).firstOrNull()

                if (currentIssue != null) {
                    // 2. Create a copy with the new status
                    // Note: We use .copy() because 'Issue' is likely a data class and best treated as immutable
                    val updatedIssue = currentIssue.copy(
                        issueStatus = newStatus,
                        updatedAt = System.currentTimeMillis()
                    )

                    // 3. Save to repository (insertIssue acts as upsert)
                    val result = issueRepository.insertIssue(updatedIssue)
                    _updateResult.value = result

                    if (result.isSuccess) {
                        // Success message could be set here if needed
                        // loadAllIssues() is not strictly needed if getAllIssues() is a real-time Flow,
                        // but keeping it doesn't hurt.
                    } else {
                        _error.value = result.exceptionOrNull()?.message ?: "Failed to update status"
                    }
                } else {
                    _error.value = "Issue not found"
                    _updateResult.value = Result.failure(Exception("Issue not found"))
                }

                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to update status"
                _updateResult.value = Result.failure(e)
                _isLoading.value = false
            }
        }
    }

    fun clearUpdateResult() {
        _updateResult.value = null
    }

    fun clearError() {
        _error.value = null
    }
}

/**
 * Data class for issue statistics
 */
data class IssueStatistics(
    val totalIssues: Int = 0,
    val openIssues: Int = 0,
    val pendingIssues: Int = 0,
    val inProgressIssues: Int = 0,
    val resolvedIssues: Int = 0
)
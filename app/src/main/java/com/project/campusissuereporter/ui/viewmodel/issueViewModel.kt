package com.project.campusissuereporter.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.campusissuereporter.domain.model.Issue
import com.project.campusissuereporter.domain.model.IssueStatus
import com.project.campusissuereporter.domain.repository.IssueRepository
import com.project.campusissuereporter.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * ViewModel for managing Issue-related UI state and the Report Form
 */
class IssueViewModel(
    private val issueRepository: IssueRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    // ===========================
    // 1. DATA LIST STATE (Dashboard)
    // ===========================

    // UI State for all issues
    private val _allIssues = MutableStateFlow<List<Issue>>(emptyList())
    val allIssues: StateFlow<List<Issue>> = _allIssues.asStateFlow()

    // UI State for user's issues
    private val _myIssues = MutableStateFlow<List<Issue>>(emptyList())
    val myIssues: StateFlow<List<Issue>> = _myIssues.asStateFlow()

    // Loading & Error states
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // ===========================
    // 2. REPORT FORM STATE (Report Screen)
    // ===========================

    // Category (e.g., "Wi-Fi", "Water", "Cleanliness")
    private val _formCategory = MutableStateFlow("")
    val formCategory: StateFlow<String> = _formCategory.asStateFlow()

    // Location (e.g., "Library, 5th Floor")
    private val _formLocation = MutableStateFlow("")
    val formLocation: StateFlow<String> = _formLocation.asStateFlow()

    // Description
    private val _formDescription = MutableStateFlow("")
    val formDescription: StateFlow<String> = _formDescription.asStateFlow()

    // Anonymous Toggle
    private val _formIsAnonymous = MutableStateFlow(false)
    val formIsAnonymous: StateFlow<Boolean> = _formIsAnonymous.asStateFlow()

    // Reporter Name State
    private val _reporterName = MutableStateFlow("Loading...") // Default loading state
    val reporterName: StateFlow<String> = _reporterName.asStateFlow()

    init {
        loadAllIssues()
    }

    // ===========================
    // 3. FORM ACTIONS
    // ===========================

    fun onCategoryChange(newValue: String) {
        _formCategory.value = newValue
    }

    fun onLocationChange(newValue: String) {
        _formLocation.value = newValue
    }

    fun onDescriptionChange(newValue: String) {
        _formDescription.value = newValue
    }

    fun onAnonymousChange(newValue: Boolean) {
        _formIsAnonymous.value = newValue
    }

    /**
     * Submit the current form as a new Issue
     */
    fun submitReport(userId: String, onResult: (Result<Unit>) -> Unit) {
        if (_formCategory.value.isBlank() || _formLocation.value.isBlank() || _formDescription.value.isBlank()) {
            _error.value = "Please fill in all fields"
            return
        }

        // Create the Issue object from the form state
        val newIssue = Issue(
            id = UUID.randomUUID().toString(),
            issueTitle = "${_formCategory.value} Issue",
            issueCategory = _formCategory.value,
            issueLocation = _formLocation.value,
            issueDescription = _formDescription.value,
            issueStatus = IssueStatus.PENDING,
            issueImage = "",
            reporterId = userId, // Save the real ID for moderation (UI will hide it if isAnonymous is true)
            upvotes = 0,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            isAnonymous = _formIsAnonymous.value // <--- Added this field
        )

        createIssue(newIssue) { result ->
            if (result.isSuccess) {
                resetForm() // Clear the form on success
            }
            onResult(result)
        }
    }

    private fun resetForm() {
        _formCategory.value = ""
        _formLocation.value = ""
        _formDescription.value = ""
        _formIsAnonymous.value = false
    }

    // ===========================
    // 4. REPOSITORY OPERATIONS
    // ===========================

    fun loadAllIssues() {
        viewModelScope.launch {
            _isLoading.value = true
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

    fun loadMyIssues(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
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

    private fun createIssue(issue: Issue, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = issueRepository.insertIssue(issue)
            _isLoading.value = false
            onResult(result)
        }
    }

    // Inside IssueViewModel class
    // ... existing code ...

    // 5. ISSUE DETAILS STATE
    private val _selectedIssue = MutableStateFlow<Issue?>(null)
    val selectedIssue: StateFlow<Issue?> = _selectedIssue.asStateFlow()

    fun loadIssueDetails(issueId: String) {
        viewModelScope.launch {
            _isLoading.value = true

            // 1. Get the Issue
            issueRepository.getIssueById(issueId).collect { issue ->
                _selectedIssue.value = issue

                // 2. Based on issue data, fetch the User name
                if (issue != null) {
                    if (issue.isAnonymous) {
                        _reporterName.value = "Anonymous"
                    } else {
                        // Fetch the real user from Firestore/Room
                        val userResult = userRepository.getUserById(issue.reporterId)
                        val user = userResult.getOrNull()

                        // Set name or fallback
                        _reporterName.value = user?.username ?: "Unknown Student"
                    }
                }
                _isLoading.value = false
            }
        }
    }

    fun toggleUpvote(issueId: String, userId: String) {
        viewModelScope.launch {
            // The UI will update automatically because loadIssueDetails
            // is listening to the Firestore Flow
            issueRepository.toggleUpvote(issueId, userId)
        }
    }


}
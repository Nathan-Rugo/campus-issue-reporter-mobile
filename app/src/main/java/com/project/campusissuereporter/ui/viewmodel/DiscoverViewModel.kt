package com.project.campusissuereporter.ui.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.project.campusissuereporter.domain.model.Issue
import com.project.campusissuereporter.domain.repository.IssueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class IssueTab {
    MY_ISSUES, ALL_ISSUES
}
data class DiscoverUiState(
    val username: String = "",
    val searchQuery: String = "",
    val selectedTab: IssueTab = IssueTab.MY_ISSUES,
    val allIssues: List<Issue> = emptyList(),
    val myIssues: List<Issue> = emptyList(),
    val displayLimit: Int = 5,
    val isLoading: Boolean = true
)

class DiscoverViewModel(
    private val issueRepository: IssueRepository,
    private val auth: FirebaseAuth
): ViewModel() {
    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData(){
        val currentUser = auth.currentUser
        val username = currentUser?.displayName ?: "User"
        val userId = currentUser?.uid ?: ""

        viewModelScope.launch {
            combine(
                issueRepository.getAllIssues(),
                issueRepository.getIssuesForUser(userId)
            ){
                all, mine ->
                DiscoverUiState(
                    username = username,
                    allIssues = all,
                    myIssues = mine,
                    isLoading = false,
                    selectedTab = _uiState.value.selectedTab,
                    displayLimit = _uiState.value.displayLimit
                )
            }.collect { combinedState ->
                _uiState.value = combinedState
            }
        }
    }

    fun onTabSelected(tab: IssueTab){
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    fun onSearchQueryChanged(query: String){
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun onShowMoreClicked() {
        val newLimit = _uiState.value.displayLimit + 5
        _uiState.value = _uiState.value.copy(displayLimit = newLimit)
    }
}
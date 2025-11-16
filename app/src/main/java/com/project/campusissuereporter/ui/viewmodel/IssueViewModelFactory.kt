package com.project.campusissuereporter.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.project.campusissuereporter.domain.repository.IssueRepository

/**
 * Factory for creating IssueViewModel with dependencies
 */
class IssueViewModelFactory(
    private val issueRepository: IssueRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(IssueViewModel::class.java)) {
            return IssueViewModel(issueRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

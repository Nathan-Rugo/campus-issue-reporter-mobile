package com.project.campusissuereporter.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.project.campusissuereporter.domain.repository.IssueRepository
import com.project.campusissuereporter.domain.repository.UserRepository

/**
 * Factory for creating IssueViewModel with dependencies
 */
class IssueViewModelFactory(
    private val issueRepository: IssueRepository,
    private val userRepository: UserRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(IssueViewModel::class.java)) {
            return IssueViewModel(issueRepository, userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

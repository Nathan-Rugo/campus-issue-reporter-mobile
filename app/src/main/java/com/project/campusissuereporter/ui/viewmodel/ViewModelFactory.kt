package com.project.campusissuereporter.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.auth.FirebaseAuth
import com.project.campusissuereporter.domain.repository.IssueRepository
import com.project.campusissuereporter.domain.repository.UserRepository
import com.project.campusissuereporter.ui.viewmodel.DiscoverViewModel

class ViewModelFactory(
    private val issueRepository: IssueRepository,
    private val userRepository: UserRepository,
    private val auth: FirebaseAuth // Add FirebaseAuth
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(IssueViewModel::class.java) -> {
                IssueViewModel(issueRepository, userRepository) as T
            }
            // ADD THIS BLOCK
            modelClass.isAssignableFrom(DiscoverViewModel::class.java) -> {
                DiscoverViewModel(issueRepository, auth) as T
            }
            else -> {
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
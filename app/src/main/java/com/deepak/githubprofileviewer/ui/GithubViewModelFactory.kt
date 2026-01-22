package com.deepak.githubprofileviewer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.deepak.githubprofileviewer.data.repository.GithubRepository

/**
 *  Created this Factory class because ViewModel has constructor arguments, we can
 *  ensure a viewModel instance is correctly created and survives across configuration
 *  changes.
 */
class GithubViewModelFactory(private val repository: GithubRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GithubViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GithubViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel class is unknown ")
    }
}

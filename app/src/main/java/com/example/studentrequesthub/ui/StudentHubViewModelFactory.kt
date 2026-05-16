package com.example.studentrequesthub.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class StudentHubViewModelFactory(
    private val creators: Map<Class<out ViewModel>, () -> ViewModel>
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val creator = creators[modelClass] ?: creators.entries.firstOrNull {
            modelClass.isAssignableFrom(it.key)
        }?.value ?: throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        
        @Suppress("UNCHECKED_CAST")
        return creator() as T
    }
}

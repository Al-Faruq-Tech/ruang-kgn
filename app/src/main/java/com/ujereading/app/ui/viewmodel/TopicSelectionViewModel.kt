package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.local.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TopicSelectionViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _selectedTopics = MutableStateFlow<Set<String>>(emptySet())
    val selectedTopics: StateFlow<Set<String>> = _selectedTopics

    init {
        viewModelScope.launch {
            userPreferences.selectedTopics.collect { topics ->
                _selectedTopics.value = topics
            }
        }
    }

    fun toggleTopic(topic: String) {
        val current = _selectedTopics.value.toMutableSet()
        if (current.contains(topic)) {
            current.remove(topic)
        } else {
            current.add(topic)
        }
        _selectedTopics.value = current
    }

    fun saveTopics(onComplete: () -> Unit) {
        viewModelScope.launch {
            userPreferences.saveSelectedTopics(_selectedTopics.value)
            onComplete()
        }
    }
}

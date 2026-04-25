package com.gustavo.miproyect1

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class CounterViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _count = MutableStateFlow(
        savedStateHandle["counter_key"] ?: 0
    )

    val count = _count.asStateFlow()

    fun increment() {
        _count.value += 1
        savedStateHandle["counter_key"] = _count.value
    }
}
package com.berkmoon.love.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.berkmoon.love.domain.model.HomeState
import com.berkmoon.love.domain.usecase.DeleteAnniversaryUseCase
import com.berkmoon.love.domain.usecase.ObserveHomeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeHome: ObserveHomeUseCase,
    private val deleteAnniversary: DeleteAnniversaryUseCase
) : ViewModel() {

    private val message = MutableStateFlow<String?>(null)

    val state: StateFlow<HomeState> = combine(observeHome(), message) { home, msg ->
        home.copy(message = msg)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeState())

    fun clearMessage() {
        message.value = null
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            deleteAnniversary(id).onSuccess { result ->
                message.value = result.fallbackMessage ?: "已删除纪念日"
            }.onFailure {
                message.value = it.message ?: "删除失败"
            }
        }
    }
}

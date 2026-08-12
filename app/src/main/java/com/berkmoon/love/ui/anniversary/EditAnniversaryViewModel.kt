package com.berkmoon.love.ui.anniversary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.berkmoon.love.data.repo.AnniversaryRepository
import com.berkmoon.love.domain.usecase.AddAnniversaryUseCase
import com.berkmoon.love.domain.usecase.UpdateAnniversaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditUiState(
    val id: Long? = null,
    val title: String = "",
    val date: LocalDate = LocalDate.now(),
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class EditAnniversaryViewModel @Inject constructor(
    private val repository: AnniversaryRepository,
    private val addAnniversary: AddAnniversaryUseCase,
    private val updateAnniversary: UpdateAnniversaryUseCase
) : ViewModel() {

    private val _ui = MutableStateFlow(EditUiState())
    val ui: StateFlow<EditUiState> = _ui.asStateFlow()

    fun load(id: Long?) {
        if (id == null) {
            _ui.value = EditUiState()
            return
        }
        viewModelScope.launch {
            val item = repository.getById(id)
            if (item != null) {
                _ui.value = EditUiState(id = item.id, title = item.title, date = item.date)
            }
        }
    }

    fun onTitleChange(value: String) {
        _ui.update { it.copy(title = value.take(20), error = null) }
    }

    fun onDateChange(date: LocalDate) {
        _ui.update { it.copy(date = date, error = null) }
    }

    fun save() {
        val current = _ui.value
        viewModelScope.launch {
            _ui.update { it.copy(saving = true, error = null) }
            val result = if (current.id == null) {
                addAnniversary(current.title, current.date).map { }
            } else {
                updateAnniversary(current.id, current.title, current.date)
            }
            result.onSuccess {
                _ui.update { it.copy(saving = false, saved = true) }
            }.onFailure { e ->
                _ui.update { it.copy(saving = false, error = e.message ?: "保存失败") }
            }
        }
    }
}

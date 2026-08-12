package com.berkmoon.love.ui.background

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.berkmoon.love.data.repo.SettingsRepository
import com.berkmoon.love.domain.usecase.SetBackgroundUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BackgroundUiState(
    val currentPath: String? = null,
    val previewUri: Uri? = null,
    val working: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class BackgroundViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    private val setBackground: SetBackgroundUseCase
) : ViewModel() {

    private val preview = MutableStateFlow<Uri?>(null)
    private val working = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    val state: StateFlow<BackgroundUiState> = combine(
        settingsRepository.observe(),
        preview,
        working,
        message
    ) { settings, previewUri, isWorking, msg ->
        BackgroundUiState(
            currentPath = settings.backgroundImagePath,
            previewUri = previewUri,
            working = isWorking,
            message = msg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BackgroundUiState())

    fun preview(uri: Uri) {
        preview.value = uri
    }

    fun cancelPreview() {
        preview.value = null
    }

    fun onPickCancelled() {
        message.value = "未选择图片，将继续使用当前背景"
    }

    fun clearMessage() {
        message.value = null
    }

    fun applyPreview() {
        val uri = preview.value ?: return
        viewModelScope.launch {
            working.value = true
            setBackground.fromUri(uri)
                .onSuccess {
                    preview.value = null
                    message.value = "背景已更新"
                }
                .onFailure {
                    message.value = it.message ?: "无法自定义背景，请检查相册权限或换一张图片"
                }
            working.value = false
        }
    }

    fun restoreDefault() {
        viewModelScope.launch {
            working.value = true
            setBackground.clear()
                .onSuccess { message.value = "已恢复默认背景" }
                .onFailure { message.value = it.message ?: "恢复失败" }
            working.value = false
        }
    }
}

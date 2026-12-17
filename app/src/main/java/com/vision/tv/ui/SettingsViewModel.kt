package com.vision.tv.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vision.tv.data.ChannelRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val urlInput: String = "",
    val isLoading: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: ChannelRepository
) : ViewModel() {

    companion object {
        const val PUBLIC_M3U_URL = "https://iptv-org.github.io/iptv/index.m3u"
        const val DEFAULT_PLAYLIST_NAME = "Lista principal"
    }

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun updateUrl(value: String) {
        _uiState.update {
            it.copy(urlInput = value, message = null, isError = false)
        }
    }

    fun submitPlaylist(targetUrl: String = _uiState.value.urlInput) {
        val cleanUrl = targetUrl.trim()
        if (cleanUrl.isEmpty()) {
            _uiState.update {
                it.copy(message = "Ingresa la URL de una lista M3U.", isError = true)
            }
            return
        }
        if (!cleanUrl.startsWith("http://", ignoreCase = true) &&
            !cleanUrl.startsWith("https://", ignoreCase = true)
        ) {
            _uiState.update {
                it.copy(message = "La URL debe comenzar con http:// o https://.", isError = true)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(urlInput = cleanUrl, isLoading = true, message = null, isError = false)
            }

            val result = repository.addPlaylist(cleanUrl, DEFAULT_PLAYLIST_NAME)

            result.onSuccess { count ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = "Lista cargada correctamente ($count canales).",
                        isError = false
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = throwable.message ?: "Error al cargar la lista M3U.",
                        isError = true
                    )
                }
            }
        }
    }

    fun loadDefaultM3u() {
        _uiState.update { it.copy(urlInput = PUBLIC_M3U_URL) }
        submitPlaylist(PUBLIC_M3U_URL)
    }
}

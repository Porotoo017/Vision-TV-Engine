package com.vision.tv.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vision.tv.data.ChannelRepository
import com.vision.tv.data.PreloadManager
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
    private val repository: ChannelRepository,
    private val preloadManager: PreloadManager
) : ViewModel() {

    companion object {
        const val ARGENTINA_MAIN_URL =
            "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_argentina.m3u8"
        const val PLUTO_AR_URL =
            "https://raw.githubusercontent.com/BuddyChewChew/app-m3u-generator/main/playlists/plutotv_ar.m3u"
        const val ARGENTINA_FULL_URL =
            "https://iptv-org.github.io/iptv/countries/ar.m3u"
        const val DEFAULT_PLAYLIST_NAME = "Lista personalizada"
    }

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun updateUrl(value: String) {
        _uiState.update {
            it.copy(urlInput = value, message = null, isError = false)
        }
    }

    fun submitPlaylist(targetUrl: String = _uiState.value.urlInput, filterProvincial: Boolean = false) {
        val cleanUrl = targetUrl.trim()
        if (cleanUrl.isEmpty()) {
            _uiState.update {
                it.copy(message = "Ingresá la URL de una lista M3U.", isError = true)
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

            val result = repository.addPlaylist(cleanUrl, DEFAULT_PLAYLIST_NAME, filterProvincial)

            result.onSuccess { count ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = "Lista cargada correctamente ($count señales activas).",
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

    fun refreshFullMagisCatalog() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null, isError = false) }
            val result = runCatching { preloadManager.preloadAll(clearOld = true) }
            result.onSuccess { total ->
                preloadManager.markPreloaded()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = "Catálogo actualizado: $total señales, películas y series listas.",
                        isError = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = err.message ?: "Error al actualizar catálogo.",
                        isError = true
                    )
                }
            }
        }
    }

    fun loadArgentinaMain() {
        _uiState.update { it.copy(urlInput = ARGENTINA_MAIN_URL) }
        submitPlaylist(ARGENTINA_MAIN_URL, filterProvincial = true)
    }

    fun loadPlutoCinemaAndSeries() {
        _uiState.update { it.copy(urlInput = PLUTO_AR_URL) }
        submitPlaylist(PLUTO_AR_URL, filterProvincial = false)
    }

    fun loadArgentinaFull() {
        _uiState.update { it.copy(urlInput = ARGENTINA_FULL_URL) }
        submitPlaylist(ARGENTINA_FULL_URL, filterProvincial = false)
    }
}

package com.vision.tv.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vision.tv.data.ChannelRepository
import com.vision.tv.data.PreloadManager
import com.vision.tv.data.model.Channel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val isPreloading: Boolean = false,
    val error: String? = null,
    val channels: List<Channel> = emptyList(),
    val favoriteIds: Set<String> = emptySet()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ChannelRepository,
    private val preloadManager: PreloadManager
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        if (!preloadManager.wasPreloaded()) {
            refreshCatalog(clearOld = true)
        }

        viewModelScope.launch {
            repository.getChannels()
                .catch { throwable ->
                    _state.update { current ->
                        current.copy(
                            isLoading = false,
                            error = throwable.message ?: "Error al cargar canales"
                        )
                    }
                }
                .collect { list ->
                    _state.update { current ->
                        current.copy(
                            isLoading = list.isEmpty() && current.isPreloading,
                            error = null,
                            channels = list
                        )
                    }
                }
        }

        viewModelScope.launch {
            repository.getFavoriteIds()
                .catch { }
                .collect { ids ->
                    _state.update { it.copy(favoriteIds = ids.toSet()) }
                }
        }
    }

    fun refreshCatalog(clearOld: Boolean = false) {
        if (_state.value.isPreloading) return
        _state.update { it.copy(isPreloading = true) }
        viewModelScope.launch {
            val total = runCatching { preloadManager.preloadAll(clearOld = clearOld) }.getOrDefault(0)
            if (total > 0) {
                preloadManager.markPreloaded()
            }
            _state.update { current ->
                current.copy(
                    isPreloading = false,
                    isLoading = false
                )
            }
        }
    }

    fun toggleFavorite(channelId: String) {
        viewModelScope.launch {
            runCatching { repository.toggleFavorite(channelId) }
        }
    }
}

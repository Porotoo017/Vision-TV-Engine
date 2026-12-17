package com.vision.tv.player

import androidx.lifecycle.ViewModel
import androidx.media3.common.Player
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playerController: PlayerController
) : ViewModel() {

    val playerState = playerController.state

    fun getPlayer(): Player = playerController.getPlayer()

    fun play(url: String) {
        playerController.play(url)
    }

    fun stop() {
        playerController.stop()
    }

    override fun onCleared() {
        playerController.stop()
        super.onCleared()
    }
}

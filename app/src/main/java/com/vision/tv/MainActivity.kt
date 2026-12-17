package com.vision.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.vision.tv.player.PlayerScreen
import com.vision.tv.ui.HomeScreen
import com.vision.tv.ui.SettingsScreen
import dagger.hilt.android.AndroidEntryPoint

sealed interface AppScreen {
    data object Home : AppScreen
    data object Settings : AppScreen
    data class Player(val url: String) : AppScreen
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }

                    when (val screen = currentScreen) {
                        AppScreen.Home -> {
                            HomeScreen(
                                onChannelClick = { streamUrl ->
                                    currentScreen = AppScreen.Player(streamUrl)
                                },
                                onOpenSettings = {
                                    currentScreen = AppScreen.Settings
                                }
                            )
                        }

                        AppScreen.Settings -> {
                            SettingsScreen(
                                onBack = { currentScreen = AppScreen.Home }
                            )
                        }

                        is AppScreen.Player -> {
                            PlayerScreen(
                                url = screen.url,
                                onBack = { currentScreen = AppScreen.Home }
                            )
                        }
                    }
                }
            }
        }
    }
}

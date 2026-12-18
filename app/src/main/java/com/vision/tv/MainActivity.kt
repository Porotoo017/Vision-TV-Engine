package com.vision.tv

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vision.tv.data.model.Channel
import com.vision.tv.player.PlayerScreen
import com.vision.tv.player.PlayerViewModel
import com.vision.tv.ui.HomeScreen
import com.vision.tv.ui.SettingsScreen
import com.vision.tv.ui.SettingsViewModel
import com.vision.tv.ui.home.HomeViewModel
import com.vision.tv.ui.theme.VisionTVTheme
import dagger.hilt.android.AndroidEntryPoint

sealed interface AppScreen {
    data object Home : AppScreen
    data object Settings : AppScreen
    data class Player(val playlist: List<Channel>, val index: Int) : AppScreen
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val homeViewModel: HomeViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()
    private val playerViewModel: PlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val crashPrefs = getSharedPreferences("vision_crash", Context.MODE_PRIVATE)
        val previousCrash = crashPrefs.getString("last_crash", null)

        setContent {
            VisionTVTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var crashBanner by remember { mutableStateOf(previousCrash) }
                    if (crashBanner != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Registro de error previo detectado",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = crashBanner.orEmpty(),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Button(onClick = {
                                crashPrefs.edit().remove("last_crash").apply()
                                crashBanner = null
                            }) {
                                Text("Continuar a Vision TV")
                            }
                        }
                    } else {
                        var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
                        when (val screen = currentScreen) {
                            AppScreen.Home -> {
                                HomeScreen(
                                    onChannelClick = { list, idx ->
                                        if (list.isNotEmpty()) {
                                            currentScreen = AppScreen.Player(
                                                playlist = list,
                                                index = idx.coerceIn(0, list.lastIndex)
                                            )
                                        }
                                    },
                                    onOpenSettings = {
                                        currentScreen = AppScreen.Settings
                                    },
                                    viewModel = homeViewModel
                                )
                            }

                            AppScreen.Settings -> {
                                SettingsScreen(
                                    onBack = { currentScreen = AppScreen.Home },
                                    viewModel = settingsViewModel
                                )
                            }

                            is AppScreen.Player -> {
                                PlayerScreen(
                                    playlist = screen.playlist,
                                    currentIndex = screen.index,
                                    onSelectIndex = { newIdx ->
                                        if (screen.playlist.isNotEmpty()) {
                                            val wrapped = ((newIdx % screen.playlist.size) + screen.playlist.size) % screen.playlist.size
                                            currentScreen = screen.copy(index = wrapped)
                                        }
                                    },
                                    onBack = { currentScreen = AppScreen.Home },
                                    viewModel = playerViewModel
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

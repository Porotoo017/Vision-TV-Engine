package com.vision.tv.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vision.tv.ui.theme.VisionColors

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel
) {
    val state by viewModel.uiState.collectAsState()

    BackHandler(onBack = onBack)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VisionColors.Background)
    ) {
        val isCompact = maxWidth < 600.dp
        val horizontalPad = if (isCompact) 16.dp else 32.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPad, vertical = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(onClick = onBack, shape = RoundedCornerShape(12.dp)) {
                Text("← Volver")
            }

            Text(
                text = "Ajustes y Fuentes de TV",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = VisionColors.TextPrimary
            )

            Button(
                onClick = { viewModel.refreshFullMagisCatalog() },
                enabled = !state.isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VisionColors.Primary,
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    "🔄 Actualizar catálogo completo (Argentina + Películas + Series)",
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Paquetes rápidos",
                style = MaterialTheme.typography.titleMedium,
                color = VisionColors.TextPrimary,
                fontWeight = FontWeight.SemiBold
            )

            if (isCompact) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.loadArgentinaMain() },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🇦🇷 Principales Argentina (Free-TV)")
                    }

                    OutlinedButton(
                        onClick = { viewModel.loadPlutoCinemaAndSeries() },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🎬 Pluto TV Cine & Series AR")
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.loadArgentinaMain() },
                        enabled = !state.isLoading,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("🇦🇷 Principales Argentina (Free-TV)")
                    }

                    OutlinedButton(
                        onClick = { viewModel.loadPlutoCinemaAndSeries() },
                        enabled = !state.isLoading,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("🎬 Pluto TV Cine & Series AR")
                    }
                }
            }

            OutlinedButton(
                onClick = { viewModel.loadArgentinaFull() },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("📺 Cargar lista completa IPTV-org AR (incluye regionales)")
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Agregar URL M3U personalizada",
                style = MaterialTheme.typography.titleMedium,
                color = VisionColors.TextPrimary,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = state.urlInput,
                onValueChange = viewModel::updateUrl,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("URL de la lista M3U") },
                placeholder = { Text("https://ejemplo.com/lista.m3u") },
                singleLine = true,
                enabled = !state.isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { viewModel.submitPlaylist() }
                )
            )

            Button(
                onClick = { viewModel.submitPlaylist() },
                enabled = !state.isLoading,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar lista manual", fontWeight = FontWeight.SemiBold)
            }

            state.message?.let { feedback ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (state.isError) Color(0xFF5C1A1A) else Color(0xFF143554)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = feedback,
                        modifier = Modifier.padding(16.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = VisionColors.SurfaceElevated),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Fuentes integradas",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = VisionColors.PrimaryGlow
                    )
                    Text(
                        text = "Incluye señales nacionales verificadas de Argentina, transmisiones oficiales en vivo 24hs, canales FAST de Pluto TV en español y estrenos gratuitos vía YouTube oficial.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VisionColors.TextSecondary
                    )
                }
            }
        }
    }
}

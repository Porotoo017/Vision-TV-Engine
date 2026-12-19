package com.vision.tv.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, VisionColors.Border)
            ) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = null, tint = VisionColors.TextPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Volver", color = VisionColors.TextPrimary)
            }

            Text(
                text = "Ajustes y Fuentes · Velo TV",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = VisionColors.TextPrimary
            )

            Button(
                onClick = { viewModel.refreshFullMagisCatalog() },
                enabled = !state.isLoading,
                shape = RoundedCornerShape(12.dp),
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
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    "Actualizar catálogo completo (Argentina + Cine + Series)",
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
                        border = BorderStroke(1.dp, VisionColors.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Tv, contentDescription = null, tint = VisionColors.Gold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Principales Argentina (Free-TV)", color = VisionColors.TextPrimary)
                    }

                    OutlinedButton(
                        onClick = { viewModel.loadPlutoCinemaAndSeries() },
                        enabled = !state.isLoading,
                        border = BorderStroke(1.dp, VisionColors.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Movie, contentDescription = null, tint = VisionColors.Gold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Pluto TV Cine & Series AR", color = VisionColors.TextPrimary)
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
                        border = BorderStroke(1.dp, VisionColors.Border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Tv, contentDescription = null, tint = VisionColors.Gold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Principales Argentina (Free-TV)", color = VisionColors.TextPrimary)
                    }

                    OutlinedButton(
                        onClick = { viewModel.loadPlutoCinemaAndSeries() },
                        enabled = !state.isLoading,
                        border = BorderStroke(1.dp, VisionColors.Border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Movie, contentDescription = null, tint = VisionColors.Gold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Pluto TV Cine & Series AR", color = VisionColors.TextPrimary)
                    }
                }
            }

            OutlinedButton(
                onClick = { viewModel.loadArgentinaFull() },
                enabled = !state.isLoading,
                border = BorderStroke(1.dp, VisionColors.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.LiveTv, contentDescription = null, tint = VisionColors.TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Cargar lista completa IPTV-org AR (incluye regionales)", color = VisionColors.TextPrimary)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Agregar lista M3U personalizada",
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
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VisionColors.Gold,
                    unfocusedBorderColor = VisionColors.Border,
                    focusedTextColor = VisionColors.TextPrimary,
                    unfocusedTextColor = VisionColors.TextPrimary
                ),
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
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VisionColors.Gold,
                    contentColor = Color.Black
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar lista manual", fontWeight = FontWeight.Bold)
            }

            state.message?.let { feedback ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (state.isError) Color(0xFF4A1818) else Color(0xFF142F22)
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
                border = BorderStroke(1.dp, VisionColors.Border),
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
                        color = VisionColors.Gold
                    )
                    Text(
                        text = "Incluye señales principales de Argentina, deportes con cambio rápido, Samsung TV Plus Español, Pluto TV (AR/MX/ES) y canales oficiales gratuitos de cine, series, documentales, dibujos y animé en YouTube con bloqueo de calidad HD.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VisionColors.TextSecondary
                    )
                }
            }
        }
    }
}

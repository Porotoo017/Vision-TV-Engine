package com.vision.tv.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.vision.tv.data.model.Channel
import com.vision.tv.ui.home.HomeViewModel
import com.vision.tv.ui.theme.VisionColors

@Composable
fun HomeScreen(
    onChannelClick: (String) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel
) {
    val state by viewModel.state.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf<String?>(null) }

    val groups = remember(state.channels) {
        state.channels
            .mapNotNull { it.group?.takeIf { g -> g.isNotBlank() } }
            .distinct()
            .sorted()
    }

    val filteredChannels = remember(state.channels, searchQuery, selectedGroup) {
        val q = searchQuery.trim()
        state.channels.filter { ch ->
            val matchesQuery = q.isEmpty() ||
                ch.name.contains(q, ignoreCase = true) ||
                ch.group.orEmpty().contains(q, ignoreCase = true)
            val matchesGroup = selectedGroup == null || ch.group == selectedGroup
            matchesQuery && matchesGroup
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VisionColors.Background)
    ) {
        val isCompact = maxWidth < 700.dp
        val horizontalPad = if (isCompact) 16.dp else 32.dp
        val gridMinSize = if (isCompact) 150.dp else 210.dp

        Column(modifier = Modifier.fillMaxSize()) {

            // ============ TOP BAR ============
            if (isCompact) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPad, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BrandHeader(channelCount = state.channels.size)
                        SettingsHeaderButton(onClick = onOpenSettings)
                    }
                    SearchChannelField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPad, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BrandHeader(channelCount = state.channels.size)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SearchChannelField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.widthIn(min = 240.dp, max = 380.dp)
                        )
                        SettingsHeaderButton(onClick = onOpenSettings)
                    }
                }
            }

            // ============ CATEGORÍAS ============
            if (groups.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = horizontalPad),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    item {
                        CategoryChip(
                            label = "Todos",
                            selected = selectedGroup == null,
                            onClick = { selectedGroup = null }
                        )
                    }
                    items(items = groups, key = { it }) { group ->
                        CategoryChip(
                            label = group,
                            selected = selectedGroup == group,
                            onClick = { selectedGroup = group }
                        )
                    }
                }
            }

            // ============ CONTENIDO ============
            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = VisionColors.Primary)
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Cargando canales...",
                                color = VisionColors.TextSecondary
                            )
                        }
                    }
                }

                filteredChannels.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(horizontalPad)
                        ) {
                            Text(
                                text = if (state.channels.isEmpty()) "📡" else "🔎",
                                style = MaterialTheme.typography.displayLarge
                            )
                            Text(
                                text = if (state.channels.isEmpty()) {
                                    "Todavía no hay canales cargados"
                                } else {
                                    "No se encontraron canales para \"$searchQuery\""
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = VisionColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (state.channels.isEmpty()) {
                                    "Cargá una lista M3U para empezar a ver TV"
                                } else {
                                    "Probá con otra búsqueda o categoría"
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = VisionColors.TextSecondary
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = onOpenSettings,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = "Ir a Ajustes",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = gridMinSize),
                        contentPadding = PaddingValues(horizontal = horizontalPad, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = filteredChannels,
                            key = { it.id }
                        ) { channel ->
                            PremiumChannelCard(
                                channel = channel,
                                onClick = { onChannelClick(channel.url) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandHeader(channelCount: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            VisionColors.Primary,
                            VisionColors.Accent
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "V",
                color = Color.White,
                fontWeight = FontWeight.Black,
                style = MaterialTheme.typography.headlineSmall
            )
        }
        Column {
            Text(
                text = "Vision TV",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = VisionColors.TextPrimary
            )
            Text(
                text = "$channelCount canales disponibles",
                style = MaterialTheme.typography.bodySmall,
                color = VisionColors.TextSecondary
            )
        }
    }
}

@Composable
private fun SearchChannelField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = true,
        placeholder = {
            Text(
                text = "🔍  Buscar canal o categoría...",
                color = VisionColors.TextTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        trailingIcon = if (value.isNotEmpty()) {
            {
                TextButton(onClick = { onValueChange("") }) {
                    Text("✕", color = VisionColors.TextSecondary)
                }
            }
        } else {
            null
        },
        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
private fun SettingsHeaderButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = VisionColors.SurfaceElevated,
            contentColor = VisionColors.TextPrimary
        )
    ) {
        Text(
            text = "⚙  Ajustes",
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ============ CATEGORY CHIP ============
@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    val bgColor = when {
        selected -> VisionColors.Primary
        isFocused -> VisionColors.SurfaceCardFocused
        else -> VisionColors.SurfaceCard
    }
    val textColor = when {
        selected -> Color.White
        isFocused -> VisionColors.TextPrimary
        else -> VisionColors.TextSecondary
    }
    val borderColor = when {
        selected -> VisionColors.PrimaryGlow
        isFocused -> VisionColors.Primary
        else -> VisionColors.Border
    }

    Surface(
        modifier = Modifier
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick),
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (isFocused || selected) 2.dp else 1.dp, borderColor)
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected || isFocused) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ============ CHANNEL CARD PREMIUM ============
@Composable
private fun PremiumChannelCard(
    channel: Channel,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = tween(durationMillis = 180),
        label = "card_scale"
    )

    val cardColor = if (isFocused) VisionColors.SurfaceCardFocused else VisionColors.SurfaceCard
    val borderColor = if (isFocused) VisionColors.PrimaryGlow else VisionColors.Border
    val borderWidth = if (isFocused) 2.dp else 1.dp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {

            // Logo / Imagen del canal
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                VisionColors.SurfaceElevated,
                                VisionColors.Surface
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!channel.logoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = channel.logoUrl,
                        contentDescription = channel.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(8.dp)
                    )
                } else {
                    Text(
                        text = channel.name.take(2).uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = VisionColors.Primary,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Badge categoría + LIVE
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = VisionColors.Primary.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = channel.group?.takeIf { it.isNotBlank() } ?: "General",
                        color = VisionColors.Primary,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Spacer(Modifier.size(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(VisionColors.LiveRed)
                    )
                    Text(
                        text = "LIVE",
                        color = VisionColors.LiveRed,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Nombre del canal
            Text(
                text = channel.name,
                style = MaterialTheme.typography.titleMedium,
                color = VisionColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = MaterialTheme.typography.titleMedium.fontSize * 1.2
            )
        }
    }
}

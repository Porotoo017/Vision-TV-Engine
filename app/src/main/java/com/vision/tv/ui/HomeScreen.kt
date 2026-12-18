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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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

private enum class MagisSection(val label: String, val icon: String) {
    HOME("Inicio", "🏠"),
    ARGENTINA("TV Argentina", "🇦🇷"),
    SPORTS("Deportes", "⚽"),
    NEWS("Noticias", "📰"),
    MOVIES("Películas", "🎬"),
    SERIES("Series", "🍿"),
    DOCS("Documentales", "🌍"),
    KIDS("Dibujos", "🧸"),
    ANIME("Animé", "⛩️"),
    FAVORITES("Favoritos", "⭐")
}

private val MOBILE_BOTTOM_SECTIONS = listOf(
    MagisSection.HOME,
    MagisSection.SPORTS,
    MagisSection.MOVIES,
    MagisSection.SERIES,
    MagisSection.FAVORITES
)

@Composable
fun HomeScreen(
    onChannelClick: (String) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel
) {
    val state by viewModel.state.collectAsState()
    var activeSection by remember { mutableStateOf(MagisSection.HOME) }
    var searchQuery by remember { mutableStateOf("") }
    var movieFilter by remember { mutableStateOf("Todas") }
    var seriesFilter by remember { mutableStateOf("Todas") }
    var docsFilter by remember { mutableStateOf("Todos") }
    var kidsFilter by remember { mutableStateOf("Todos") }
    var animeFilter by remember { mutableStateOf("Todos") }

    // Categorías estrictamente separadas estilo Magis TV
    val argentinaMain = remember(state.channels) {
        state.channels.filter {
            val g = it.group.orEmpty()
            g.equals("Argentina", ignoreCase = true) || g.equals("Música", ignoreCase = true)
        }
    }
    val sportsChannels = remember(state.channels) {
        state.channels.filter { it.group.equals("Deportes", ignoreCase = true) }
    }
    val newsChannels = remember(state.channels) {
        state.channels.filter { it.group.equals("Noticias", ignoreCase = true) }
    }
    val movieChannels = remember(state.channels) {
        state.channels.filter {
            val g = it.group.orEmpty()
            g.equals("Películas VOD", ignoreCase = true) ||
                g.equals("Películas", ignoreCase = true) ||
                g.equals("Cine", ignoreCase = true)
        }.sortedByDescending { it.group.equals("Películas VOD", ignoreCase = true) }
    }
    val seriesChannels = remember(state.channels) {
        state.channels.filter {
            val g = it.group.orEmpty()
            g.equals("Series VOD", ignoreCase = true) ||
                g.equals("Series", ignoreCase = true) ||
                g.equals("Novelas", ignoreCase = true) ||
                g.equals("Comedia", ignoreCase = true)
        }.sortedByDescending { it.group.equals("Series VOD", ignoreCase = true) }
    }
    val docsChannels = remember(state.channels) {
        state.channels.filter {
            val g = it.group.orEmpty()
            g.equals("Documentales VOD", ignoreCase = true) ||
                g.equals("Documentales", ignoreCase = true)
        }.sortedByDescending { it.group.equals("Documentales VOD", ignoreCase = true) }
    }
    val kidsChannels = remember(state.channels) {
        state.channels.filter {
            val g = it.group.orEmpty()
            g.equals("Dibujos VOD", ignoreCase = true) ||
                g.equals("Dibujos Animados", ignoreCase = true) ||
                g.equals("Infantil", ignoreCase = true)
        }.sortedByDescending { it.group.equals("Dibujos VOD", ignoreCase = true) }
    }
    val animeChannels = remember(state.channels) {
        state.channels.filter {
            val g = it.group.orEmpty()
            g.equals("Animé VOD", ignoreCase = true) ||
                g.equals("Animé", ignoreCase = true) ||
                g.equals("Anime", ignoreCase = true)
        }.sortedByDescending { it.group.equals("Animé VOD", ignoreCase = true) }
    }

    val favoriteChannels = remember(state.channels, state.favoriteIds) {
        state.channels.filter { it.id in state.favoriteIds }
    }
    val searchResults = remember(state.channels, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) emptyList()
        else state.channels.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.group.orEmpty().contains(q, ignoreCase = true)
        }
    }

    val heroChannel = remember(argentinaMain, state.channels) {
        argentinaMain.firstOrNull { it.name.equals("Telefe", ignoreCase = true) }
            ?: argentinaMain.firstOrNull()
            ?: state.channels.firstOrNull()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VisionColors.Background)
    ) {
        val isCompact = maxWidth < 720.dp
        val horizontalPad = if (isCompact) 14.dp else 28.dp
        val gridMinSize = if (isCompact) 156.dp else 205.dp

        if (isCompact) {
            // ============ MODO CELULAR (TOP HEADER + TIRA SEPARADA DE CATEGORÍAS + BOTTOM BAR) ============
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VisionColors.Sidebar)
                        .padding(top = 10.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPad),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MagisLogoRow(
                            subtitle = if (state.isPreloading) "Actualizando..." else "${state.channels.size} señales y títulos"
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CompactIconButton(
                                text = if (state.isPreloading) "⏳" else "↻",
                                onClick = { viewModel.refreshCatalog(clearOld = false) }
                            )
                            CompactIconButton(
                                text = "⚙",
                                onClick = onOpenSettings
                            )
                        }
                    }

                    MagisSearchBar(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPad)
                    )

                    // Tira horizontal de estilos separados (1 toque por género)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = horizontalPad),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(MagisSection.entries, key = { "top_tab_${it.name}" }) { sec ->
                            val selected = activeSection == sec && searchQuery.isBlank()
                            CategoryChip(
                                label = "${sec.icon} ${sec.label}",
                                selected = selected,
                                onClick = {
                                    searchQuery = ""
                                    activeSection = sec
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    MagisMainContent(
                        state = state,
                        activeSection = activeSection,
                        searchQuery = searchQuery,
                        searchResults = searchResults,
                        heroChannel = heroChannel,
                        argentinaMain = argentinaMain,
                        sportsChannels = sportsChannels,
                        newsChannels = newsChannels,
                        movieChannels = movieChannels,
                        seriesChannels = seriesChannels,
                        docsChannels = docsChannels,
                        kidsChannels = kidsChannels,
                        animeChannels = animeChannels,
                        movieFilter = movieFilter,
                        onSelectMovieFilter = { movieFilter = it },
                        seriesFilter = seriesFilter,
                        onSelectSeriesFilter = { seriesFilter = it },
                        docsFilter = docsFilter,
                        onSelectDocsFilter = { docsFilter = it },
                        kidsFilter = kidsFilter,
                        onSelectKidsFilter = { kidsFilter = it },
                        animeFilter = animeFilter,
                        onSelectAnimeFilter = { animeFilter = it },
                        favoriteChannels = favoriteChannels,
                        horizontalPad = horizontalPad,
                        gridMinSize = gridMinSize,
                        isCompact = true,
                        onNavigate = { sec ->
                            searchQuery = ""
                            activeSection = sec
                        },
                        onChannelClick = onChannelClick,
                        onToggleFavorite = viewModel::toggleFavorite
                    )
                }

                // Bottom Bar rápido (5 accesos directos ergonómicos)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VisionColors.Sidebar)
                        .padding(horizontal = 6.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MOBILE_BOTTOM_SECTIONS.forEach { sec ->
                        val selected = activeSection == sec && searchQuery.isBlank()
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 2.dp)
                                .clickable {
                                    searchQuery = ""
                                    activeSection = sec
                                },
                            color = if (selected) VisionColors.Primary.copy(alpha = 0.2f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = sec.icon, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = sec.label,
                                    color = if (selected) VisionColors.PrimaryGlow else VisionColors.TextSecondary,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // ============ MODO ANDROID TV / TABLET (SIDEBAR LATERAL CON TODOS LOS GÉNEROS SEPARADOS) ============
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .width(220.dp)
                        .fillMaxHeight()
                        .background(VisionColors.Sidebar)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        MagisLogoRow(
                            subtitle = if (state.isPreloading) "Actualizando..." else "${state.channels.size} señales"
                        )
                        Spacer(Modifier.height(10.dp))

                        MagisSection.entries.forEach { sec ->
                            val selected = activeSection == sec && searchQuery.isBlank()
                            SidebarNavItem(
                                icon = sec.icon,
                                label = sec.label,
                                selected = selected,
                                onClick = {
                                    searchQuery = ""
                                    activeSection = sec
                                }
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SidebarNavItem(
                            icon = if (state.isPreloading) "⏳" else "🔄",
                            label = "Actualizar",
                            selected = false,
                            onClick = { viewModel.refreshCatalog(clearOld = false) }
                        )
                        SidebarNavItem(
                            icon = "⚙",
                            label = "Ajustes",
                            selected = false,
                            onClick = onOpenSettings
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPad, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (searchQuery.isNotBlank()) {
                                    "Resultados de búsqueda"
                                } else {
                                    "${activeSection.icon}  ${activeSection.label}"
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = VisionColors.TextPrimary
                            )
                            Text(
                                text = "Deportes • Películas • Series • Noticias • Documentales • Dibujos • Animé",
                                style = MaterialTheme.typography.bodySmall,
                                color = VisionColors.TextSecondary
                            )
                        }

                        MagisSearchBar(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.widthIn(min = 260.dp, max = 380.dp)
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        MagisMainContent(
                            state = state,
                            activeSection = activeSection,
                            searchQuery = searchQuery,
                            searchResults = searchResults,
                            heroChannel = heroChannel,
                            argentinaMain = argentinaMain,
                            sportsChannels = sportsChannels,
                            newsChannels = newsChannels,
                            movieChannels = movieChannels,
                            seriesChannels = seriesChannels,
                            docsChannels = docsChannels,
                            kidsChannels = kidsChannels,
                            animeChannels = animeChannels,
                            movieFilter = movieFilter,
                            onSelectMovieFilter = { movieFilter = it },
                            seriesFilter = seriesFilter,
                            onSelectSeriesFilter = { seriesFilter = it },
                            docsFilter = docsFilter,
                            onSelectDocsFilter = { docsFilter = it },
                            kidsFilter = kidsFilter,
                            onSelectKidsFilter = { kidsFilter = it },
                            animeFilter = animeFilter,
                            onSelectAnimeFilter = { animeFilter = it },
                            favoriteChannels = favoriteChannels,
                            horizontalPad = horizontalPad,
                            gridMinSize = gridMinSize,
                            isCompact = false,
                            onNavigate = { sec ->
                                searchQuery = ""
                                activeSection = sec
                            },
                            onChannelClick = onChannelClick,
                            onToggleFavorite = viewModel::toggleFavorite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MagisMainContent(
    state: com.vision.tv.ui.home.HomeUiState,
    activeSection: MagisSection,
    searchQuery: String,
    searchResults: List<Channel>,
    heroChannel: Channel?,
    argentinaMain: List<Channel>,
    sportsChannels: List<Channel>,
    newsChannels: List<Channel>,
    movieChannels: List<Channel>,
    seriesChannels: List<Channel>,
    docsChannels: List<Channel>,
    kidsChannels: List<Channel>,
    animeChannels: List<Channel>,
    movieFilter: String,
    onSelectMovieFilter: (String) -> Unit,
    seriesFilter: String,
    onSelectSeriesFilter: (String) -> Unit,
    docsFilter: String,
    onSelectDocsFilter: (String) -> Unit,
    kidsFilter: String,
    onSelectKidsFilter: (String) -> Unit,
    animeFilter: String,
    onSelectAnimeFilter: (String) -> Unit,
    favoriteChannels: List<Channel>,
    horizontalPad: androidx.compose.ui.unit.Dp,
    gridMinSize: androidx.compose.ui.unit.Dp,
    isCompact: Boolean,
    onNavigate: (MagisSection) -> Unit,
    onChannelClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    when {
        state.isLoading && state.channels.isEmpty() -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = VisionColors.Primary)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Cargando señales, logos y portadas...",
                        color = VisionColors.TextSecondary
                    )
                }
            }
        }

        searchQuery.isNotBlank() -> {
            if (searchResults.isEmpty()) {
                EmptyStateBox(
                    icon = "🔎",
                    title = "Sin resultados para \"$searchQuery\"",
                    subtitle = "Probá con Telefe, ESPN, TyC, Discovery, Naruto o Película",
                    ctaLabel = "Limpiar búsqueda",
                    onCta = { onNavigate(activeSection) }
                )
            } else {
                MagisGridSection(
                    itemsList = searchResults,
                    favoriteIds = state.favoriteIds,
                    horizontalPad = horizontalPad,
                    gridMinSize = gridMinSize,
                    onChannelClick = onChannelClick,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }

        activeSection == MagisSection.HOME -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                if (heroChannel != null) {
                    item {
                        MagisHeroBanner(
                            channel = heroChannel,
                            isFavorite = heroChannel.id in state.favoriteIds,
                            horizontalPad = horizontalPad,
                            isCompact = isCompact,
                            onPlay = { onChannelClick(heroChannel.url) },
                            onToggleFavorite = { onToggleFavorite(heroChannel.id) },
                            quickChannels = (argentinaMain + sportsChannels + newsChannels)
                                .distinctBy { it.id }
                                .take(8),
                            onQuickPlay = onChannelClick
                        )
                    }
                }

                if (argentinaMain.isNotEmpty()) {
                    item {
                        MagisCarouselRow(
                            title = "🇦🇷 TV Argentina (Principales)",
                            badge = "EN VIVO",
                            channels = argentinaMain,
                            favoriteIds = state.favoriteIds,
                            horizontalPad = horizontalPad,
                            isCompact = isCompact,
                            onSeeAll = { onNavigate(MagisSection.ARGENTINA) },
                            onChannelClick = onChannelClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }

                if (sportsChannels.isNotEmpty()) {
                    item {
                        MagisCarouselRow(
                            title = "⚽ Deportes Premium",
                            badge = "DEPORTES",
                            channels = sportsChannels.take(25),
                            favoriteIds = state.favoriteIds,
                            horizontalPad = horizontalPad,
                            isCompact = isCompact,
                            onSeeAll = { onNavigate(MagisSection.SPORTS) },
                            onChannelClick = onChannelClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }

                if (newsChannels.isNotEmpty()) {
                    item {
                        MagisCarouselRow(
                            title = "📰 Noticias 24 Horas",
                            badge = "24/7",
                            channels = newsChannels,
                            favoriteIds = state.favoriteIds,
                            horizontalPad = horizontalPad,
                            isCompact = isCompact,
                            onSeeAll = { onNavigate(MagisSection.NEWS) },
                            onChannelClick = onChannelClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }

                if (movieChannels.isNotEmpty()) {
                    item {
                        MagisCarouselRow(
                            title = "🎬 Películas y Cine",
                            badge = "PORTADAS + 24H",
                            channels = movieChannels.take(25),
                            favoriteIds = state.favoriteIds,
                            horizontalPad = horizontalPad,
                            isCompact = isCompact,
                            onSeeAll = { onNavigate(MagisSection.MOVIES) },
                            onChannelClick = onChannelClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }

                if (seriesChannels.isNotEmpty()) {
                    item {
                        MagisCarouselRow(
                            title = "🍿 Series y Novelas",
                            badge = "SERIES",
                            channels = seriesChannels.take(25),
                            favoriteIds = state.favoriteIds,
                            horizontalPad = horizontalPad,
                            isCompact = isCompact,
                            onSeeAll = { onNavigate(MagisSection.SERIES) },
                            onChannelClick = onChannelClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }

                if (docsChannels.isNotEmpty()) {
                    item {
                        MagisCarouselRow(
                            title = "🌍 Documentales y Ciencia",
                            badge = "DOCU",
                            channels = docsChannels.take(25),
                            favoriteIds = state.favoriteIds,
                            horizontalPad = horizontalPad,
                            isCompact = isCompact,
                            onSeeAll = { onNavigate(MagisSection.DOCS) },
                            onChannelClick = onChannelClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }

                if (kidsChannels.isNotEmpty()) {
                    item {
                        MagisCarouselRow(
                            title = "🧸 Dibujos Animados e Infantil",
                            badge = "KIDS",
                            channels = kidsChannels.take(25),
                            favoriteIds = state.favoriteIds,
                            horizontalPad = horizontalPad,
                            isCompact = isCompact,
                            onSeeAll = { onNavigate(MagisSection.KIDS) },
                            onChannelClick = onChannelClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }

                if (animeChannels.isNotEmpty()) {
                    item {
                        MagisCarouselRow(
                            title = "⛩️ Animé en Español",
                            badge = "ANIMÉ",
                            channels = animeChannels.take(25),
                            favoriteIds = state.favoriteIds,
                            horizontalPad = horizontalPad,
                            isCompact = isCompact,
                            onSeeAll = { onNavigate(MagisSection.ANIME) },
                            onChannelClick = onChannelClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }
            }
        }

        activeSection == MagisSection.ARGENTINA -> {
            MagisGridSection(
                itemsList = argentinaMain,
                favoriteIds = state.favoriteIds,
                horizontalPad = horizontalPad,
                gridMinSize = gridMinSize,
                onChannelClick = onChannelClick,
                onToggleFavorite = onToggleFavorite
            )
        }

        activeSection == MagisSection.SPORTS -> {
            MagisGridSection(
                itemsList = sportsChannels,
                favoriteIds = state.favoriteIds,
                horizontalPad = horizontalPad,
                gridMinSize = gridMinSize,
                onChannelClick = onChannelClick,
                onToggleFavorite = onToggleFavorite
            )
        }

        activeSection == MagisSection.NEWS -> {
            MagisGridSection(
                itemsList = newsChannels,
                favoriteIds = state.favoriteIds,
                horizontalPad = horizontalPad,
                gridMinSize = gridMinSize,
                onChannelClick = onChannelClick,
                onToggleFavorite = onToggleFavorite
            )
        }

        activeSection == MagisSection.MOVIES -> {
            val filters = listOf(
                "Todas", "Con Portada VOD", "Canales 24hs", "Acción",
                "Terror", "Comedia", "Drama", "Suspenso", "Clásico", "Sci-Fi"
            )
            val filtered = remember(movieChannels, movieFilter) {
                when (movieFilter) {
                    "Todas" -> movieChannels
                    "Con Portada VOD" -> movieChannels.filter { it.group.equals("Películas VOD", ignoreCase = true) }
                    "Canales 24hs" -> movieChannels.filterNot { it.group.equals("Películas VOD", ignoreCase = true) }
                    "Sci-Fi" -> movieChannels.filter { it.name.contains("sci-fi", ignoreCase = true) }
                    else -> movieChannels.filter { it.name.contains(movieFilter, ignoreCase = true) }
                }
            }
            FilteredGridContainer(
                filters = filters,
                selectedFilter = movieFilter,
                onSelectFilter = onSelectMovieFilter,
                itemsList = filtered,
                favoriteIds = state.favoriteIds,
                horizontalPad = horizontalPad,
                gridMinSize = gridMinSize,
                onChannelClick = onChannelClick,
                onToggleFavorite = onToggleFavorite
            )
        }

        activeSection == MagisSection.SERIES -> {
            val filters = listOf("Todas", "Series VOD", "Series 24hs", "Novelas", "Comedia")
            val filtered = remember(seriesChannels, seriesFilter) {
                when (seriesFilter) {
                    "Todas" -> seriesChannels
                    "Series 24hs" -> seriesChannels.filter { it.group.equals("Series", ignoreCase = true) }
                    else -> seriesChannels.filter { it.group.equals(seriesFilter, ignoreCase = true) }
                }
            }
            FilteredGridContainer(
                filters = filters,
                selectedFilter = seriesFilter,
                onSelectFilter = onSelectSeriesFilter,
                itemsList = filtered,
                favoriteIds = state.favoriteIds,
                horizontalPad = horizontalPad,
                gridMinSize = gridMinSize,
                onChannelClick = onChannelClick,
                onToggleFavorite = onToggleFavorite
            )
        }

        activeSection == MagisSection.DOCS -> {
            val filters = listOf("Todos", "Documentales VOD", "Canales 24hs")
            val filtered = remember(docsChannels, docsFilter) {
                when (docsFilter) {
                    "Todos" -> docsChannels
                    "Documentales VOD" -> docsChannels.filter { it.group.equals("Documentales VOD", ignoreCase = true) }
                    else -> docsChannels.filterNot { it.group.equals("Documentales VOD", ignoreCase = true) }
                }
            }
            FilteredGridContainer(
                filters = filters,
                selectedFilter = docsFilter,
                onSelectFilter = onSelectDocsFilter,
                itemsList = filtered,
                favoriteIds = state.favoriteIds,
                horizontalPad = horizontalPad,
                gridMinSize = gridMinSize,
                onChannelClick = onChannelClick,
                onToggleFavorite = onToggleFavorite
            )
        }

        activeSection == MagisSection.KIDS -> {
            val filters = listOf("Todos", "Dibujos VOD", "Canales 24hs")
            val filtered = remember(kidsChannels, kidsFilter) {
                when (kidsFilter) {
                    "Todos" -> kidsChannels
                    "Dibujos VOD" -> kidsChannels.filter { it.group.equals("Dibujos VOD", ignoreCase = true) }
                    else -> kidsChannels.filterNot { it.group.equals("Dibujos VOD", ignoreCase = true) }
                }
            }
            FilteredGridContainer(
                filters = filters,
                selectedFilter = kidsFilter,
                onSelectFilter = onSelectKidsFilter,
                itemsList = filtered,
                favoriteIds = state.favoriteIds,
                horizontalPad = horizontalPad,
                gridMinSize = gridMinSize,
                onChannelClick = onChannelClick,
                onToggleFavorite = onToggleFavorite
            )
        }

        activeSection == MagisSection.ANIME -> {
            val filters = listOf("Todos", "Animé VOD", "Canales 24hs")
            val filtered = remember(animeChannels, animeFilter) {
                when (animeFilter) {
                    "Todos" -> animeChannels
                    "Animé VOD" -> animeChannels.filter { it.group.equals("Animé VOD", ignoreCase = true) }
                    else -> animeChannels.filterNot { it.group.equals("Animé VOD", ignoreCase = true) }
                }
            }
            FilteredGridContainer(
                filters = filters,
                selectedFilter = animeFilter,
                onSelectFilter = onSelectAnimeFilter,
                itemsList = filtered,
                favoriteIds = state.favoriteIds,
                horizontalPad = horizontalPad,
                gridMinSize = gridMinSize,
                onChannelClick = onChannelClick,
                onToggleFavorite = onToggleFavorite
            )
        }

        activeSection == MagisSection.FAVORITES -> {
            if (favoriteChannels.isEmpty()) {
                EmptyStateBox(
                    icon = "⭐",
                    title = "Todavía no tenés favoritos",
                    subtitle = "Tocá la estrella ☆ en cualquier canal, película, serie o animé para guardarlo acá",
                    ctaLabel = "Explorar Inicio",
                    onCta = { onNavigate(MagisSection.HOME) }
                )
            } else {
                MagisGridSection(
                    itemsList = favoriteChannels,
                    favoriteIds = state.favoriteIds,
                    horizontalPad = horizontalPad,
                    gridMinSize = gridMinSize,
                    onChannelClick = onChannelClick,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }
    }
}

@Composable
private fun FilteredGridContainer(
    filters: List<String>,
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
    itemsList: List<Channel>,
    favoriteIds: Set<String>,
    horizontalPad: androidx.compose.ui.unit.Dp,
    gridMinSize: androidx.compose.ui.unit.Dp,
    onChannelClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPad, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters, key = { it }) { f ->
                CategoryChip(
                    label = f,
                    selected = selectedFilter == f,
                    onClick = { onSelectFilter(f) }
                )
            }
        }
        MagisGridSection(
            itemsList = itemsList,
            favoriteIds = favoriteIds,
            horizontalPad = horizontalPad,
            gridMinSize = gridMinSize,
            onChannelClick = onChannelClick,
            onToggleFavorite = onToggleFavorite
        )
    }
}

@Composable
private fun MagisHeroBanner(
    channel: Channel,
    isFavorite: Boolean,
    horizontalPad: androidx.compose.ui.unit.Dp,
    isCompact: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    quickChannels: List<Channel>,
    onQuickPlay: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPad, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = VisionColors.SurfaceElevated),
            border = BorderStroke(1.dp, VisionColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                VisionColors.SurfaceElevated,
                                VisionColors.Primary.copy(alpha = 0.28f),
                                VisionColors.SurfaceCard
                            )
                        )
                    )
                    .padding(if (isCompact) 18.dp else 26.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = VisionColors.LiveRed,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "● EN VIVO",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                color = VisionColors.Primary.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "DESTACADO ARGENTINA",
                                    color = VisionColors.PrimaryGlow,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = channel.name,
                            style = if (isCompact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = VisionColors.TextPrimary
                        )

                        Text(
                            text = "Deportes, películas, series, documentales, dibujos animados y animé separados por categoría.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VisionColors.TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onPlay,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VisionColors.Primary,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("▶  Ver Ahora", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onToggleFavorite,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, VisionColors.BorderFocused)
                            ) {
                                Text(
                                    text = if (isFavorite) "★ Guardado" else "☆ Favorito",
                                    color = if (isFavorite) VisionColors.Gold else VisionColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    if (!isCompact && !channel.logoUrl.isNullOrBlank()) {
                        Spacer(Modifier.width(20.dp))
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFF1D283A))
                                .padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = channel.logoUrl,
                                contentDescription = channel.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        if (quickChannels.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickChannels, key = { "quick_${it.id}" }) { q ->
                    Surface(
                        modifier = Modifier
                            .focusable()
                            .clickable { onQuickPlay(q.url) },
                        color = VisionColors.SurfaceCard,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, VisionColors.Border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(VisionColors.LiveRed)
                            )
                            Text(
                                text = q.name,
                                color = VisionColors.TextPrimary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MagisCarouselRow(
    title: String,
    badge: String,
    channels: List<Channel>,
    favoriteIds: Set<String>,
    horizontalPad: androidx.compose.ui.unit.Dp,
    isCompact: Boolean,
    onSeeAll: () -> Unit,
    onChannelClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPad),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = VisionColors.TextPrimary
                )
                Surface(
                    color = VisionColors.Primary.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = badge,
                        color = VisionColors.PrimaryGlow,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            TextButton(onClick = onSeeAll) {
                Text(
                    text = "Ver todo →",
                    color = VisionColors.PrimaryGlow,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPad),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(channels, key = { "${title}_${it.id}" }) { ch ->
                MagisChannelCard(
                    channel = ch,
                    isFavorite = ch.id in favoriteIds,
                    onClick = { onChannelClick(ch.url) },
                    onToggleFavorite = { onToggleFavorite(ch.id) },
                    modifier = Modifier.width(if (isCompact) 175.dp else 210.dp)
                )
            }
        }
    }
}

@Composable
private fun MagisGridSection(
    itemsList: List<Channel>,
    favoriteIds: Set<String>,
    horizontalPad: androidx.compose.ui.unit.Dp,
    gridMinSize: androidx.compose.ui.unit.Dp,
    onChannelClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = gridMinSize),
        contentPadding = PaddingValues(horizontal = horizontalPad, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(items = itemsList, key = { it.id }) { ch ->
            MagisChannelCard(
                channel = ch,
                isFavorite = ch.id in favoriteIds,
                onClick = { onChannelClick(ch.url) },
                onToggleFavorite = { onToggleFavorite(ch.id) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun MagisChannelCard(
    channel: Channel,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    var imageFailed by remember(channel.logoUrl) { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = tween(durationMillis = 160),
        label = "magis_card_scale"
    )

    val group = channel.group.orEmpty()
    val isVod = group.contains("VOD", ignoreCase = true)
    val isYouTube = channel.url.contains("youtube.com", ignoreCase = true) ||
        channel.url.contains("youtu.be", ignoreCase = true)

    val badgeLabel = when {
        group.equals("Películas VOD", ignoreCase = true) -> "PELÍCULA"
        group.equals("Series VOD", ignoreCase = true) -> "SERIE"
        group.equals("Documentales VOD", ignoreCase = true) -> "DOCU"
        group.equals("Dibujos VOD", ignoreCase = true) -> "DIBUJOS"
        group.equals("Animé VOD", ignoreCase = true) -> "ANIMÉ"
        isYouTube -> "YT VIVO"
        else -> "EN VIVO"
    }

    Card(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isFocused) VisionColors.SurfaceCardFocused else VisionColors.SurfaceCard
        ),
        border = BorderStroke(
            width = if (isFocused) 2.dp else 1.dp,
            color = if (isFocused) VisionColors.PrimaryGlow else VisionColors.Border
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(11.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isVod) 124.dp else 104.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.linearGradient(
                            colors = if (isVod) {
                                listOf(VisionColors.SurfaceElevated, VisionColors.Background)
                            } else {
                                listOf(Color(0xFF1F2B3E), Color(0xFF141D2C))
                            }
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!channel.logoUrl.isNullOrBlank() && !imageFailed) {
                    AsyncImage(
                        model = channel.logoUrl,
                        contentDescription = channel.name,
                        contentScale = if (isVod) ContentScale.Crop else ContentScale.Fit,
                        onError = { imageFailed = true },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (isVod) 0.dp else 10.dp)
                    )
                    if (isVod) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.55f)
                                        )
                                    )
                                )
                        )
                    }
                } else {
                    Text(
                        text = channel.name.take(2).uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = VisionColors.PrimaryGlow,
                        fontWeight = FontWeight.Black
                    )
                }

                // Favorito arriba a la derecha
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clickable(onClick = onToggleFavorite),
                    color = Color.Black.copy(alpha = 0.68f),
                    shape = CircleShape
                ) {
                    Text(
                        text = if (isFavorite) "★" else "☆",
                        color = if (isFavorite) VisionColors.Gold else Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                // Badge arriba a la izquierda (PELÍCULA / SERIE / DOCU / ANIMÉ / EN VIVO)
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                    color = if (isVod) VisionColors.Secondary else VisionColors.LiveRed,
                    shape = RoundedCornerShape(5.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        color = if (isVod) Color.Black else Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(Modifier.height(9.dp))

            Text(
                text = group.takeIf { it.isNotBlank() } ?: "General",
                color = VisionColors.PrimaryGlow,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(3.dp))

            Text(
                text = channel.name,
                style = MaterialTheme.typography.titleSmall,
                color = VisionColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SidebarNavItem(
    icon: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick),
        color = when {
            selected -> VisionColors.Primary.copy(alpha = 0.24f)
            isFocused -> VisionColors.SurfaceCardFocused
            else -> Color.Transparent
        },
        shape = RoundedCornerShape(12.dp),
        border = when {
            isFocused -> BorderStroke(1.5.dp, VisionColors.PrimaryGlow)
            selected -> BorderStroke(1.dp, VisionColors.Primary.copy(alpha = 0.6f))
            else -> null
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = icon, style = MaterialTheme.typography.titleMedium)
            Text(
                text = label,
                color = if (selected || isFocused) Color.White else VisionColors.TextSecondary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected || isFocused) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MagisLogoRow(subtitle: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(VisionColors.Primary, VisionColors.PrimaryGlow)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "V",
                color = Color.White,
                fontWeight = FontWeight.Black,
                style = MaterialTheme.typography.titleLarge
            )
        }
        Column {
            Text(
                text = "VISION TV",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = VisionColors.TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = VisionColors.PrimaryGlow
            )
        }
    }
}

@Composable
private fun MagisSearchBar(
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
                text = "🔍 Buscar canal, película, serie o animé...",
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
private fun CompactIconButton(text: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        color = VisionColors.SurfaceCard,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, VisionColors.Border)
    ) {
        Text(
            text = text,
            color = VisionColors.TextPrimary,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick),
        color = when {
            selected -> VisionColors.Primary
            isFocused -> VisionColors.SurfaceCardFocused
            else -> VisionColors.SurfaceCard
        },
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = if (isFocused || selected) 1.5.dp else 1.dp,
            color = when {
                selected -> VisionColors.PrimaryGlow
                isFocused -> VisionColors.PrimaryGlow
                else -> VisionColors.Border
            }
        )
    ) {
        Text(
            text = label,
            color = if (selected || isFocused) Color.White else VisionColors.TextSecondary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected || isFocused) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            maxLines = 1
        )
    }
}

@Composable
private fun EmptyStateBox(
    icon: String,
    title: String,
    subtitle: String,
    ctaLabel: String,
    onCta: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(28.dp)
        ) {
            Text(text = icon, style = MaterialTheme.typography.displayMedium)
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = VisionColors.TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = VisionColors.TextSecondary
            )
            Spacer(Modifier.height(4.dp))
            Button(onClick = onCta, shape = RoundedCornerShape(12.dp)) {
                Text(ctaLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

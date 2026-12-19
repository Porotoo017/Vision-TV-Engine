package com.vision.tv.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.vision.tv.R
import com.vision.tv.data.model.Channel
import com.vision.tv.ui.home.HomeViewModel
import com.vision.tv.ui.theme.VisionColors
import kotlinx.coroutines.delay

private enum class MagisSection(val label: String, val icon: ImageVector) {
    HOME("Inicio", Icons.Rounded.Home),
    ARGENTINA("TV Argentina", Icons.Rounded.Tv),
    SPORTS("Deportes", Icons.Rounded.SportsSoccer),
    NEWS("Noticias", Icons.Rounded.Newspaper),
    MOVIES("Películas", Icons.Rounded.Movie),
    SERIES("Series", Icons.Rounded.LiveTv),
    DOCS("Documentales", Icons.Rounded.Public),
    KIDS("Dibujos", Icons.Rounded.ChildCare),
    ANIME("Animé", Icons.Rounded.AutoAwesome),
    FAVORITES("Favoritos", Icons.Rounded.Favorite)
}

private val MOBILE_BOTTOM_SECTIONS = listOf(
    MagisSection.HOME,
    MagisSection.SPORTS,
    MagisSection.MOVIES,
    MagisSection.SERIES,
    MagisSection.FAVORITES
)

private data class HeroSlide(
    val eyebrow: String,
    val title: String,
    val subtitle: String,
    val tags: List<String>,
    val imageRes: Int,
    val targetSection: MagisSection,
    val isLive: Boolean
)

private val HERO_SLIDES = listOf(
    HeroSlide(
        eyebrow = "ESTRENOS & CLÁSICOS EN ESPAÑOL",
        title = "Cine Sin Límites en Alta Definición",
        subtitle = "Películas completas en audio latino, acción, suspenso y canales de cine 24/7 listos al instante.",
        tags = listOf("FHD 1080p", "AUDIO LATINO", "ON DEMAND"),
        imageRes = R.drawable.hero_cinema,
        targetSection = MagisSection.MOVIES,
        isLive = false
    ),
    HeroSlide(
        eyebrow = "TRANSMISIÓN EN DIRECTO",
        title = "Fútbol y Deportes de Primer Nivel",
        subtitle = "Señales deportivas con cambio rápido, baja latencia y cobertura de torneos internacionales.",
        tags = listOf("EN VIVO", "BAJA LATENCIA", "HD"),
        imageRes = R.drawable.hero_sports,
        targetSection = MagisSection.SPORTS,
        isLive = true
    ),
    HeroSlide(
        eyebrow = "SERIES & CIENCIA FICCIÓN",
        title = "Maratones de Series y Acción",
        subtitle = "Drama, thriller y ciencia ficción en español con portadas cinematográficas y calidad bloqueada en HD.",
        tags = listOf("SERIES HD", "ESPAÑOL", "ESTRENOS"),
        imageRes = R.drawable.hero_scifi,
        targetSection = MagisSection.SERIES,
        isLive = false
    ),
    HeroSlide(
        eyebrow = "EXPLORACIÓN & CIENCIA",
        title = "Documentales del Mundo en 1080p",
        subtitle = "BBC Earth, BBC Historia, Curiosity y DW Documental reunidos en una sala editorial sin ruido.",
        tags = listOf("NATURALEZA", "HISTORIA", "FULL HD"),
        imageRes = R.drawable.hero_docs,
        targetSection = MagisSection.DOCS,
        isLive = false
    ),
    HeroSlide(
        eyebrow = "ANIMÉ & FAMILIA",
        title = "Animé Clásico y Dibujos 24hs",
        subtitle = "Anime Visión, clásicos doblados al español latino y entretenimiento seguro para toda la familia.",
        tags = listOf("DOBLADO", "24/7", "FAMILIA"),
        imageRes = R.drawable.hero_anime,
        targetSection = MagisSection.ANIME,
        isLive = false
    )
)

@Composable
fun HomeScreen(
    onChannelClick: (List<Channel>, Int) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel
) {
    val state by viewModel.state.collectAsState()
    val activeSection = remember(state.activeSectionName) {
        MagisSection.entries.firstOrNull { it.name == state.activeSectionName } ?: MagisSection.HOME
    }
    val searchQuery = state.searchQuery
    var detailsTarget by remember { mutableStateOf<Pair<List<Channel>, Int>?>(null) }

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
            g.equals("Documentales VOD", ignoreCase = true) || g.equals("Documentales", ignoreCase = true)
        }.sortedByDescending { it.group.equals("Documentales VOD", ignoreCase = true) }
    }
    val kidsChannels = remember(state.channels) {
        state.channels.filter {
            val g = it.group.orEmpty()
            g.equals("Dibujos VOD", ignoreCase = true) || g.equals("Dibujos Animados", ignoreCase = true)
        }.sortedByDescending { it.group.equals("Dibujos VOD", ignoreCase = true) }
    }
    val animeChannels = remember(state.channels) {
        state.channels.filter {
            val g = it.group.orEmpty()
            g.equals("Animé VOD", ignoreCase = true) || g.equals("Animé", ignoreCase = true)
        }.sortedByDescending { it.group.equals("Animé VOD", ignoreCase = true) }
    }
    val favoriteChannels = remember(state.channels, state.favoriteIds) {
        state.channels.filter { state.favoriteIds.contains(it.id) }
    }

    val filteredMovies = remember(movieChannels, state.movieFilter) {
        when (state.movieFilter) {
            "A la carta" -> movieChannels.filter { it.group.equals("Películas VOD", ignoreCase = true) }
            "Canales 24hs" -> movieChannels.filterNot { it.group.equals("Películas VOD", ignoreCase = true) }
            else -> movieChannels
        }
    }
    val filteredSeries = remember(seriesChannels, state.seriesFilter) {
        when (state.seriesFilter) {
            "A la carta" -> seriesChannels.filter { it.group.equals("Series VOD", ignoreCase = true) }
            "Canales 24hs" -> seriesChannels.filterNot { it.group.equals("Series VOD", ignoreCase = true) }
            else -> seriesChannels
        }
    }
    val filteredDocs = remember(docsChannels, state.docsFilter) {
        when (state.docsFilter) {
            "Documentales VOD" -> docsChannels.filter { it.group.equals("Documentales VOD", ignoreCase = true) }
            "Canales 24hs" -> docsChannels.filterNot { it.group.equals("Documentales VOD", ignoreCase = true) }
            else -> docsChannels
        }
    }
    val filteredKids = remember(kidsChannels, state.kidsFilter) {
        when (state.kidsFilter) {
            "Episodios VOD" -> kidsChannels.filter { it.group.equals("Dibujos VOD", ignoreCase = true) }
            "Canales 24hs" -> kidsChannels.filterNot { it.group.equals("Dibujos VOD", ignoreCase = true) }
            else -> kidsChannels
        }
    }
    val filteredAnime = remember(animeChannels, state.animeFilter) {
        when (state.animeFilter) {
            "Episodios VOD" -> animeChannels.filter { it.group.equals("Animé VOD", ignoreCase = true) }
            "Canales 24hs" -> animeChannels.filterNot { it.group.equals("Animé VOD", ignoreCase = true) }
            else -> animeChannels
        }
    }

    val displayedSectionList = remember(
        activeSection,
        searchQuery,
        state.channels,
        argentinaMain,
        sportsChannels,
        newsChannels,
        filteredMovies,
        filteredSeries,
        filteredDocs,
        filteredKids,
        filteredAnime,
        favoriteChannels
    ) {
        val base = when (activeSection) {
            MagisSection.HOME -> state.channels
            MagisSection.ARGENTINA -> argentinaMain
            MagisSection.SPORTS -> sportsChannels
            MagisSection.NEWS -> newsChannels
            MagisSection.MOVIES -> filteredMovies
            MagisSection.SERIES -> filteredSeries
            MagisSection.DOCS -> filteredDocs
            MagisSection.KIDS -> filteredKids
            MagisSection.ANIME -> filteredAnime
            MagisSection.FAVORITES -> favoriteChannels
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) base
        else state.channels.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.group.orEmpty().contains(q, ignoreCase = true)
        }
    }

    detailsTarget?.let { (list, idx) ->
        val item = list.getOrNull(idx)
        if (item != null) {
            ContentDetailsDialog(
                channel = item,
                isFavorite = state.favoriteIds.contains(item.id),
                onPlay = {
                    detailsTarget = null
                    onChannelClick(list, idx)
                },
                onToggleFavorite = { viewModel.toggleFavorite(item.id) },
                onDismiss = { detailsTarget = null }
            )
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VisionColors.Background)
    ) {
        val isTvLayout = maxWidth >= 720.dp

        if (isTvLayout) {
            Row(modifier = Modifier.fillMaxSize()) {
                VeloSidebar(
                    activeSection = activeSection,
                    totalCount = state.channels.size,
                    isPreloading = state.isPreloading,
                    onSelectSection = { viewModel.selectSection(it.name) },
                    onRefresh = { viewModel.refreshCatalog(clearOld = false) },
                    onOpenSettings = onOpenSettings
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    VeloTopBar(
                        section = activeSection,
                        searchQuery = searchQuery,
                        onSearchChange = viewModel::updateSearchQuery,
                        isCompact = false,
                        isPreloading = state.isPreloading,
                        onRefresh = { viewModel.refreshCatalog(clearOld = false) },
                        onOpenSettings = onOpenSettings
                    )

                    HomeContentBody(
                        isCompact = false,
                        activeSection = activeSection,
                        searchQuery = searchQuery,
                        isLoading = state.isLoading,
                        isPreloading = state.isPreloading,
                        totalChannels = state.channels.size,
                        argentinaMain = argentinaMain,
                        sportsChannels = sportsChannels,
                        newsChannels = newsChannels,
                        movieChannels = movieChannels,
                        seriesChannels = seriesChannels,
                        docsChannels = docsChannels,
                        kidsChannels = kidsChannels,
                        animeChannels = animeChannels,
                        displayedList = displayedSectionList,
                        favoriteIds = state.favoriteIds,
                        movieFilter = state.movieFilter,
                        seriesFilter = state.seriesFilter,
                        docsFilter = state.docsFilter,
                        kidsFilter = state.kidsFilter,
                        animeFilter = state.animeFilter,
                        onSelectMovieFilter = viewModel::selectMovieFilter,
                        onSelectSeriesFilter = viewModel::selectSeriesFilter,
                        onSelectDocsFilter = viewModel::selectDocsFilter,
                        onSelectKidsFilter = viewModel::selectKidsFilter,
                        onSelectAnimeFilter = viewModel::selectAnimeFilter,
                        onSelectSection = { viewModel.selectSection(it.name) },
                        onChannelClick = onChannelClick,
                        onShowDetails = { list, idx -> detailsTarget = list to idx },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onRefresh = { viewModel.refreshCatalog(clearOld = false) }
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                VeloTopBar(
                    section = activeSection,
                    searchQuery = searchQuery,
                    onSearchChange = viewModel::updateSearchQuery,
                    isCompact = true,
                    isPreloading = state.isPreloading,
                    onRefresh = { viewModel.refreshCatalog(clearOld = false) },
                    onOpenSettings = onOpenSettings
                )

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(MagisSection.entries) { section ->
                        val selected = section == activeSection
                        Surface(
                            onClick = { viewModel.selectSection(section.name) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) VisionColors.Primary else VisionColors.SurfaceCard,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) VisionColors.Gold.copy(alpha = 0.6f) else VisionColors.Border
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = section.icon,
                                    contentDescription = null,
                                    tint = if (selected) Color.White else VisionColors.Gold.copy(alpha = 0.8f),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = section.label,
                                    color = if (selected) Color.White else VisionColors.TextSecondary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    HomeContentBody(
                        isCompact = true,
                        activeSection = activeSection,
                        searchQuery = searchQuery,
                        isLoading = state.isLoading,
                        isPreloading = state.isPreloading,
                        totalChannels = state.channels.size,
                        argentinaMain = argentinaMain,
                        sportsChannels = sportsChannels,
                        newsChannels = newsChannels,
                        movieChannels = movieChannels,
                        seriesChannels = seriesChannels,
                        docsChannels = docsChannels,
                        kidsChannels = kidsChannels,
                        animeChannels = animeChannels,
                        displayedList = displayedSectionList,
                        favoriteIds = state.favoriteIds,
                        movieFilter = state.movieFilter,
                        seriesFilter = state.seriesFilter,
                        docsFilter = state.docsFilter,
                        kidsFilter = state.kidsFilter,
                        animeFilter = state.animeFilter,
                        onSelectMovieFilter = viewModel::selectMovieFilter,
                        onSelectSeriesFilter = viewModel::selectSeriesFilter,
                        onSelectDocsFilter = viewModel::selectDocsFilter,
                        onSelectKidsFilter = viewModel::selectKidsFilter,
                        onSelectAnimeFilter = viewModel::selectAnimeFilter,
                        onSelectSection = { viewModel.selectSection(it.name) },
                        onChannelClick = onChannelClick,
                        onShowDetails = { list, idx -> detailsTarget = list to idx },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onRefresh = { viewModel.refreshCatalog(clearOld = false) }
                    )
                }

                VeloBottomNavBar(
                    activeSection = activeSection,
                    onSelectSection = { viewModel.selectSection(it.name) }
                )
            }
        }
    }
}

@Composable
private fun VeloBrandMark(compact: Boolean = false) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.brand_mark),
            contentDescription = "Velo TV",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(if (compact) 30.dp else 38.dp)
                .clip(RoundedCornerShape(9.dp))
        )
        Column {
            Text(
                text = "VELO",
                color = VisionColors.TextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = if (compact) 15.sp else 18.sp,
                letterSpacing = 2.4.sp,
                lineHeight = if (compact) 16.sp else 19.sp
            )
            Text(
                text = "CINE & TV",
                color = VisionColors.Gold,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 8.sp else 9.sp,
                letterSpacing = 2.sp,
                lineHeight = if (compact) 9.sp else 10.sp
            )
        }
    }
}

@Composable
private fun VeloSidebar(
    activeSection: MagisSection,
    totalCount: Int,
    isPreloading: Boolean,
    onSelectSection: (MagisSection) -> Unit,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(226.dp)
            .fillMaxHeight()
            .background(VisionColors.Sidebar)
            .padding(horizontal = 14.dp, vertical = 20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(modifier = Modifier.padding(start = 6.dp, bottom = 14.dp)) {
            VeloBrandMark(compact = false)
        }

        MagisSection.entries.forEach { section ->
            val selected = section == activeSection
            val interactionSource = remember { MutableInteractionSource() }
            val focused by interactionSource.collectIsFocusedAsState()

            Surface(
                onClick = { onSelectSection(section) },
                interactionSource = interactionSource,
                shape = RoundedCornerShape(12.dp),
                color = when {
                    selected -> VisionColors.Primary.copy(alpha = 0.22f)
                    focused -> VisionColors.SurfaceCardFocused
                    else -> Color.Transparent
                },
                border = when {
                    focused -> BorderStroke(1.5.dp, VisionColors.Gold)
                    selected -> BorderStroke(1.dp, VisionColors.Primary.copy(alpha = 0.55f))
                    else -> null
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = section.icon,
                        contentDescription = null,
                        tint = when {
                            selected -> VisionColors.Gold
                            focused -> Color.White
                            else -> VisionColors.TextSecondary
                        },
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = section.label,
                        color = if (selected || focused) VisionColors.TextPrimary else VisionColors.TextSecondary,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f, fill = true))
        Spacer(modifier = Modifier.height(14.dp))

        if (totalCount > 0) {
            Text(
                text = "$totalCount títulos y canales",
                color = VisionColors.TextTertiary,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Surface(
            onClick = { if (!isPreloading) onRefresh() },
            shape = RoundedCornerShape(11.dp),
            color = VisionColors.SurfaceCard,
            border = BorderStroke(1.dp, VisionColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isPreloading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = VisionColors.Gold,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = VisionColors.Gold,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Text(
                    text = if (isPreloading) "Actualizando..." else "Actualizar listas",
                    color = VisionColors.TextPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Surface(
            onClick = onOpenSettings,
            shape = RoundedCornerShape(11.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, VisionColors.BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = null,
                    tint = VisionColors.TextSecondary,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "Ajustes y fuentes",
                    color = VisionColors.TextSecondary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun VeloTopBar(
    section: MagisSection,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    isCompact: Boolean,
    isPreloading: Boolean,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit
) {
    if (isCompact) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VisionColors.Background)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VeloBrandMark(compact = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = { if (!isPreloading) onRefresh() },
                        shape = RoundedCornerShape(10.dp),
                        color = VisionColors.SurfaceCard,
                        border = BorderStroke(1.dp, VisionColors.Border)
                    ) {
                        Box(modifier = Modifier.padding(8.dp)) {
                            if (isPreloading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(17.dp),
                                    color = VisionColors.Gold,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Actualizar",
                                    tint = VisionColors.Gold,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(10.dp),
                        color = VisionColors.SurfaceCard,
                        border = BorderStroke(1.dp, VisionColors.Border)
                    ) {
                        Box(modifier = Modifier.padding(8.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Ajustes",
                                tint = VisionColors.TextPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Buscar canal, película o serie...", fontSize = 13.sp, color = VisionColors.TextTertiary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VisionColors.TextSecondary, modifier = Modifier.size(18.dp)) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { onSearchChange("") }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Limpiar", tint = VisionColors.TextSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VisionColors.Gold,
                    unfocusedBorderColor = VisionColors.Border,
                    focusedContainerColor = VisionColors.SurfaceCard,
                    unfocusedContainerColor = VisionColors.SurfaceElevated,
                    focusedTextColor = VisionColors.TextPrimary,
                    unfocusedTextColor = VisionColors.TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = section.icon,
                    contentDescription = null,
                    tint = VisionColors.Gold,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = section.label,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = VisionColors.TextPrimary,
                    letterSpacing = 0.4.sp
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Buscar canales, cine, series...", fontSize = 13.sp, color = VisionColors.TextTertiary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VisionColors.TextSecondary, modifier = Modifier.size(18.dp)) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { onSearchChange("") }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Limpiar", tint = VisionColors.TextSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VisionColors.Gold,
                    unfocusedBorderColor = VisionColors.Border,
                    focusedContainerColor = VisionColors.SurfaceCard,
                    unfocusedContainerColor = VisionColors.SurfaceElevated,
                    focusedTextColor = VisionColors.TextPrimary,
                    unfocusedTextColor = VisionColors.TextPrimary
                ),
                modifier = Modifier.widthIn(min = 240.dp, max = 380.dp)
            )
        }
    }
}

@Composable
private fun VeloBottomNavBar(
    activeSection: MagisSection,
    onSelectSection: (MagisSection) -> Unit
) {
    Surface(
        color = VisionColors.Sidebar,
        border = BorderStroke(0.5.dp, VisionColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MOBILE_BOTTOM_SECTIONS.forEach { section ->
                val selected = section == activeSection
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectSection(section) }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = section.icon,
                        contentDescription = section.label,
                        tint = if (selected) VisionColors.Gold else VisionColors.TextTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = section.label,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) VisionColors.TextPrimary else VisionColors.TextTertiary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeContentBody(
    isCompact: Boolean,
    activeSection: MagisSection,
    searchQuery: String,
    isLoading: Boolean,
    isPreloading: Boolean,
    totalChannels: Int,
    argentinaMain: List<Channel>,
    sportsChannels: List<Channel>,
    newsChannels: List<Channel>,
    movieChannels: List<Channel>,
    seriesChannels: List<Channel>,
    docsChannels: List<Channel>,
    kidsChannels: List<Channel>,
    animeChannels: List<Channel>,
    displayedList: List<Channel>,
    favoriteIds: Set<String>,
    movieFilter: String,
    seriesFilter: String,
    docsFilter: String,
    kidsFilter: String,
    animeFilter: String,
    onSelectMovieFilter: (String) -> Unit,
    onSelectSeriesFilter: (String) -> Unit,
    onSelectDocsFilter: (String) -> Unit,
    onSelectKidsFilter: (String) -> Unit,
    onSelectAnimeFilter: (String) -> Unit,
    onSelectSection: (MagisSection) -> Unit,
    onChannelClick: (List<Channel>, Int) -> Unit,
    onShowDetails: (List<Channel>, Int) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRefresh: () -> Unit
) {
    val hPad = if (isCompact) 14.dp else 24.dp

    if (isLoading && totalChannels == 0) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = VisionColors.Gold, strokeWidth = 3.dp)
                Text("Preparando catálogo Velo TV...", color = VisionColors.TextSecondary, fontSize = 14.sp)
            }
        }
        return
    }

    if (activeSection == MagisSection.HOME && searchQuery.isBlank()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                HollywoodHeroCarousel(
                    isCompact = isCompact,
                    onPlayTarget = { section ->
                        val target = when (section) {
                            MagisSection.MOVIES -> movieChannels
                            MagisSection.SPORTS -> sportsChannels
                            MagisSection.SERIES -> seriesChannels
                            MagisSection.DOCS -> docsChannels
                            MagisSection.ANIME -> animeChannels
                            else -> argentinaMain
                        }
                        if (target.isNotEmpty()) onChannelClick(target, 0) else onSelectSection(section)
                    },
                    onExploreSection = onSelectSection
                )
            }

            if (argentinaMain.isNotEmpty()) {
                item {
                    CategoryRowSection(
                        title = "TV Argentina en Vivo",
                        accentColor = VisionColors.LiveRed,
                        channels = argentinaMain.take(20),
                        isVodStyle = false,
                        isCompact = isCompact,
                        horizontalPad = hPad,
                        favoriteIds = favoriteIds,
                        onSeeAll = { onSelectSection(MagisSection.ARGENTINA) },
                        onChannelClick = { idx -> onChannelClick(argentinaMain, idx) },
                        onInfoClick = { idx -> onShowDetails(argentinaMain, idx) },
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }

            if (sportsChannels.isNotEmpty()) {
                item {
                    CategoryRowSection(
                        title = "Deportes Premium",
                        accentColor = VisionColors.Accent,
                        channels = sportsChannels.take(20),
                        isVodStyle = false,
                        isCompact = isCompact,
                        horizontalPad = hPad,
                        favoriteIds = favoriteIds,
                        onSeeAll = { onSelectSection(MagisSection.SPORTS) },
                        onChannelClick = { idx -> onChannelClick(sportsChannels, idx) },
                        onInfoClick = { idx -> onShowDetails(sportsChannels, idx) },
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }

            if (movieChannels.isNotEmpty()) {
                item {
                    CategoryRowSection(
                        title = "Películas en Español & Cine",
                        accentColor = VisionColors.Gold,
                        channels = movieChannels.take(24),
                        isVodStyle = true,
                        isCompact = isCompact,
                        horizontalPad = hPad,
                        favoriteIds = favoriteIds,
                        onSeeAll = { onSelectSection(MagisSection.MOVIES) },
                        onChannelClick = { idx -> onChannelClick(movieChannels, idx) },
                        onInfoClick = { idx -> onShowDetails(movieChannels, idx) },
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }

            if (seriesChannels.isNotEmpty()) {
                item {
                    CategoryRowSection(
                        title = "Series & Maratones",
                        accentColor = VisionColors.Gold,
                        channels = seriesChannels.take(24),
                        isVodStyle = true,
                        isCompact = isCompact,
                        horizontalPad = hPad,
                        favoriteIds = favoriteIds,
                        onSeeAll = { onSelectSection(MagisSection.SERIES) },
                        onChannelClick = { idx -> onChannelClick(seriesChannels, idx) },
                        onInfoClick = { idx -> onShowDetails(seriesChannels, idx) },
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }

            if (docsChannels.isNotEmpty()) {
                item {
                    CategoryRowSection(
                        title = "Documentales & Ciencia",
                        accentColor = Color(0xFF38BDF8),
                        channels = docsChannels.take(20),
                        isVodStyle = true,
                        isCompact = isCompact,
                        horizontalPad = hPad,
                        favoriteIds = favoriteIds,
                        onSeeAll = { onSelectSection(MagisSection.DOCS) },
                        onChannelClick = { idx -> onChannelClick(docsChannels, idx) },
                        onInfoClick = { idx -> onShowDetails(docsChannels, idx) },
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }

            if (newsChannels.isNotEmpty()) {
                item {
                    CategoryRowSection(
                        title = "Noticias 24 Horas",
                        accentColor = VisionColors.LiveRed,
                        channels = newsChannels.take(18),
                        isVodStyle = false,
                        isCompact = isCompact,
                        horizontalPad = hPad,
                        favoriteIds = favoriteIds,
                        onSeeAll = { onSelectSection(MagisSection.NEWS) },
                        onChannelClick = { idx -> onChannelClick(newsChannels, idx) },
                        onInfoClick = { idx -> onShowDetails(newsChannels, idx) },
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }

            if (kidsChannels.isNotEmpty()) {
                item {
                    CategoryRowSection(
                        title = "Dibujos Animados & Familia",
                        accentColor = Color(0xFFF97316),
                        channels = kidsChannels.take(20),
                        isVodStyle = true,
                        isCompact = isCompact,
                        horizontalPad = hPad,
                        favoriteIds = favoriteIds,
                        onSeeAll = { onSelectSection(MagisSection.KIDS) },
                        onChannelClick = { idx -> onChannelClick(kidsChannels, idx) },
                        onInfoClick = { idx -> onShowDetails(kidsChannels, idx) },
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }

            if (animeChannels.isNotEmpty()) {
                item {
                    CategoryRowSection(
                        title = "Animé & Clásicos",
                        accentColor = Color(0xFFA855F7),
                        channels = animeChannels.take(20),
                        isVodStyle = true,
                        isCompact = isCompact,
                        horizontalPad = hPad,
                        favoriteIds = favoriteIds,
                        onSeeAll = { onSelectSection(MagisSection.ANIME) },
                        onChannelClick = { idx -> onChannelClick(animeChannels, idx) },
                        onInfoClick = { idx -> onShowDetails(animeChannels, idx) },
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }

            if (isPreloading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = hPad),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = VisionColors.Gold, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Actualizando catálogos en paralelo...", color = VisionColors.TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        }
        return
    }

    // Vista de categoría separada o búsqueda
    Column(modifier = Modifier.fillMaxSize()) {
        val filterOptions: Pair<List<String>, Pair<String, (String) -> Unit>>? = if (searchQuery.isBlank()) {
            when (activeSection) {
                MagisSection.MOVIES -> listOf("Todas", "A la carta", "Canales 24hs") to (movieFilter to onSelectMovieFilter)
                MagisSection.SERIES -> listOf("Todas", "A la carta", "Canales 24hs") to (seriesFilter to onSelectSeriesFilter)
                MagisSection.DOCS -> listOf("Todos", "Documentales VOD", "Canales 24hs") to (docsFilter to onSelectDocsFilter)
                MagisSection.KIDS -> listOf("Todos", "Episodios VOD", "Canales 24hs") to (kidsFilter to onSelectKidsFilter)
                MagisSection.ANIME -> listOf("Todos", "Episodios VOD", "Canales 24hs") to (animeFilter to onSelectAnimeFilter)
                else -> null
            }
        } else null

        if (filterOptions != null) {
            val (labels, statePair) = filterOptions
            val (selectedLabel, onPick) = statePair
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = hPad, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(labels) { label ->
                    val selected = label == selectedLabel
                    Surface(
                        onClick = { onPick(label) },
                        shape = RoundedCornerShape(9.dp),
                        color = if (selected) VisionColors.Gold else VisionColors.SurfaceCard,
                        border = BorderStroke(1.dp, if (selected) VisionColors.Gold else VisionColors.Border)
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.Black else VisionColors.TextSecondary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        if (displayedList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(32.dp)
                ) {
                    Text(
                        text = if (activeSection == MagisSection.FAVORITES) {
                            "Todavía no agregaste favoritos"
                        } else {
                            "No se encontraron resultados en esta sección"
                        },
                        color = VisionColors.TextPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onRefresh,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VisionColors.Gold, contentColor = Color.Black)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Actualizar catálogo", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            val isVodGrid = activeSection in setOf(
                MagisSection.MOVIES,
                MagisSection.SERIES,
                MagisSection.DOCS,
                MagisSection.KIDS,
                MagisSection.ANIME
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (isCompact) 156.dp else if (isVodGrid) 215.dp else 178.dp),
                contentPadding = PaddingValues(horizontal = hPad, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(displayedList, key = { _, ch -> ch.id }) { idx, channel ->
                    val cardIsVod = channel.group.orEmpty().contains("VOD", ignoreCase = true)
                    if (cardIsVod) {
                        VeloVodCard(
                            channel = channel,
                            isFavorite = favoriteIds.contains(channel.id),
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onChannelClick(displayedList, idx) },
                            onInfoClick = { onShowDetails(displayedList, idx) },
                            onToggleFavorite = { onToggleFavorite(channel.id) }
                        )
                    } else {
                        VeloLiveCard(
                            channel = channel,
                            isFavorite = favoriteIds.contains(channel.id),
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onChannelClick(displayedList, idx) },
                            onInfoClick = { onShowDetails(displayedList, idx) },
                            onToggleFavorite = { onToggleFavorite(channel.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HollywoodHeroCarousel(
    isCompact: Boolean,
    onPlayTarget: (MagisSection) -> Unit,
    onExploreSection: (MagisSection) -> Unit
) {
    var activeIdx by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(7500)
            activeIdx = (activeIdx + 1) % HERO_SLIDES.size
        }
    }

    val slide = HERO_SLIDES[activeIdx]
    val bannerHeight = if (isCompact) 250.dp else 310.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (isCompact) 14.dp else 24.dp, vertical = 4.dp)
            .height(bannerHeight)
            .clip(RoundedCornerShape(18.dp))
            .background(VisionColors.SurfaceElevated)
    ) {
        Crossfade(targetState = slide, animationSpec = tween(700), label = "hero_bg") { current ->
            Image(
                painter = painterResource(id = current.imageRes),
                contentDescription = current.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Gradiente cinematográfico izquierda->derecha + abajo->arriba
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to VisionColors.Background.copy(alpha = 0.96f),
                            0.46f to VisionColors.Background.copy(alpha = 0.78f),
                            0.78f to VisionColors.Background.copy(alpha = 0.25f),
                            1.0f to Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.65f to VisionColors.Background.copy(alpha = 0.35f),
                            1.0f to VisionColors.Background.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(if (isCompact) 0.94f else 0.62f)
                .padding(horizontal = if (isCompact) 18.dp else 30.dp, vertical = if (isCompact) 18.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompact) 7.dp else 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(if (slide.isLive) VisionColors.LiveRed else VisionColors.Gold, CircleShape)
                )
                Text(
                    text = slide.eyebrow,
                    color = if (slide.isLive) Color(0xFFFF8A8E) else VisionColors.Gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompact) 10.sp else 11.sp,
                    letterSpacing = 1.6.sp
                )
            }

            Text(
                text = slide.title,
                color = VisionColors.TextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = if (isCompact) 21.sp else 30.sp,
                lineHeight = if (isCompact) 24.sp else 34.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (!isCompact) {
                Text(
                    text = slide.subtitle,
                    color = VisionColors.TextSecondary,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                slide.tags.forEach { tag ->
                    Surface(
                        color = Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(5.dp),
                        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = tag,
                            color = VisionColors.TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onPlayTarget(slide.targetSection) },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VisionColors.Primary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ver ahora", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                OutlinedButton(
                    onClick = { onExploreSection(slide.targetSection) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, VisionColors.Gold.copy(alpha = 0.55f)),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Black.copy(alpha = 0.45f),
                        contentColor = VisionColors.Gold
                    )
                ) {
                    Text("Explorar", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }

        // Indicadores de diapositiva
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HERO_SLIDES.forEachIndexed { i, _ ->
                val selected = i == activeIdx
                Box(
                    modifier = Modifier
                        .height(5.dp)
                        .width(if (selected) 22.dp else 7.dp)
                        .clip(CircleShape)
                        .background(if (selected) VisionColors.Gold else Color.White.copy(alpha = 0.35f))
                        .clickable { activeIdx = i }
                )
            }
        }
    }
}

@Composable
private fun CategoryRowSection(
    title: String,
    accentColor: Color,
    channels: List<Channel>,
    isVodStyle: Boolean,
    isCompact: Boolean,
    horizontalPad: androidx.compose.ui.unit.Dp,
    favoriteIds: Set<String>,
    onSeeAll: () -> Unit,
    onChannelClick: (Int) -> Unit,
    onInfoClick: (Int) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPad),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(accentColor)
                )
                Text(
                    text = title,
                    color = VisionColors.TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (isCompact) 16.sp else 19.sp
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onSeeAll)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ver todo",
                    color = VisionColors.Gold,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = VisionColors.Gold,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPad),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(channels, key = { _, ch -> ch.id }) { idx, channel ->
                if (isVodStyle && channel.group.orEmpty().contains("VOD", ignoreCase = true)) {
                    VeloVodCard(
                        channel = channel,
                        isFavorite = favoriteIds.contains(channel.id),
                        modifier = Modifier.width(if (isCompact) 200.dp else 240.dp),
                        onClick = { onChannelClick(idx) },
                        onInfoClick = { onInfoClick(idx) },
                        onToggleFavorite = { onToggleFavorite(channel.id) }
                    )
                } else {
                    VeloLiveCard(
                        channel = channel,
                        isFavorite = favoriteIds.contains(channel.id),
                        modifier = Modifier.width(if (isCompact) 150.dp else 178.dp),
                        onClick = { onChannelClick(idx) },
                        onInfoClick = { onInfoClick(idx) },
                        onToggleFavorite = { onToggleFavorite(channel.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun VeloVodCard(
    channel: Channel,
    isFavorite: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onInfoClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.04f else 1f,
        animationSpec = tween(160),
        label = "vod_scale"
    )

    // Fallback inteligente maxresdefault -> mqdefault -> hqdefault -> monograma
    var fallbackStage by remember(channel.logoUrl) { mutableIntStateOf(0) }
    val activeImageUrl = remember(channel.logoUrl, fallbackStage) {
        val raw = channel.logoUrl.orEmpty()
        when {
            raw.isBlank() -> null
            raw.contains("ytimg.com/vi/") -> when (fallbackStage) {
                0 -> raw.replace("hqdefault.jpg", "maxresdefault.jpg")
                1 -> raw.replace("maxresdefault.jpg", "mqdefault.jpg")
                2 -> raw.replace("maxresdefault.jpg", "hqdefault.jpg")
                else -> null
            }
            fallbackStage == 0 -> raw
            else -> null
        }
    }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        color = VisionColors.SurfaceCard,
        border = BorderStroke(
            width = if (focused) 2.dp else 1.dp,
            color = if (focused) VisionColors.Gold else VisionColors.Border
        ),
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9.5f)
                    .background(VisionColors.SurfaceElevated)
            ) {
                if (activeImageUrl != null) {
                    AsyncImage(
                        model = activeImageUrl,
                        contentDescription = channel.name,
                        contentScale = ContentScale.Crop,
                        onError = { if (fallbackStage < 3) fallbackStage++ },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = channel.name.take(2).uppercase(),
                            color = VisionColors.Gold,
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Transparent,
                                    0.55f to Color.Transparent,
                                    1.0f to Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )

                Surface(
                    color = Color.Black.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(5.dp),
                    border = BorderStroke(0.5.dp, VisionColors.Gold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "HD",
                        color = VisionColors.Gold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(onClick = onInfoClick, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Detalles",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "Favorito",
                            tint = if (isFavorite) VisionColors.Gold else Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = channel.name,
                    color = VisionColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
                Text(
                    text = channel.group?.replace(" VOD", "").orEmpty().ifBlank { "Estreno" },
                    color = VisionColors.TextTertiary,
                    fontSize = 10.5.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun VeloLiveCard(
    channel: Channel,
    isFavorite: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onInfoClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.045f else 1f,
        animationSpec = tween(160),
        label = "live_scale"
    )
    var logoFailed by remember(channel.logoUrl) { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        color = if (focused) VisionColors.SurfaceCardFocused else VisionColors.SurfaceCard,
        border = BorderStroke(
            width = if (focused) 2.dp else 1.dp,
            color = if (focused) VisionColors.Gold else VisionColors.Border
        ),
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF10131C)),
                contentAlignment = Alignment.Center
            ) {
                if (!channel.logoUrl.isNullOrBlank() && !logoFailed) {
                    AsyncImage(
                        model = channel.logoUrl,
                        contentDescription = channel.name,
                        contentScale = ContentScale.Fit,
                        onError = { logoFailed = true },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp)
                    )
                } else {
                    Text(
                        text = channel.name.take(3).uppercase(),
                        color = VisionColors.Gold,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .size(7.dp)
                        .background(VisionColors.LiveRed, CircleShape)
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                ) {
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.size(26.dp)) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "Favorito",
                            tint = if (isFavorite) VisionColors.Gold else VisionColors.TextTertiary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = channel.name,
                        color = VisionColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = channel.group.orEmpty().ifBlank { "En vivo" },
                        color = VisionColors.TextTertiary,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
                IconButton(onClick = onInfoClick, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Detalles",
                        tint = VisionColors.TextTertiary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ContentDetailsDialog(
    channel: Channel,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDismiss: () -> Unit
) {
    val isVod = channel.group.orEmpty().contains("VOD", ignoreCase = true)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = VisionColors.SurfaceElevated,
            border = BorderStroke(1.dp, VisionColors.Border),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 560.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .background(Color(0xFF0A0C12)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!channel.logoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = channel.logoUrl,
                            contentDescription = channel.name,
                            contentScale = if (isVod) ContentScale.Crop else ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (isVod) 0.dp else 28.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, VisionColors.SurfaceElevated)
                                )
                            )
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = if (isVod) VisionColors.Gold.copy(alpha = 0.16f) else VisionColors.LiveRed.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isVod) "ON DEMAND · HD" else "EN VIVO",
                                color = if (isVod) VisionColors.Gold else Color(0xFFFF8A8E),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (!channel.group.isNullOrBlank()) {
                            Surface(
                                color = VisionColors.SurfaceCard,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(0.5.dp, VisionColors.Border)
                            ) {
                                Text(
                                    text = channel.group.replace(" VOD", ""),
                                    color = VisionColors.TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = channel.name,
                        color = VisionColors.TextPrimary,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        text = if (isVod) {
                            "Reproducción directa con bloqueo automático de alta definición y controles auto-ocultables."
                        } else {
                            "Señal optimizada con conexión persistente y cambio rápido mediante flechas o control remoto."
                        },
                        color = VisionColors.TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onPlay,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VisionColors.Primary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Reproducir ahora", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onToggleFavorite,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (isFavorite) VisionColors.Gold else VisionColors.Border)
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "Favorito",
                                tint = if (isFavorite) VisionColors.Gold else VisionColors.TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (isFavorite) "Guardado" else "Favorito", color = VisionColors.TextPrimary)
                        }
                    }
                }
            }
        }
    }
}

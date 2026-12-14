package com.yomu.xvideos.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.yomu.xvideos.data.Network
import com.yomu.xvideos.data.StreamOption
import com.yomu.xvideos.ui.XvideosViewModel
import com.yomu.xvideos.ui.components.glass
import com.yomu.xvideos.ui.theme.Accent
import com.yomu.xvideos.ui.theme.BackgroundBottom
import com.yomu.xvideos.ui.theme.TextMuted
import com.yomu.xvideos.ui.theme.TextPrimary
import com.yomu.xvideos.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun PlayerScreen(
    viewModel: XvideosViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val exoPlayer = remember { ExoPlayer.Builder(context).build() }
    var selectedUrl by remember { mutableStateOf<String?>(null) }
    var muted by remember { mutableStateOf(false) }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    DisposableEffect(Unit) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    LaunchedEffect(muted) {
        exoPlayer.volume = if (muted) 0f else 1f
    }

    LaunchedEffect(viewModel.streams) {
        val list = viewModel.streams
        if (list.isNotEmpty() && list.none { it.url == selectedUrl }) {
            selectedUrl = preferredStreamUrl(list, Network.isWifi(context))
        }
    }

    LaunchedEffect(selectedUrl, viewModel.streams) {
        val option = viewModel.streams.firstOrNull { it.url == selectedUrl }
            ?: return@LaunchedEffect
        val item = MediaItem.Builder()
            .setUri(option.url)
            .setMimeType(option.mimeType)
            .build()
        exoPlayer.setMediaItem(item)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    val isLandscape =
        LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val onToggleMute: () -> Unit = { muted = !muted }
    val onRotate: () -> Unit = {
        activity?.requestedOrientation = if (isLandscape) {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
    }

    val title = viewModel.videoDetails?.title?.takeIf { it.isNotBlank() }
        ?: viewModel.playing?.title.orEmpty().ifBlank { "Video" }
    val performers = viewModel.videoDetails?.performers.orEmpty()
    val tags = viewModel.videoDetails?.tags.orEmpty()
    val playing = viewModel.playing
    val isFavorite = playing?.let { viewModel.isFavorite(it.url) } ?: false
    val onToggleFavorite: () -> Unit = { playing?.let { viewModel.toggleFavorite(it) } }

    if (isLandscape) {
        LandscapePlayer(
            exoPlayer = exoPlayer,
            muted = muted,
            onToggleMute = onToggleMute,
            onRotate = onRotate,
            onBack = onBack,
            loading = viewModel.playerLoading,
            error = viewModel.playerError,
        )
    } else {
        PortraitPlayer(
            exoPlayer = exoPlayer,
            title = title,
            performers = performers,
            tags = tags,
            streams = viewModel.streams,
            selectedUrl = selectedUrl,
            onSelectStream = { selectedUrl = it },
            isFavorite = isFavorite,
            onToggleFavorite = onToggleFavorite,
            muted = muted,
            onToggleMute = onToggleMute,
            onRotate = onRotate,
            onBack = onBack,
            loading = viewModel.playerLoading,
            error = viewModel.playerError,
        )
    }
}

@Composable
private fun PortraitPlayer(
    exoPlayer: ExoPlayer,
    title: String,
    performers: List<String>,
    tags: List<String>,
    streams: List<StreamOption>,
    selectedUrl: String?,
    onSelectStream: (String) -> Unit,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    muted: Boolean,
    onToggleMute: () -> Unit,
    onRotate: () -> Unit,
    onBack: () -> Unit,
    loading: Boolean,
    error: String?,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBottom),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Atrás",
                    tint = TextPrimary,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onToggleMute) {
                Icon(
                    imageVector = if (muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                    contentDescription = if (muted) "Activar sonido" else "Silenciar",
                    tint = TextPrimary,
                )
            }
            IconButton(onClick = onRotate) {
                Icon(
                    imageVector = Icons.Filled.ScreenRotation,
                    contentDescription = "Rotar",
                    tint = TextPrimary,
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (isFavorite) "Quitar de favoritos" else "Añadir a favoritos",
                    tint = if (isFavorite) Accent else TextSecondary,
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black),
        ) {
            VideoSurface(exoPlayer, Modifier.fillMaxSize())
            PlayerOverlays(loading = loading, error = error)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            FavoritePill(isFavorite = isFavorite, onClick = onToggleFavorite)

            if (performers.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                SectionTitle("Protagonistas")
                PerformersRow(performers = performers)
            }

            if (tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                SectionTitle("Etiquetas")
                TagsRow(tags = tags)
            }

            if (streams.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                SectionTitle("Calidad")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    streams.forEach { option ->
                        StreamChip(
                            label = option.label,
                            selected = option.url == selectedUrl,
                            onClick = { onSelectStream(option.url) },
                        )
                    }
                }
            }

            if (!loading && error == null && performers.isEmpty() && tags.isEmpty() && streams.isEmpty()) {
                Text(
                    text = "No se pudieron cargar los datos del video.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun LandscapePlayer(
    exoPlayer: ExoPlayer,
    muted: Boolean,
    onToggleMute: () -> Unit,
    onRotate: () -> Unit,
    onBack: () -> Unit,
    loading: Boolean,
    error: String?,
) {
    var controlsVisible by remember { mutableStateOf(true) }

    LaunchedEffect(controlsVisible) {
        if (controlsVisible) {
            delay(4000)
            controlsVisible = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        VideoSurface(
            exoPlayer = exoPlayer,
            modifier = Modifier.fillMaxSize(),
            onControllerVisibilityChanged = { controlsVisible = it },
        )

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .glass(RoundedCornerShape(24.dp), topAlpha = 0.20f, bottomAlpha = 0.10f, elevation = 8)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Atrás",
                        tint = Color.White,
                    )
                }
                IconButton(onClick = onToggleMute) {
                    Icon(
                        imageVector = if (muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                        contentDescription = if (muted) "Activar sonido" else "Silenciar",
                        tint = Color.White,
                    )
                }
                IconButton(onClick = onRotate) {
                    Icon(
                        imageVector = Icons.Filled.ScreenRotation,
                        contentDescription = "Rotar",
                        tint = Color.White,
                    )
                }
            }
        }

        PlayerOverlays(loading = loading, error = error)
    }
}

@Composable
private fun VideoSurface(
    exoPlayer: ExoPlayer,
    modifier: Modifier = Modifier,
    onControllerVisibilityChanged: (Boolean) -> Unit = {},
) {
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = true
                setBackgroundColor(android.graphics.Color.BLACK)
                setControllerVisibilityListener(
                    PlayerView.ControllerVisibilityListener { visibility ->
                        onControllerVisibilityChanged(visibility == android.view.View.VISIBLE)
                    }
                )
            }
        },
        modifier = modifier,
        onRelease = { view -> view.player = null },
    )
}

@Composable
private fun BoxScope.PlayerOverlays(loading: Boolean, error: String?) {
    if (loading) {
        CircularProgressIndicator(
            color = Accent,
            modifier = Modifier.align(Alignment.Center),
        )
    }
    error?.let { message ->
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp)
                .glass(RoundedCornerShape(24.dp), topAlpha = 0.16f, bottomAlpha = 0.06f)
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = message, color = Color.White)
            Text(
                text = "Comprueba tu conexión e inténtalo de nuevo.",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = TextSecondary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 10.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PerformersRow(performers: List<String>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        performers.forEach { name ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Accent.copy(alpha = 0.16f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = name,
                    color = Accent,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagsRow(tags: List<String>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tags.forEach { tag ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = tag,
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun FavoritePill(isFavorite: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(
                if (isFavorite) Accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.08f)
            )
            .border(
                width = 1.dp,
                color = if (isFavorite) Accent.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.18f),
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = null,
            tint = if (isFavorite) Accent else TextSecondary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (isFavorite) "En favoritos" else "Añadir a favoritos",
            color = if (isFavorite) Accent else TextPrimary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun StreamChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .then(
                if (selected) {
                    Modifier.background(Accent)
                } else {
                    Modifier.background(Color.White.copy(alpha = 0.14f))
                }
            )
            .then(
                if (selected) Modifier else Modifier.border(1.dp, Color.White.copy(alpha = 0.18f), shape)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            color = if (selected) BackgroundBottom else Color.White,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}

/** En datos móviles prioriza la calidad más ligera disponible. */
private fun preferredStreamUrl(streams: List<StreamOption>, onWifi: Boolean): String {
    if (onWifi) return streams.first().url
    val low = streams.firstOrNull { it.label.startsWith("Baja", ignoreCase = true) }
        ?: streams.mapNotNull { stream -> labelHeight(stream.label)?.let { it to stream } }
            .minByOrNull { it.first }?.second
        ?: streams.firstOrNull { it.label.startsWith("Alta") && it.label != "Alta" }
        ?: streams.firstOrNull { it.mimeType.contains("mpegURL", ignoreCase = true) }
        ?: streams.lastOrNull()
    return low?.url ?: streams.first().url
}

private fun labelHeight(label: String): Int? =
    Regex("""(\d{3,4})\s*p""", RegexOption.IGNORE_CASE)
        .find(label)
        ?.groupValues
        ?.get(1)
        ?.toIntOrNull()

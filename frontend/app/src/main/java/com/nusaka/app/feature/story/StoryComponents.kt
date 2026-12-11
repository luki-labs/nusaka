package com.nusaka.app.feature.story

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.nusaka.app.core.ui.common.*
import com.nusaka.app.core.ui.theme.NusakaColors as C
import com.nusaka.app.core.ui.theme.NusakaDimens as D
import com.nusaka.app.core.ui.theme.NusakaType as T

internal fun formatBytes(bytes: Long): String = when {
    bytes >= 1_000_000 -> "%.1f MB".format(bytes / 1_000_000f).replace('.', ',')
    bytes >= 1_000 -> "${bytes / 1_000} KB"
    else -> "$bytes B"
}

@Composable
internal fun StoryCover(
    modifier: Modifier = Modifier,
    garuSize: Dp = 120.dp,
    warm: Boolean = false,
    animated: Boolean = true,
    imageUrl: String? = null,
) {
    var failed by remember(imageUrl) { mutableStateOf(false) }
    if (!imageUrl.isNullOrBlank() && !failed) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(imageUrl).crossfade(true).build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            onError = { failed = true },
            modifier = modifier.clip(RoundedCornerShape(D.RadiusLg)),
        )
        return
    }
    Box(
        modifier.clip(RoundedCornerShape(D.RadiusLg)).background(if (warm) C.Secondary else C.Primary),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier
            .align(Alignment.TopEnd)
            .offset(x = 36.dp, y = (-28).dp)
            .size(150.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.22f)))
        Box(Modifier
            .align(Alignment.BottomStart)
            .offset(x = (-30).dp, y = 34.dp)
            .size(110.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.28f)))
        if (animated) GaruReading(Modifier.size(garuSize), tapToHop = false)
        else NIcon(NusakaIcons.Story, size = garuSize / 3)
    }
}

@Composable
internal fun StoryCard(
    title: String,
    coverImageUrl: String?,
    coverBg: Color,
    coverInk: Color,
    meta: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    contentDescription: String? = null,
    unlocked: Boolean = true,
    progressPage: Int? = null,
    pageCount: Int = 0,
    completed: Boolean = false,
    topTrailing: (@Composable () -> Unit)? = null,
    bottomTrailing: (@Composable () -> Unit)? = null,
) {
    NusakaCard(
        modifier = modifier
            .fillMaxWidth()
            .then(if (contentDescription != null) Modifier.semantics(mergeDescendants = true) { this.contentDescription = contentDescription } else Modifier),
        onClick = onClick,
    ) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(D.CardPaddingCompact)) {
            BookCover(title, coverImageUrl, coverBg, coverInk, unlocked)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f).fillMaxHeight().heightIn(min = 112.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            title,
                            style = T.H4,
                            color = C.TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        description?.takeIf { it.isNotBlank() }?.let {
                            Spacer(Modifier.height(4.dp))
                            Text(it, style = T.Label, color = C.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    topTrailing?.invoke()
                }
                if (progressPage != null && pageCount > 0) {
                    Spacer(Modifier.height(8.dp))
                    val page = progressPage.coerceIn(1, pageCount)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        NusakaProgressBar(
                            page / pageCount.toFloat(),
                            Modifier.weight(1f),
                            height = 10.dp,
                            track = C.Border,
                            fill = if (completed) C.SuccessStrong else C.Primary,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("$page/$pageCount", style = T.CaptionBold, color = C.TextSecondary)
                    }
                }
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        meta,
                        style = T.CaptionBold,
                        color = C.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    bottomTrailing?.invoke()
                }
            }
        }
    }
}

@Composable
private fun BookCover(title: String, coverImageUrl: String?, coverBg: Color, coverInk: Color, unlocked: Boolean) {
    var failed by remember(coverImageUrl) { mutableStateOf(false) }
    val showImage = !coverImageUrl.isNullOrBlank() && !failed
    Box(Modifier.width(84.dp).fillMaxHeight().heightIn(min = 112.dp).clip(RoundedCornerShape(D.RadiusSm)).background(if (showImage) C.Subtle else coverBg)) {
        if (showImage) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(coverImageUrl).crossfade(true).build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = if (unlocked) null
                    else ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }),
                onError = { failed = true },
                modifier = Modifier.matchParentSize().alpha(if (unlocked) 1f else 0.7f),
            )
        } else {
            Text(
                title.trim().take(1).uppercase(), color = coverInk,
                style = T.H2.copy(fontSize = 44.sp, lineHeight = 48.sp),
                modifier = Modifier.align(Alignment.Center),
            )
        }
        if (!unlocked) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(6.dp).size(26.dp).clip(CircleShape).background(C.Surface),
                contentAlignment = Alignment.Center,
            ) {
                NIcon(NusakaIcons.Locked, size = 20.dp, tint = C.TextSecondary)
            }
        }
    }
}

@Composable
internal fun NoConnectionState(downloads: Int, onRetry: () -> Unit, onOpenDownloads: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(D.ScreenMargin),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GaruReading(Modifier.size(D.HeroMascot))
        Spacer(Modifier.height(D.ControlGap))
        Text("Yah, koneksi terputus", style = T.H2, textAlign = TextAlign.Center, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(8.dp))
        Text(
            if (downloads > 0) "Garu tidak bisa mengambil cerita baru. Cerita yang sudah diunduh tetap bisa dibaca."
            else "Garu tidak bisa mengambil cerita baru. Cek internetmu lalu coba lagi.",
            style = T.Body, color = C.TextSecondary, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(D.SectionGap))
        NusakaButton("Coba lagi", onClick = onRetry)
        if (downloads > 0) {
            Spacer(Modifier.height(12.dp))
            NusakaButton("Lihat Unduhan ($downloads)", onClick = onOpenDownloads, style = ButtonStyle.Tertiary)
        }
    }
}

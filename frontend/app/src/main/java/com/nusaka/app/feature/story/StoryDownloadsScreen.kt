package com.nusaka.app.feature.story

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nusaka.app.core.ui.common.*
import com.nusaka.app.core.ui.theme.NusakaColors as C
import com.nusaka.app.core.ui.theme.NusakaDimens as D
import com.nusaka.app.core.ui.theme.NusakaType as T

@Composable
fun StoryDownloadsScreen(onBack: () -> Unit, onRead: (String) -> Unit, vm: StoryDownloadsViewModel = hiltViewModel()) {
    val list by vm.downloads.collectAsStateWithLifecycle()
    val online by vm.online.collectAsStateWithLifecycle()

    vm.confirmRemove?.let { story ->
        NusakaDialog(
            title = "Hapus unduhan?",
            message = "\"${story.title}\" tidak bisa dibaca tanpa internet lagi. Kamu bisa mengunduhnya kapan saja.",
            icon = NusakaIcons.Delete,
            confirmText = "Hapus",
            confirmStyle = ButtonStyle.GhostDanger,
            onConfirm = { vm.remove(story) },
            dismissText = "Batal",
            dismissStyle = ButtonStyle.Tertiary,
            dismissFirst = true,
            onDismiss = { vm.askRemove(null) },
        )
    }

    Column(Modifier.fillMaxSize().background(C.Page).statusBarsPadding().navigationBarsPadding()) {
        TopBar("Unduhan", onBack, Modifier.padding(start = 8.dp, top = 8.dp))
        val items = list ?: run { DownloadsSkeleton(); return@Column }
        LazyColumn(
            contentPadding = PaddingValues(horizontal = D.ScreenMargin, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!online) {
                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(D.RadiusMd))
                            .background(C.PrimarySoft)
                            .padding(12.dp)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NIcon(NusakaIcons.Offline, size = 24.dp, tint = C.TextPrimary)
                        Spacer(Modifier.width(10.dp))
                        Text("Sedang offline. Cerita di bawah tetap bisa dibaca.", style = T.Label)
                    }
                }
            }
            if (items.isEmpty()) {
                item { EmptyDownloads() }
            } else {
                item {
                    Text("${items.size} cerita (${formatBytes(items.sumOf { it.sizeBytes })})", style = T.BodyBold,
                        modifier = Modifier.padding(top = 4.dp))
                }
                items(items, key = { it.id }) { story ->
                    DownloadRow(story, onOpen = { onRead(story.id) }, onRemove = { vm.askRemove(story) })
                }
            }
        }
    }
}

@Composable
private fun DownloadRow(story: DownloadedStory, onOpen: () -> Unit, onRemove: () -> Unit) {
    val completed = story.lastReadPage != null && story.pageCount > 0 && story.lastReadPage >= story.pageCount
    val lang = languageLabel(story.languageName, story.languageCode)
    val meta = if (lang.isNotEmpty()) "$lang · ${story.pageCount} halaman" else "${story.pageCount} halaman"
    StoryCard(
        title = story.title,
        coverImageUrl = story.coverImageUrl,
        coverBg = if (completed) C.SuccessStrong else C.Primary,
        coverInk = if (completed) C.OnColor else C.TextPrimary,
        meta = meta,
        onClick = onOpen,
        description = story.description,
        progressPage = story.lastReadPage,
        pageCount = story.pageCount,
        completed = completed,
        topTrailing = { NusakaIconButton(NusakaIcons.Delete, "Hapus unduhan ${story.title}", onRemove, tint = C.TextSecondary) },
        bottomTrailing = {
            Box(
                Modifier.clip(CircleShape).background(C.Subtle)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(formatBytes(story.sizeBytes), style = T.CaptionBold, color = C.TextSecondary)
            }
        },
    )
}

@Composable
private fun EmptyDownloads() {
    Column(Modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        GaruReading(Modifier.size(120.dp))
        Spacer(Modifier.height(12.dp))
        Text("Belum ada unduhan", style = T.H4)
        Spacer(Modifier.height(4.dp))
        Text("Unduh cerita dari pratinjau untuk dibaca offline.",
            style = T.Body, color = C.TextSecondary, textAlign = TextAlign.Center)
    }
}

@Composable
private fun DownloadsSkeleton() {
    Column(
        Modifier.fillMaxSize().shimmer().padding(D.ScreenMargin).semantics { contentDescription = "Memuat unduhan" },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SkeletonBlock(Modifier.width(170.dp).height(18.dp))
        repeat(3) {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                SkeletonBlock(Modifier.size(width = 84.dp, height = 112.dp), RoundedCornerShape(D.RadiusSm))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonBlock(Modifier.fillMaxWidth(0.75f).height(18.dp))
                    SkeletonBlock(Modifier.fillMaxWidth(0.9f).height(12.dp))
                    SkeletonBlock(Modifier.fillMaxWidth().height(10.dp), RoundedCornerShape(D.RadiusSm))
                    Spacer(Modifier.height(4.dp))
                    SkeletonBlock(Modifier.width(110.dp).height(14.dp))
                }
            }
        }
    }
}

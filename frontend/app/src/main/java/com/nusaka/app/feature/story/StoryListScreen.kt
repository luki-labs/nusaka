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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nusaka.app.core.ui.common.*
import com.nusaka.app.core.ui.theme.NusakaColors as C
import com.nusaka.app.core.ui.theme.NusakaDimens as D
import com.nusaka.app.core.ui.theme.NusakaType as T

@Composable
fun StoryListScreen(
    onRead: (String) -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenShop: () -> Unit,
    vm: StoryListViewModel = hiltViewModel(),
) {
    LifecycleResumeEffect(Unit) { vm.load(); onPauseOrDispose { } }
    val downloads by vm.downloadCount.collectAsStateWithLifecycle()

    vm.preview?.let { story ->
        StoryPreviewSheet(
            story = story,
            unlocking = vm.unlocking,
            downloading = vm.downloading == story.id,
            error = vm.sheetError,
            onDismiss = vm::closePreview,
            onUnlock = { vm.unlock(story) },
            onRead = { vm.closePreview(); onRead(story.id) },
            onDownload = { vm.download(story) },
            onRemoveDownload = { vm.askRemove(story) },
        )
    }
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

    Column(Modifier.fillMaxSize().background(C.Page)) {
    val st = vm.stats
    if (st != null) {
        StatsTopBar(
            st, "", "", emptyList(),
            onSwitchLanguage = {}, onOpenShop = onOpenShop,
            showLanguage = false, title = "Cerita",
        )
    } else {
        Column(Modifier.fillMaxWidth().background(C.Surface)) {
            Row(
                Modifier.fillMaxWidth().padding(start = D.ScreenMargin, end = D.ScreenMargin, top = 12.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Cerita", style = T.H2, modifier = Modifier.semantics { heading() })
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(C.Border))
        }
    }
    Box(Modifier.fillMaxSize().weight(1f)) {
        when (val s = vm.state) {
            is UiState.Loading -> StoryListSkeleton()
            is UiState.Error ->
                if (vm.offline) NoConnectionState(downloads, onRetry = { vm.load() }, onOpenDownloads = onOpenDownloads)
                else ErrorBox(s.message, onRetry = { vm.load() })
            is UiState.Success -> StoryLibrary(
                stories = s.data,
                onOpen = vm::openPreview,
                bottomSpace = GaruClearance + 8.dp + (if (downloads > 0) 72.dp else 0.dp),
            )
        }
        if (downloads > 0) {
            DownloadsButton(
                downloads, onOpenDownloads,
                Modifier.align(Alignment.BottomEnd).padding(end = D.ScreenMargin, bottom = 16.dp),
            )
        }
    }
    }
}

private val GaruClearance = D.BottomNavClearance - 12.dp

@Composable
private fun StoryLibrary(
    stories: List<Story>,
    onOpen: (Story) -> Unit,
    bottomSpace: Dp,
) {
    val groups = remember(stories) {
        listOf(
            "Lanjutkan membaca" to stories.filter { it.isInProgress },
            "Siap dibaca" to stories.filter { it.isUnlocked && !it.isCompleted && !it.isInProgress },
            "Terkunci" to stories.filter { !it.isUnlocked },
            "Selesai" to stories.filter { it.isCompleted },
        ).filter { it.second.isNotEmpty() }
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 4.dp, bottom = bottomSpace)) {
        if (stories.isEmpty()) {
            item { Text("Belum ada cerita.", style = T.Body, color = C.TextSecondary, modifier = Modifier.padding(D.ScreenMargin)) }
        }
        groups.forEach { (title, list) ->
            item(key = "title-$title") {
                Row(
                    Modifier.fillMaxWidth().padding(start = D.ScreenMargin, end = D.ScreenMargin, top = 16.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text(title, style = T.H3, modifier = Modifier.semantics { heading() })
                    Spacer(Modifier.width(8.dp))
                    Text("${list.size}", style = T.Label, color = C.TextSecondary, modifier = Modifier.padding(bottom = 2.dp))
                }
            }
            items(list, key = { it.id }) { story ->
                StoryCard(story, Modifier.padding(horizontal = D.ScreenMargin).padding(bottom = 12.dp)) { onOpen(story) }
            }
        }
    }
}

private data class CoverStyle(val face: Color, val ink: Color)

private fun coverStyle(story: Story): CoverStyle = when {
    !story.isUnlocked -> CoverStyle(C.Border, C.TextSecondary)
    story.isInProgress -> CoverStyle(C.Danger, C.OnColor)
    story.isCompleted || story.download != null -> CoverStyle(C.SuccessStrong, C.OnColor)
    else -> CoverStyle(C.Primary, C.TextPrimary)
}

private fun Story.describe(): String = buildString {
    append("$title, ${languageLabel(languageName, languageCode)}, ")
    append(when {
        !isUnlocked -> "terkunci, $unlockPrice permata"
        isCompleted -> "selesai"
        isInProgress -> "halaman ${lastReadPage ?: 1} dari $pageCount"
        else -> "belum dibaca, $pageCount halaman"
    })
    if (download != null) append(", tersimpan offline")
}

@Composable
private fun StoryCard(story: Story, modifier: Modifier, onClick: () -> Unit) {
    val c = coverStyle(story)
    val lang = languageLabel(story.languageName, story.languageCode)
    val meta = if (lang.isNotEmpty()) "$lang · ${story.pageCount} halaman" else "${story.pageCount} halaman"
    StoryCard(
        title = story.title,
        coverImageUrl = story.coverImageUrl,
        coverBg = c.face,
        coverInk = c.ink,
        meta = meta,
        onClick = onClick,
        modifier = modifier,
        description = story.description,
        contentDescription = story.describe(),
        unlocked = story.isUnlocked,
        progressPage = if (story.isInProgress) (story.lastReadPage ?: 1) else null,
        pageCount = story.pageCount,
        completed = story.isCompleted,
        bottomTrailing = { StatePill(story) },
    )
}

@Composable
private fun StatePill(story: Story) {
    val locked = !story.isUnlocked
    val saved = story.download != null && !story.isCompleted
    if (!locked && !saved) return
    Row(
        Modifier.clip(CircleShape).background(if (locked) C.Border else C.SuccessStrong)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (locked) {
            NIcon(NusakaIcons.Gem, size = 20.dp)
            Spacer(Modifier.width(3.dp))
            Text("${story.unlockPrice}", style = T.CaptionBold, color = C.DangerText)
        } else {
            NIcon(NusakaIcons.Download, size = 20.dp, tint = C.OnColor)
            Spacer(Modifier.width(4.dp))
            Text("Tersimpan", style = T.CaptionBold, color = C.OnColor)
        }
    }
}

@Composable
private fun DownloadsButton(count: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    NusakaCircleButton(
        icon = NusakaIcons.Download,
        description = "Unduhan, $count cerita",
        onClick = onClick,
        modifier = modifier,
        tint = C.TextPrimary,
        badge = if (count > 0) {
            {
                Box(
                    Modifier.align(Alignment.TopEnd).size(20.dp).clip(CircleShape).background(C.Secondary).clearAndSetSemantics { },
                    contentAlignment = Alignment.Center,
                ) { Text("$count", style = T.CaptionBold, color = C.TextPrimary) }
            }
        } else null,
    )
}

@Composable
private fun StoryListSkeleton() {
    Column(
        Modifier.fillMaxSize().shimmer().padding(horizontal = D.ScreenMargin).semantics { contentDescription = "Memuat cerita" },
    ) {
        Spacer(Modifier.height(D.ScreenMargin))
        SkeletonBlock(Modifier.width(190.dp).height(26.dp))
        Spacer(Modifier.height(16.dp))
        repeat(4) {
            Row(Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
                SkeletonBlock(Modifier.size(width = 84.dp, height = 112.dp), RoundedCornerShape(D.RadiusSm))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonBlock(Modifier.fillMaxWidth(0.75f).height(18.dp))
                    SkeletonBlock(Modifier.fillMaxWidth().height(12.dp))
                    SkeletonBlock(Modifier.fillMaxWidth(0.85f).height(12.dp))
                    Spacer(Modifier.height(4.dp))
                    SkeletonBlock(Modifier.width(90.dp).height(24.dp), CircleShape)
                }
            }
        }
    }
}

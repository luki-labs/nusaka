package com.nusaka.app.feature.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nusaka.app.core.ui.common.ButtonSize
import com.nusaka.app.core.ui.common.NIcon
import com.nusaka.app.core.ui.common.NusakaButton
import com.nusaka.app.core.ui.common.NusakaCard
import com.nusaka.app.core.ui.common.NusakaDialog
import com.nusaka.app.core.ui.common.NusakaIcon
import com.nusaka.app.core.ui.common.NusakaIconButton
import com.nusaka.app.core.ui.common.NusakaIcons
import com.nusaka.app.core.ui.common.SkeletonBlock
import com.nusaka.app.core.ui.common.StatItem
import com.nusaka.app.core.ui.common.StateContent
import com.nusaka.app.core.ui.common.UiState
import com.nusaka.app.core.ui.common.shimmer
import com.nusaka.app.core.ui.theme.NusakaColors as C
import com.nusaka.app.core.ui.theme.NusakaDimens as D
import com.nusaka.app.core.ui.theme.NusakaType as T

private data class InventoryItem(val icon: NusakaIcon, val name: String, val amount: Int)

private val sections = listOf(
    ShopItemType.ENERGY to "Energi",
    ShopItemType.GEMS to "Permata",
    ShopItemType.STREAK_FREEZE to "Pembeku Beruntun",
)

@Composable
fun ShopScreen(onBack: () -> Unit, vm: ShopViewModel = hiltViewModel()) {
    vm.message?.let {
        NusakaDialog(title = it.title, message = it.body, confirmText = "Oke", onConfirm = vm::dismiss, onDismiss = vm::dismiss)
    }

    Column(Modifier.fillMaxSize().background(C.Page).statusBarsPadding().navigationBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 8.dp, end = D.ScreenMargin, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NusakaIconButton(NusakaIcons.Back, "Kembali", onBack, tint = C.TextPrimary)
            Spacer(Modifier.width(4.dp))
            Text("Toko", style = T.H3, modifier = Modifier.weight(1f))
            (vm.state as? UiState.Success)?.data?.user?.stats?.gems?.let { gems ->
                StatItem(NusakaIcons.Gem, "$gems", description = "$gems permata")
            }
        }

        Box(Modifier.weight(1f)) {
            StateContent(vm.state, onRetry = { vm.load() }, loading = { ShopSkeleton() }) { data ->
                val gems = data.user.stats.gems
                val inventory = listOf(
                    InventoryItem(NusakaIcons.StreakFreeze, "Pembeku Beruntun", data.user.streakFreeze),
                )
                LazyColumn(
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "h-inventory") {
                        Text(
                            "Inventaris",
                            style = T.Label,
                            color = C.TextSecondary,
                            modifier = Modifier.padding(horizontal = D.ScreenMargin).padding(top = 8.dp).semantics { heading() },
                        )
                    }
                    item(key = "inventory-row") {
                        LazyRow(
                            Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = D.ScreenMargin),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(inventory, key = { it.name }) { inv -> InventoryCard(inv) }
                        }
                    }
                    sections.forEach { (type, label) ->
                        val list = data.items.filter { it.type == type }
                        if (list.isNotEmpty()) {
                            item(key = "h-$type") {
                                Text(
                                    label,
                                    style = T.Label,
                                    color = C.TextSecondary,
                                    modifier = Modifier.padding(horizontal = D.ScreenMargin).padding(top = 12.dp).semantics { heading() },
                                )
                            }
                            items(list, key = { it.id }) { item ->
                                ShopRow(
                                    item = item,
                                    canBuy = gems >= item.price && vm.buyingId == null,
                                    buying = vm.buyingId == item.id,
                                    onBuy = { vm.buy(item) },
                                    modifier = Modifier.padding(horizontal = D.ScreenMargin),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InventoryCard(item: InventoryItem, modifier: Modifier = Modifier) {
    NusakaCard(
        modifier.semantics(mergeDescendants = true) {
            contentDescription = "${item.name}, jumlah ${item.amount}"
        },
    ) {
        Column(
            Modifier.size(144.dp).padding(D.CardPaddingCompact),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            NIcon(item.icon, size = 36.dp)
            Spacer(Modifier.height(8.dp))
            Text(
                item.name,
                style = T.BodyBold,
                color = C.TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "x${item.amount}",
                style = T.Caption,
                color = C.TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ShopRow(
    item: ShopItem,
    canBuy: Boolean,
    buying: Boolean,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon = when (item.type) {
        ShopItemType.ENERGY -> NusakaIcons.Energy
        ShopItemType.GEMS -> NusakaIcons.Gem
        ShopItemType.STREAK_FREEZE -> NusakaIcons.StreakFreeze
    }
    NusakaCard(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(D.CardPadding), verticalAlignment = Alignment.CenterVertically) {
            NIcon(icon, size = 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.name, style = T.BodyBold)
                item.description?.let { Text(it, style = T.Caption, color = C.TextSecondary) }
            }
            Spacer(Modifier.width(12.dp))
            PriceButton(item.price, canBuy, buying, onBuy, Modifier.semantics {
                contentDescription = "Beli ${item.name} seharga ${item.price} permata"
            })
        }
    }
}

@Composable
private fun PriceButton(price: Int, enabled: Boolean, loading: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) =
    NusakaButton(
        "$price", onClick = onClick, modifier = modifier, enabled = enabled, loading = loading, size = ButtonSize.Small,
        leading = { NIcon(NusakaIcons.Gem, size = 18.dp, modifier = if (enabled) Modifier else Modifier.alpha(0.45f)) },
    )

@Composable
private fun ShopSkeleton() {
    Column(
        Modifier.fillMaxSize().shimmer().padding(horizontal = D.ScreenMargin).semantics { contentDescription = "Memuat toko" },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        SkeletonBlock(Modifier.width(96.dp).height(14.dp))
        SkeletonBlock(Modifier.size(144.dp), RoundedCornerShape(D.RadiusLg))
        repeat(2) {
            Spacer(Modifier.height(8.dp))
            SkeletonBlock(Modifier.width(120.dp).height(14.dp))
            repeat(3) {
                Row(
                    Modifier.fillMaxWidth().height(80.dp).padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SkeletonBlock(Modifier.size(40.dp), RoundedCornerShape(D.RadiusMd))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SkeletonBlock(Modifier.fillMaxWidth(0.55f).height(16.dp))
                        SkeletonBlock(Modifier.fillMaxWidth(0.8f).height(12.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    SkeletonBlock(Modifier.size(72.dp, 40.dp), RoundedCornerShape(D.RadiusMd))
                }
            }
        }
    }
}

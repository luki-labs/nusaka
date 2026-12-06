package com.nusaka.app.core.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nusaka.app.R

@JvmInline
value class NusakaIcon(@DrawableRes val resId: Int)

object NusakaIcons {
    val NavStory = NusakaIcon(R.drawable.ic_book_outline)
    val NavStoryActive = NusakaIcon(R.drawable.ic_book_filled)
    val NavQuest = NusakaIcon(R.drawable.ic_target_outline)
    val NavQuestActive = NusakaIcon(R.drawable.ic_target_filled)
    val NavLeaderboard = NusakaIcon(R.drawable.ic_trophy_outline)
    val NavLeaderboardActive = NusakaIcon(R.drawable.ic_trophy_filled)
    val NavProfile = NusakaIcon(R.drawable.ic_person_outline)
    val NavProfileActive = NusakaIcon(R.drawable.ic_person_filled)

    val Streak = NusakaIcon(R.drawable.ic_flame_filled)
    val Energy = NusakaIcon(R.drawable.ic_bolt_filled)
    val Gem = NusakaIcon(R.drawable.ic_diamond_filled)
    val Xp = NusakaIcon(R.drawable.ic_star_filled)
    val StreakFreeze = NusakaIcon(R.drawable.ic_snowflake_outline)
    val Reward = NusakaIcon(R.drawable.ic_gift_outline)
    val TopRank = NusakaIcon(R.drawable.ic_trophy_filled)
    val Story = NusakaIcon(R.drawable.ic_book_outline)
    val Timer = NusakaIcon(R.drawable.ic_stopwatch_outline)

    val Play = NusakaIcon(R.drawable.ic_play_filled)
    val Check = NusakaIcon(R.drawable.ic_check_outline)
    val Locked = NusakaIcon(R.drawable.ic_lock_outline)
    val Retry = NusakaIcon(R.drawable.ic_rotate_ccw_outline)
    val Offline = NusakaIcon(R.drawable.ic_wifi_off_outline)
    val Error = NusakaIcon(R.drawable.ic_frown_outline)

    val Email = NusakaIcon(R.drawable.ic_envelope_outline)
    val Username = NusakaIcon(R.drawable.ic_person_outline)
    val Password = NusakaIcon(R.drawable.ic_lock_outline)
    val PasswordShow = NusakaIcon(R.drawable.ic_eye_outline)
    val PasswordHide = NusakaIcon(R.drawable.ic_eye_off_outline)

    val Back = NusakaIcon(R.drawable.ic_arrow_left_outline)
    val Close = NusakaIcon(R.drawable.ic_x_outline)
    val Dropdown = NusakaIcon(R.drawable.ic_chevron_down_outline)
    val NavigateNext = NusakaIcon(R.drawable.ic_chevron_right_outline)
    val Settings = NusakaIcon(R.drawable.ic_gear_outline)
    val Download = NusakaIcon(R.drawable.ic_download_outline)
    val Delete = NusakaIcon(R.drawable.ic_trash_outline)
    val Audio = NusakaIcon(R.drawable.ic_speaker_outline)
}

@Composable
fun NIcon(
    icon: NusakaIcon,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = Color.Unspecified,
    contentDescription: String? = null,
) {
    Image(
        painterResource(icon.resId),
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        colorFilter = if (tint != Color.Unspecified) ColorFilter.tint(tint) else null,
    )
}

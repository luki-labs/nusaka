package com.nusaka.app.core.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nusaka.app.core.model.WeekDay
import com.nusaka.app.core.ui.theme.NusakaColors as C
import com.nusaka.app.core.ui.theme.NusakaDimens as D
import com.nusaka.app.core.ui.theme.NusakaType as T

@Composable
fun WeeklyStreakCard(days: List<WeekDay>, modifier: Modifier = Modifier) {
    NusakaCard(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = D.CardPaddingCompact, vertical = D.CardPadding),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            days.forEach { day ->
                Column(
                    Modifier.weight(1f).semantics(mergeDescendants = true) {
                        contentDescription = dayDescription(day)
                    },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(day.label, style = T.Caption, color = C.TextSecondary, maxLines = 1)
                    Spacer(Modifier.height(8.dp))
                    WeekDayCircle(day.state)
                }
            }
        }
    }
}

@Composable
private fun WeekDayCircle(state: WeekDay.State) {
    when (state) {
        WeekDay.State.DONE -> Box(
            Modifier.size(34.dp),
            contentAlignment = Alignment.Center,
        ) { NIcon(NusakaIcons.Streak, size = 30.dp) }
        WeekDay.State.TODAY -> Box(
            Modifier.size(34.dp).clip(CircleShape).background(C.PrimarySoft),
            contentAlignment = Alignment.Center,
        ) { Box(Modifier.size(6.dp).clip(CircleShape).background(C.SecondaryText)) }
        WeekDay.State.MISSED, WeekDay.State.FUTURE -> Box(
            Modifier.size(34.dp).clip(CircleShape).background(C.Subtle),
        )
    }
}

private fun dayDescription(day: WeekDay): String = when (day.state) {
    WeekDay.State.DONE -> "${day.label}: selesai"
    WeekDay.State.TODAY -> "${day.label}: hari ini"
    WeekDay.State.MISSED -> "${day.label}: belum"
    WeekDay.State.FUTURE -> "${day.label}: mendatang"
}

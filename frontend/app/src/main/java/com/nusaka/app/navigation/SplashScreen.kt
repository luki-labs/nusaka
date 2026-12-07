package com.nusaka.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nusaka.app.core.ui.common.GaruAnimated
import com.nusaka.app.core.ui.theme.NusakaColors as C
import com.nusaka.app.core.ui.theme.NusakaDimens as D
import com.nusaka.app.core.ui.theme.NusakaType as T
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val finished by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        delay(SplashHoldMs)
        finished()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(C.Page)
            .systemBarsPadding()
            .padding(horizontal = D.ScreenMargin)
            .semantics(mergeDescendants = true) { contentDescription = "Nusaka" },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GaruAnimated(modifier = Modifier.size(SplashGaruSize), tapAction = null)
        Spacer(Modifier.height(20.dp))
        Text(
            text = "Nusaka",
            style = T.H1.copy(fontSize = 48.sp, lineHeight = 54.sp),
            textAlign = TextAlign.Center,
        )
    }
}

private val SplashGaruSize = 180.dp
private const val SplashHoldMs = 1000L

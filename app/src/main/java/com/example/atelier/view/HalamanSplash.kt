package com.example.atelier.view

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.atelier.R
import com.example.atelier.ui.theme.AtelierGradien
import com.example.atelier.view.komponen.dekorasiLingkaran

/*
 * Halaman pembuka (REQ-AUTH-01): latar gradien dengan logo yang muncul
 * membesar perlahan. Selama sesi dibaca dari DataStore halaman ini tampil;
 * setelah itu PetaNavigasi membuka Beranda atau Login.
 */
@Composable
fun HalamanSplash(modifier: Modifier = Modifier) {
    // Animasi masuk: logo membesar dari 0.7x ke 1x sambil memudar masuk
    val masuk = remember { Animatable(0f) }
    LaunchedEffect(Unit) { masuk.animateTo(1f, tween(durationMillis = 700, easing = FastOutSlowInEasing)) }

    Box(
        modifier = modifier.fillMaxSize().background(AtelierGradien.header).dekorasiLingkaran(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.alpha(masuk.value).scale(0.7f + 0.3f * masuk.value)
        ) {
            LogoAtelier(terang = true)
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 3.sp),
                color = Color.White
            )
            Text(stringResource(R.string.app_tagline), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
        }
        CircularProgressIndicator(
            color = Color.White,
            strokeWidth = 3.dp,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 56.dp).size(28.dp)
        )
    }
}

package com.project.campusissuereporter.ui.splash

import android.graphics.drawable.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.project.campusissuereporter.R // Change to your R file
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer

@Composable
fun SplashScreen(onAnimationFinished: () -> Unit) {
    // ... (the rest of your SplashScreen code is the same)
    val context = LocalContext.current
    val animatedDrawable = remember {
        context.getDrawable(R.drawable.avd_splash_logo) as? Animatable
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.avd_splash_logo),
            contentDescription = "App Logo Animation",
            // ADD THIS MODIFIER CHAIN to force software rendering
            modifier = Modifier.graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        )
    }

    LaunchedEffect(Unit) {
        animatedDrawable?.start()
        delay(2000L)
        onAnimationFinished()
    }
}
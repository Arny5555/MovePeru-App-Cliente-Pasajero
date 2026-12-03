package com.example.moveperu.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveperu.ui.components.AppLogo
import com.example.moveperu.ui.theme.BackgroundLight
import com.example.moveperu.ui.theme.PrimaryBlue
import com.example.moveperu.ui.theme.SecondaryBlue
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    sesionActiva: Boolean,
    onNavToHome: () -> Unit,
    onNavToLogin: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(900L)
        if (sesionActiva) onNavToHome() else onNavToLogin()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.White, BackgroundLight)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AppLogo(size = 90.dp)
            Spacer(modifier = Modifier.height(18.dp))
            CircularProgressIndicator(color = PrimaryBlue, strokeWidth = 3.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Conectando con Núcleo Financiero Banco Andino...",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = SecondaryBlue
            )
        }
    }
}

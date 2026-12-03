package com.example.moveperu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveperu.ui.theme.AccentTeal
import com.example.moveperu.ui.theme.PrimaryBlue
import com.example.moveperu.ui.theme.SecondaryBlue

@Composable
fun AppLogo(size: Dp = 76.dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(PrimaryBlue, SecondaryBlue, AccentTeal)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.DirectionsCar,
                contentDescription = "MovePerú Pasajero",
                tint = Color.White,
                modifier = Modifier.size(size * 0.56f)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Move · Pasajero",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = PrimaryBlue
        )
        Text(
            text = "Movilidad Inteligente & Pagos Banco Andino",
            fontSize = 11.sp,
            color = SecondaryBlue
        )
    }
}

package com.example.moveperu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ConnectivityBanner(
    estaConectado: Boolean,
    operacionesPendientes: Int,
    onClickSync: () -> Unit
) {
    val bgColor = when {
        !estaConectado -> Color(0xFF171717)
        operacionesPendientes > 0 -> Color(0xFF171717)
        else -> Color(0xFF0A0A0A)
    }

    val texto = when {
        !estaConectado -> "Modo Offline · $operacionesPendientes operaciones en cola"
        operacionesPendientes > 0 -> "En línea · $operacionesPendientes operaciones por sincronizar"
        else -> "En línea · Banco Andino conectado"
    }

    val icono = when {
        !estaConectado -> Icons.Default.CloudOff
        operacionesPendientes > 0 -> Icons.Default.Sync
        else -> Icons.Default.CloudDone
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .clickable { onClickSync() }
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = texto,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            text = "Ver Sync",
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

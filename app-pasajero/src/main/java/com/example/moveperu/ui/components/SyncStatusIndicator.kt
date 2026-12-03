package com.example.moveperu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveperu.model.EstadoSincronizacion

@Composable
fun SyncStatusIndicator(estado: EstadoSincronizacion) {
    val (bg, fg, label, icon) = when (estado) {
        EstadoSincronizacion.SINCRONIZADO -> Quad(
            Color(0xFFE8F5E9),
            Color(0xFF2E7D32),
            "Sincronizado",
            Icons.Default.CheckCircle
        )
        EstadoSincronizacion.PENDIENTE -> Quad(
            Color(0xFFFFF3E0),
            Color(0xFFEF6C00),
            "Pendiente Sync",
            Icons.Default.Schedule
        )
        EstadoSincronizacion.ERROR -> Quad(
            Color(0xFFFFEBEE),
            Color(0xFFC62828),
            "Reintentar",
            Icons.Default.ErrorOutline
        )
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = fg,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = fg
        )
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

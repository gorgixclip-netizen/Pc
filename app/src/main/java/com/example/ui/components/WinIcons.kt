package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Grid4x4
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.DesktopAppType

@Composable
fun Win11LogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val gap = this.size.minDimension * 0.08f
        val tileW = (this.size.width - gap) / 2f
        val tileH = (this.size.height - gap) / 2f
        val radius = CornerRadius(tileW * 0.14f, tileW * 0.14f)

        val topLeftBrush = Brush.linearGradient(
            colors = listOf(Color(0xFF7CE8FF), Color(0xFF38BDF8)),
            start = Offset.Zero,
            end = Offset(tileW, tileH),
        )
        val topRightBrush = Brush.linearGradient(
            colors = listOf(Color(0xFF4CC2FF), Color(0xFF0096F0)),
            start = Offset(tileW + gap, 0f),
            end = Offset(this.size.width, tileH),
        )
        val bottomLeftBrush = Brush.linearGradient(
            colors = listOf(Color(0xFF2FA8FF), Color(0xFF0078D4)),
            start = Offset(0f, tileH + gap),
            end = Offset(tileW, this.size.height),
        )
        val bottomRightBrush = Brush.linearGradient(
            colors = listOf(Color(0xFF1E88E5), Color(0xFF005FB8)),
            start = Offset(tileW + gap, tileH + gap),
            end = Offset(this.size.width, this.size.height),
        )

        drawRoundRect(topLeftBrush, Offset(0f, 0f), Size(tileW, tileH), radius)
        drawRoundRect(topRightBrush, Offset(tileW + gap, 0f), Size(tileW, tileH), radius)
        drawRoundRect(bottomLeftBrush, Offset(0f, tileH + gap), Size(tileW, tileH), radius)
        drawRoundRect(bottomRightBrush, Offset(tileW + gap, tileH + gap), Size(tileW, tileH), radius)
    }
}

@Composable
fun DesktopAppBadge(
    type: DesktopAppType,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
) {
    val (colors, icon, tint) = when (type) {
        DesktopAppType.THIS_PC -> Triple(
            listOf(Color(0xFF2684FF), Color(0xFF0052CC)),
            Icons.Rounded.Computer,
            Color(0xFFEAF4FF),
        )
        DesktopAppType.FILE_EXPLORER -> Triple(
            listOf(Color(0xFFFBBF24), Color(0xFFD97706)),
            Icons.Rounded.Folder,
            Color(0xFF231703),
        )
        DesktopAppType.RECYCLE_BIN -> Triple(
            listOf(Color(0xFF475569), Color(0xFF1E293B)),
            Icons.Rounded.DeleteOutline,
            Color(0xFFCBD5E1),
        )
        DesktopAppType.BROWSER -> Triple(
            listOf(Color(0xFF06B6D4), Color(0xFF1D4ED8)),
            Icons.Rounded.Public,
            Color(0xFFFFFFFF),
        )
        DesktopAppType.GAMES_HUB -> Triple(
            listOf(Color(0xFFEC4899), Color(0xFF8B5CF6)),
            Icons.Rounded.SportsEsports,
            Color(0xFFFFFFFF),
        )
        DesktopAppType.INSTALLED_APPS -> Triple(
            listOf(Color(0xFF6366F1), Color(0xFF4338CA)),
            Icons.Rounded.Apps,
            Color(0xFFFFFFFF),
        )
        DesktopAppType.PERMISSIONS -> Triple(
            listOf(Color(0xFF10B981), Color(0xFF047857)),
            Icons.Rounded.Shield,
            Color(0xFFECFFF7),
        )
        DesktopAppType.SETTINGS -> Triple(
            listOf(Color(0xFF64748B), Color(0xFF334155)),
            Icons.Rounded.Settings,
            Color(0xFFF1F5F9),
        )
        DesktopAppType.NOTEPAD -> Triple(
            listOf(Color(0xFF38BDF8), Color(0xFF0284C7)),
            Icons.Rounded.Description,
            Color(0xFFFFFFFF),
        )
        DesktopAppType.GAME_2048 -> Triple(
            listOf(Color(0xFFF59E0B), Color(0xFFEA580C)),
            Icons.Rounded.Grid4x4,
            Color(0xFFFFFFFF),
        )
        DesktopAppType.GAME_SNAKE -> Triple(
            listOf(Color(0xFF22C55E), Color(0xFF059669)),
            Icons.Rounded.SportsEsports,
            Color(0xFFFFFFFF),
        )
        DesktopAppType.GAME_TICTACTOE -> Triple(
            listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)),
            Icons.Rounded.Tag,
            Color(0xFFFFFFFF),
        )
    }

    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Brush.linearGradient(colors))
            .border(0.8.dp, Color.White.copy(alpha = 0.22f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = type.title,
            tint = tint,
            modifier = Modifier.size(size * 0.58f),
        )
    }
}

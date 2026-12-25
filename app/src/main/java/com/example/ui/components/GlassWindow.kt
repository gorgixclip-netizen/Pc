package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.SnapLayout
import com.example.model.WindowState
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinBorderActive
import com.example.ui.theme.WinBorderSubtle
import com.example.ui.theme.WinDanger
import com.example.ui.theme.WinSurfaceElevated
import com.example.ui.theme.WinSurfaceMica
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary
import kotlin.math.roundToInt

@Composable
fun GlassWindowFrame(
    window: WindowState,
    isActive: Boolean,
    desktopWidthPx: Float,
    desktopHeightPx: Float,
    snapEnabled: Boolean,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
    onSnap: (SnapLayout) -> Unit,
    onMoveByFraction: (Float, Float) -> Unit,
    onResizeByFraction: (Float, Float) -> Unit,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val widthPx = (desktopWidthPx * window.widthFraction).coerceAtLeast(240f)
    val heightPx = (desktopHeightPx * window.heightFraction).coerceAtLeast(180f)
    val widthDp = with(density) { widthPx.toDp() }
    val heightDp = with(density) { heightPx.toDp() }
    val offsetX = (desktopWidthPx * window.xFraction).roundToInt()
    val offsetY = (desktopHeightPx * window.yFraction).roundToInt()

    val windowShape = RoundedCornerShape(if (window.isMaximized) 8.dp else 12.dp)
    val borderColor = if (isActive) WinBorderActive else WinBorderSubtle
    var showSnapMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX, offsetY) }
            .zIndex(window.zIndex.toFloat())
            .width(widthDp)
            .height(heightDp)
            .shadow(
                elevation = if (isActive) 18.dp else 6.dp,
                shape = windowShape,
                ambientColor = Color.Black,
                spotColor = if (isActive) WinAccentCyan.copy(alpha = 0.25f) else Color.Black,
            )
            .clip(windowShape)
            .background(WinSurfaceMica)
            .border(if (isActive) 1.dp else 0.75.dp, borderColor, windowShape)
            .clickable(interactionSource = null, indication = null, onClick = onFocus)
            .testTag("window_${window.type.name.lowercase()}"),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact Draggable Title Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .background(
                        if (isActive) WinSurfaceElevated else WinSurfaceMica
                    )
                    .pointerInput(window.id, desktopWidthPx, desktopHeightPx) {
                        detectDragGestures(
                            onDragStart = { onFocus() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                if (desktopWidthPx > 0f && desktopHeightPx > 0f) {
                                    onMoveByFraction(
                                        dragAmount.x / desktopWidthPx,
                                        dragAmount.y / desktopHeightPx,
                                    )
                                }
                            },
                        )
                    }
                    .padding(start = 8.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DesktopAppBadge(type = window.type, size = 18.dp)
                Spacer(Modifier.width(7.dp))
                Text(
                    text = window.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isActive) WinTextPrimary else WinTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                // Snap Layout Button
                if (snapEnabled) {
                    val snapCd = stringResource(R.string.window_snap)
                    Box {
                        CompactTitleButton(
                            icon = Icons.Rounded.GridView,
                            contentDescription = snapCd,
                            tint = WinTextSecondary,
                            onClick = {
                                onFocus()
                                showSnapMenu = true
                            },
                            testTag = "window_snap_${window.type.name.lowercase()}",
                        )
                        DropdownMenu(
                            expanded = showSnapMenu,
                            onDismissRequest = { showSnapMenu = false },
                            modifier = Modifier.background(WinSurfaceElevated),
                        ) {
                            SnapLayoutPickerContent(
                                onPick = { layout ->
                                    showSnapMenu = false
                                    onSnap(layout)
                                },
                            )
                        }
                    }
                }

                CompactTitleButton(
                    icon = Icons.Rounded.Minimize,
                    contentDescription = stringResource(R.string.window_minimize),
                    tint = WinTextSecondary,
                    onClick = onMinimize,
                    testTag = "window_min_${window.type.name.lowercase()}",
                )
                CompactTitleButton(
                    icon = if (window.isMaximized) Icons.Rounded.FilterNone else Icons.Rounded.CropSquare,
                    contentDescription = stringResource(R.string.window_maximize),
                    tint = WinTextSecondary,
                    onClick = onToggleMaximize,
                    testTag = "window_max_${window.type.name.lowercase()}",
                )
                CompactTitleButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.window_close),
                    tint = WinDanger,
                    onClick = onClose,
                    testTag = "window_close_${window.type.name.lowercase()}",
                )
            }

            // Hairline divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.6.dp)
                    .background(WinBorderSubtle)
            )

            // Window Body
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clipToBounds(),
            ) {
                content()
            }
        }

        // Bottom-Right Resize Grip Handle
        if (!window.isMaximized) {
            val resizeCd = stringResource(R.string.window_resize)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .minimumInteractiveComponentSize()
                    .size(20.dp)
                    .semantics { contentDescription = resizeCd }
                    .pointerInput(window.id, desktopWidthPx, desktopHeightPx) {
                        detectDragGestures(
                            onDragStart = { onFocus() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                if (desktopWidthPx > 0f && desktopHeightPx > 0f) {
                                    onResizeByFraction(
                                        dragAmount.x / desktopWidthPx,
                                        dragAmount.y / desktopHeightPx,
                                    )
                                }
                            },
                        )
                    }
                    .testTag("window_resize_${window.type.name.lowercase()}"),
                contentAlignment = Alignment.BottomEnd,
            ) {
                Icon(
                    imageVector = Icons.Rounded.DragIndicator,
                    contentDescription = null,
                    tint = if (isActive) WinAccentCyan.copy(alpha = 0.65f) else WinTextSecondary.copy(alpha = 0.35f),
                    modifier = Modifier
                        .size(12.dp)
                        .padding(end = 2.dp, bottom = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun CompactTitleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(30.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription }
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
private fun SnapLayoutPickerContent(
    onPick: (SnapLayout) -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "Snap Layouts",
            style = MaterialTheme.typography.labelMedium,
            color = WinTextSecondary,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SnapMiniTile("Left", onClick = { onPick(SnapLayout.LEFT_HALF) }, activeZones = setOf(0, 2))
            SnapMiniTile("Right", onClick = { onPick(SnapLayout.RIGHT_HALF) }, activeZones = setOf(1, 3))
            SnapMiniTile("Max", onClick = { onPick(SnapLayout.MAXIMIZE) }, activeZones = setOf(0, 1, 2, 3))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SnapMiniTile("TL", onClick = { onPick(SnapLayout.TOP_LEFT) }, activeZones = setOf(0))
            SnapMiniTile("TR", onClick = { onPick(SnapLayout.TOP_RIGHT) }, activeZones = setOf(1))
            SnapMiniTile("BL", onClick = { onPick(SnapLayout.BOTTOM_LEFT) }, activeZones = setOf(2))
            SnapMiniTile("BR", onClick = { onPick(SnapLayout.BOTTOM_RIGHT) }, activeZones = setOf(3))
        }
        DropdownMenuItem(
            text = { Text("Center Window", style = MaterialTheme.typography.bodySmall) },
            onClick = { onPick(SnapLayout.CENTER) },
        )
    }
}

@Composable
private fun SnapMiniTile(
    label: String,
    activeZones: Set<Int>,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = Color(0xFF0F172A),
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .border(0.75.dp, WinBorderSubtle, RoundedCornerShape(6.dp)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Box(
                        Modifier
                            .size(width = 14.dp, height = 8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (0 in activeZones) WinAccentCyan else Color(0x33FFFFFF))
                    )
                    Box(
                        Modifier
                            .size(width = 14.dp, height = 8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (1 in activeZones) WinAccentCyan else Color(0x33FFFFFF))
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Box(
                        Modifier
                            .size(width = 14.dp, height = 8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (2 in activeZones) WinAccentCyan else Color(0x33FFFFFF))
                    )
                    Box(
                        Modifier
                            .size(width = 14.dp, height = 8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (3 in activeZones) WinAccentCyan else Color(0x33FFFFFF))
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = WinTextSecondary,
            )
        }
    }
}

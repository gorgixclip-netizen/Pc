package com.example.ui.windows

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DesktopAppType
import com.example.ui.components.DesktopAppBadge
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinAccentCyanSoft
import com.example.ui.theme.WinBorderSubtle
import com.example.ui.theme.WinSuccess
import com.example.ui.theme.WinSurfaceCard
import com.example.ui.theme.WinSurfaceElevated
import com.example.ui.theme.WinTextMuted
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary

private data class WebWindowShortcut(
    val title: String,
    val subtitle: String,
    val url: String,
    val icon: ImageVector,
    val colors: List<Color>,
)

private val WebAppsList = listOf(
    WebWindowShortcut("YouTube", "Video & Music", "https://m.youtube.com", Icons.Rounded.Movie, listOf(Color(0xFFEF4444), Color(0xFF991B1B))),
    WebWindowShortcut("Google", "Search & Web", "https://www.google.com", Icons.Rounded.Search, listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))),
    WebWindowShortcut("Wikipedia", "Encyclopedia", "https://en.m.wikipedia.org", Icons.Rounded.MenuBook, listOf(Color(0xFF64748B), Color(0xFF334155))),
    WebWindowShortcut("GitHub", "Code & Repos", "https://github.com", Icons.Rounded.Code, listOf(Color(0xFF475569), Color(0xFF0F172A))),
    WebWindowShortcut("Maps", "Explore Maps", "https://www.openstreetmap.org", Icons.Rounded.Explore, listOf(Color(0xFF10B981), Color(0xFF047857))),
    WebWindowShortcut("DuckDuckGo", "Private Search", "https://duckduckgo.com", Icons.Rounded.Public, listOf(Color(0xFFF97316), Color(0xFFC2410C))),
    WebWindowShortcut("Photopea", "Web Photo Editor", "https://www.photopea.com", Icons.Rounded.Language, listOf(Color(0xFF14B8A6), Color(0xFF0F766E))),
    WebWindowShortcut("Reddit", "Communities", "https://www.reddit.com", Icons.Rounded.Language, listOf(Color(0xFFFF4500), Color(0xFFB91C1C))),
)

private val WebGamesList = listOf(
    WebWindowShortcut("Poki Games", "HTML5 Arcade", "https://poki.com", Icons.Rounded.SportsEsports, listOf(Color(0xFF06B6D4), Color(0xFF2563EB))),
    WebWindowShortcut("CrazyGames", "Online Games", "https://www.crazygames.com", Icons.Rounded.SportsEsports, listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9))),
    WebWindowShortcut("Lichess", "Online Chess", "https://lichess.org", Icons.Rounded.SportsEsports, listOf(Color(0xFF334155), Color(0xFF0F172A))),
    WebWindowShortcut("Play 2048 Web", "Classic Puzzle", "https://play2048.co", Icons.Rounded.SportsEsports, listOf(Color(0xFFF59E0B), Color(0xFFD97706))),
)

@Composable
fun GamesHubWindow(
    onOpenWebWindow: (title: String, url: String) -> Unit,
    onOpenBuiltInGame: (DesktopAppType) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Built-in & Web Games, 1 = Web Apps
    var customUrl by remember { mutableStateOf("") }

    val openCustomUrl = {
        val raw = customUrl.trim()
        if (raw.isNotEmpty()) {
            val url = when {
                raw.startsWith("https://") -> raw
                raw.startsWith("http://") -> raw.replaceFirst("http://", "https://")
                raw.contains('.') && !raw.contains(' ') -> "https://$raw"
                else -> "https://www.google.com/search?q=${android.net.Uri.encode(raw)}"
            }
            val title = raw.removePrefix("https://").removePrefix("http://").substringBefore('/').take(18)
            onOpenWebWindow(title.ifBlank { "Web Window" }, url)
            customUrl = ""
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Tabs + custom URL opener
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(WinSurfaceElevated)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Games (Inside Window)", style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = WinAccentCyanSoft,
                        selectedLabelColor = WinAccentCyan,
                    ),
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("Web Apps & Browser", style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = WinAccentCyanSoft,
                        selectedLabelColor = WinAccentCyan,
                    ),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x44000000))
                        .border(0.7.dp, WinBorderSubtle, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (customUrl.isEmpty()) {
                        Text(
                            text = "Open any website/game in a new window (e.g. youtube.com)",
                            style = MaterialTheme.typography.labelSmall,
                            color = WinTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = customUrl,
                        onValueChange = { customUrl = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.labelMedium.copy(color = WinTextPrimary),
                        cursorBrush = SolidColor(WinAccentCyan),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { openCustomUrl() }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                FilledTonalButton(
                    onClick = openCustomUrl,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = WinAccentCyanSoft,
                        contentColor = WinAccentCyan,
                    ),
                ) {
                    Text("Open", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // Info bar
        Text(
            text = "এখানে সব Web App ও Game সরাসরি Windows 11-এর ভেতরেই আলাদা ড্র্যাগেবল উইন্ডোতে ওপেন হবে (বাহিরে যাবে না)।",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = BengaliFontFamily),
            color = WinTextSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .background(WinAccentCyan.copy(alpha = 0.08f))
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )

        if (selectedTab == 0) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 138.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    listOf(
                        Triple(DesktopAppType.GAME_2048, "Offline Puzzle", "Playable inside window"),
                        Triple(DesktopAppType.GAME_SNAKE, "Offline Arcade", "Touch/D-Pad controls"),
                        Triple(DesktopAppType.GAME_TICTACTOE, "Offline 2P/AI", "Quick match"),
                    )
                ) { (type, sub, _) ->
                    val shape = RoundedCornerShape(10.dp)
                    Row(
                        modifier = Modifier
                            .clip(shape)
                            .background(WinSurfaceCard)
                            .border(0.8.dp, WinSuccess.copy(alpha = 0.35f), shape)
                            .clickable { onOpenBuiltInGame(type) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DesktopAppBadge(type = type, size = 34.dp)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(type.title, style = MaterialTheme.typography.labelLarge, color = WinTextPrimary, maxLines = 1)
                            Text(sub, style = MaterialTheme.typography.labelSmall, color = WinSuccess, maxLines = 1)
                        }
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = WinSuccess, modifier = Modifier.size(18.dp))
                    }
                }

                items(WebGamesList) { item ->
                    WebShortcutCard(item = item, onClick = { onOpenWebWindow(item.title, item.url) })
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 138.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(WebAppsList) { item ->
                    WebShortcutCard(item = item, onClick = { onOpenWebWindow(item.title, item.url) })
                }
            }
        }
    }
}

@Composable
private fun WebShortcutCard(
    item: WebWindowShortcut,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(WinSurfaceCard)
            .border(0.7.dp, WinBorderSubtle, shape)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Brush.linearGradient(item.colors)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(item.icon, contentDescription = item.title, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.labelLarge, color = WinTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(item.subtitle, style = MaterialTheme.typography.labelSmall, color = WinTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

package com.example.ui.windows

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.WinAccentBlue
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinBorderSubtle
import com.example.ui.theme.WinDanger
import com.example.ui.theme.WinSuccess
import com.example.ui.theme.WinSurfaceCard
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary
import kotlinx.coroutines.delay
import kotlin.random.Random

// ------------------- 2048 -------------------
@Composable
fun Game2048Window() {
    var board by remember { mutableStateOf(new2048Board()) }
    var score by remember { mutableIntStateOf(0) }

    val move: (Int) -> Unit = { dir ->
        val (next, gained, changed) = slide2048(board, dir)
        if (changed) {
            board = spawn2048(next)
            score += gained
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Score: $score",
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                color = WinAccentCyan,
            )
            IconButton(onClick = { board = new2048Board(); score = 0 }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Restart 2048", tint = WinTextPrimary, modifier = Modifier.size(18.dp))
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0E1626))
                .padding(5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            for (r in 0..3) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    for (c in 0..3) {
                        val v = board[r * 4 + c]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(6.dp))
                                .background(tileColor2048(v)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (v > 0) {
                                Text(
                                    text = "$v",
                                    fontSize = if (v >= 1024) 11.sp else 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (v <= 4) Color(0xFF0F172A) else Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DpadKey(Icons.AutoMirrored.Rounded.ArrowBack, "Left") { move(0) }
            DpadKey(Icons.Rounded.ArrowUpward, "Up") { move(1) }
            DpadKey(Icons.Rounded.ArrowDownward, "Down") { move(2) }
            DpadKey(Icons.AutoMirrored.Rounded.ArrowForward, "Right") { move(3) }
        }
    }
}

private fun tileColor2048(v: Int): Color = when (v) {
    0 -> Color(0xFF1A2538)
    2 -> Color(0xFFE2E8F0)
    4 -> Color(0xFFBAE6FD)
    8 -> Color(0xFF38BDF8)
    16 -> Color(0xFF0284C7)
    32 -> Color(0xFFF59E0B)
    64 -> Color(0xFFEA580C)
    128 -> Color(0xFF8B5CF6)
    256 -> Color(0xFF7C3AED)
    else -> Color(0xFF10B981)
}

private fun new2048Board(): List<Int> = spawn2048(spawn2048(List(16) { 0 }))

private fun spawn2048(board: List<Int>): List<Int> {
    val empties = board.indices.filter { board[it] == 0 }
    if (empties.isEmpty()) return board
    val pick = empties[Random.nextInt(empties.size)]
    return board.toMutableList().apply { this[pick] = if (Random.nextFloat() < 0.9f) 2 else 4 }
}

private fun mergeLine(line: List<Int>): Pair<List<Int>, Int> {
    val filtered = line.filter { it != 0 }.toMutableList()
    val result = mutableListOf<Int>()
    var gained = 0
    var i = 0
    while (i < filtered.size) {
        if (i + 1 < filtered.size && filtered[i] == filtered[i + 1]) {
            val merged = filtered[i] * 2
            result.add(merged)
            gained += merged
            i += 2
        } else {
            result.add(filtered[i])
            i += 1
        }
    }
    while (result.size < 4) result.add(0)
    return result to gained
}

private fun slide2048(board: List<Int>, dir: Int): Triple<List<Int>, Int, Boolean> {
    val out = MutableList(16) { 0 }
    var totalGain = 0
    for (idx in 0..3) {
        val line = when (dir) {
            0 -> (0..3).map { board[idx * 4 + it] } // Left
            3 -> (3 downTo 0).map { board[idx * 4 + it] } // Right
            1 -> (0..3).map { board[it * 4 + idx] } // Up
            else -> (3 downTo 0).map { board[it * 4 + idx] } // Down
        }
        val (merged, gain) = mergeLine(line)
        totalGain += gain
        for (p in 0..3) {
            when (dir) {
                0 -> out[idx * 4 + p] = merged[p]
                3 -> out[idx * 4 + (3 - p)] = merged[p]
                1 -> out[p * 4 + idx] = merged[p]
                else -> out[(3 - p) * 4 + idx] = merged[p]
            }
        }
    }
    return Triple(out, totalGain, out != board)
}

// ------------------- SNAKE -------------------
@Composable
fun GameSnakeWindow() {
    val grid = 14
    var snake by remember { mutableStateOf(listOf(7 to 7, 6 to 7, 5 to 7)) }
    var dir by remember { mutableStateOf(1 to 0) }
    var food by remember { mutableStateOf(10 to 7) }
    var score by remember { mutableIntStateOf(0) }
    var gameOver by remember { mutableStateOf(false) }

    val reset = {
        snake = listOf(7 to 7, 6 to 7, 5 to 7)
        dir = 1 to 0
        food = 10 to 7
        score = 0
        gameOver = false
    }

    LaunchedEffect(gameOver) {
        while (!gameOver) {
            delay(190L)
            val head = snake.first()
            val next = ((head.first + dir.first + grid) % grid) to ((head.second + dir.second + grid) % grid)
            if (next in snake) {
                gameOver = true
            } else {
                val ate = next == food
                snake = listOf(next) + if (ate) snake else snake.dropLast(1)
                if (ate) {
                    score += 10
                    val empties = buildList {
                        for (x in 0 until grid) for (y in 0 until grid) {
                            if ((x to y) !in snake) add(x to y)
                        }
                    }
                    if (empties.isNotEmpty()) food = empties[Random.nextInt(empties.size)]
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (gameOver) "Game Over • $score" else "Score: $score",
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                color = if (gameOver) WinDanger else WinSuccess,
            )
            IconButton(onClick = reset) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Restart Snake", tint = WinTextPrimary, modifier = Modifier.size(18.dp))
            }
        }

        Canvas(
            modifier = Modifier
                .weight(1f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0A121F))
                .border(0.8.dp, WinBorderSubtle, RoundedCornerShape(10.dp)),
        ) {
            val cellW = size.width / grid
            val cellH = size.height / grid
            // Food
            drawCircle(
                color = Color(0xFFFF6B6B),
                radius = minOf(cellW, cellH) * 0.38f,
                center = Offset(food.first * cellW + cellW / 2f, food.second * cellH + cellH / 2f),
            )
            // Snake
            snake.forEachIndexed { idx, (x, y) ->
                drawRoundRect(
                    color = if (idx == 0) WinAccentCyan else WinSuccess,
                    topLeft = Offset(x * cellW + 1.5f, y * cellH + 1.5f),
                    size = Size(cellW - 3f, cellH - 3f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DpadKey(Icons.AutoMirrored.Rounded.ArrowBack, "Left") { if (dir.first != 1) dir = -1 to 0 }
            DpadKey(Icons.Rounded.ArrowUpward, "Up") { if (dir.second != 1) dir = 0 to -1 }
            DpadKey(Icons.Rounded.ArrowDownward, "Down") { if (dir.second != -1) dir = 0 to 1 }
            DpadKey(Icons.AutoMirrored.Rounded.ArrowForward, "Right") { if (dir.first != -1) dir = 1 to 0 }
        }
    }
}

// ------------------- TIC TAC TOE -------------------
@Composable
fun GameTicTacToeWindow() {
    var cells by remember { mutableStateOf(List(9) { "" }) }
    var xTurn by remember { mutableStateOf(true) }
    val winner = remember(cells) { computeTttWinner(cells) }
    val isDraw = winner == null && cells.none { it.isEmpty() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = when {
                winner != null -> "Winner: $winner!"
                isDraw -> "Draw!"
                else -> "Turn: ${if (xTurn) "X" else "O"}"
            },
            style = MaterialTheme.typography.titleSmall,
            color = when (winner) {
                "X" -> WinAccentCyan
                "O" -> WinDanger
                else -> WinTextPrimary
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 8.dp)
                .aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (r in 0..2) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val value = cells[idx]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(WinSurfaceCard)
                                .border(0.8.dp, WinBorderSubtle, RoundedCornerShape(10.dp))
                                .clickable(enabled = winner == null && value.isEmpty()) {
                                    cells = cells.toMutableList().apply { this[idx] = if (xTurn) "X" else "O" }
                                    xTurn = !xTurn
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = value,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (value == "X") WinAccentCyan else WinDanger,
                            )
                        }
                    }
                }
            }
        }

        FilledTonalButton(
            onClick = { cells = List(9) { "" }; xTurn = true },
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Restart", style = MaterialTheme.typography.labelLarge)
        }
    }
}

private fun computeTttWinner(c: List<String>): String? {
    val lines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6),
    )
    for ((a, b, d) in lines) {
        if (c[a].isNotEmpty() && c[a] == c[b] && c[a] == c[d]) return c[a]
    }
    return null
}

@Composable
private fun DpadKey(
    icon: ImageVector,
    desc: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = WinAccentBlue.copy(alpha = 0.25f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .size(38.dp)
            .border(0.7.dp, WinBorderSubtle, RoundedCornerShape(8.dp)),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = desc, tint = WinTextPrimary, modifier = Modifier.size(18.dp))
        }
    }
}

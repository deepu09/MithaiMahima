package com.example.mithaimahima.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mithaimahima.data.model.Mithai
import com.example.mithaimahima.logic.GridPosition

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.viewState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is GameEffect.ShowMessage -> { /* Show Snackbar */ }
                GameEffect.NavigateBack -> onBack()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar: Score and Moves
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Score", fontSize = 14.sp)
                Text("${state.score}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Moves", fontSize = 14.sp)
                Text("${state.movesLeft}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = if (state.movesLeft < 5) Color.Red else Color.Unspecified)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Divine Gauge
        DivineGauge(progress = state.divineGauge, characterName = state.currentCharacter?.name ?: "")

        Spacer(modifier = Modifier.height(16.dp))

        // Game Grid
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .background(Color(0xFFDEB887), RoundedCornerShape(8.dp))
                .padding(4.dp)
        ) {
            Column {
                state.grid.forEachIndexed { r, row ->
                    Row(modifier = Modifier.weight(1f)) {
                        row.forEachIndexed { c, mithai ->
                            MithaiTile(
                                mithai = mithai,
                                isSelected = state.selectedPosition == GridPosition(r, c),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                                onClick = { 
                                    if (!state.isAnimating && !state.isGameOver) {
                                        viewModel.handleIntent(GameIntent.TapTile(GridPosition(r, c)))
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Power Button
        Button(
            onClick = { viewModel.handleIntent(GameIntent.ActivatePower) },
            enabled = state.divineGauge >= 1.0f,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700))
        ) {
            Text("Divine Power: ${state.currentCharacter?.powerName}", color = Color.Black, fontWeight = FontWeight.Bold)
        }

        if (state.isGameOver) {
            GameOverDialog(
                score = state.score,
                onRestart = { viewModel.handleIntent(GameIntent.RestartGame) },
                onBack = onBack
            )
        }
    }
}

@Composable
fun MithaiTile(
    mithai: Mithai,
    isSelected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .padding(2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.2f))
            .border(if (isSelected) 3.dp else 1.dp, if (isSelected) Color.Yellow else Color.White.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            drawMithai(mithai)
        }
    }
}

fun DrawScope.drawMithai(mithai: Mithai) {
    val w = size.width
    val h = size.height
    
    when (mithai) {
        Mithai.BATASHA -> {
            // Stark white disc, slightly porous
            drawCircle(color = Color.White, radius = w * 0.4f)
            drawCircle(color = Color.LightGray.copy(alpha = 0.3f), radius = w * 0.05f, center = Offset(w * 0.4f, h * 0.4f))
            drawCircle(color = Color.LightGray.copy(alpha = 0.3f), radius = w * 0.03f, center = Offset(w * 0.6f, h * 0.5f))
        }
        Mithai.GACHAK -> {
            // Amber rectangle with peanut/sesame specks
            drawRect(color = Color(0xFFCD853F), size = Size(w * 0.8f, h * 0.6f), topLeft = Offset(w * 0.1f, h * 0.2f))
            repeat(10) {
                drawCircle(
                    color = Color(0xFFF5DEB3),
                    radius = w * 0.05f,
                    center = Offset(w * (0.2f + it * 0.06f), h * (0.3f + (it % 2) * 0.2f))
                )
            }
        }
        Mithai.NARKEL_NARU -> {
            // Fibrous coconut ball
            drawCircle(color = Color(0xFFFFF8E1), radius = w * 0.45f)
            // Draw "fibers"
            for (i in 0 until 360 step 30) {
                drawLine(
                    color = Color.LightGray,
                    start = center,
                    end = Offset(
                        center.x + (w * 0.45f) * kotlin.math.cos(Math.toRadians(i.toDouble())).toFloat(),
                        center.y + (h * 0.45f) * kotlin.math.sin(Math.toRadians(i.toDouble())).toFloat()
                    ),
                    strokeWidth = 2f
                )
            }
        }
        Mithai.PARVAL_MITHAI -> {
            // Green gourd with white filling
            val path = Path().apply {
                moveTo(w * 0.2f, h * 0.5f)
                quadraticBezierTo(w * 0.5f, h * 0.1f, w * 0.8f, h * 0.5f)
                quadraticBezierTo(w * 0.5f, h * 0.9f, w * 0.2f, h * 0.5f)
            }
            drawPath(path, color = Color(0xFF2E7D32))
            drawOval(color = Color.White, topLeft = Offset(w * 0.35f, h * 0.4f), size = Size(w * 0.3f, h * 0.2f))
        }
        Mithai.BOONDI_LADOO -> {
            // Golden orange bubbly ball
            drawCircle(color = Color(0xFFFFA000), radius = w * 0.45f)
            repeat(15) {
                drawCircle(
                    color = Color(0xFFFFD54F),
                    radius = w * 0.08f,
                    center = Offset(
                        center.x + (w * 0.3f) * kotlin.math.cos(it.toDouble()).toFloat(),
                        center.y + (h * 0.3f) * kotlin.math.sin(it.toDouble()).toFloat()
                    )
                )
            }
        }
        Mithai.SOAN_PAPDI -> {
            // Pale yellow flaky cube
            drawRect(color = Color(0xFFFFF9C4), size = Size(w * 0.7f, h * 0.7f), topLeft = Offset(w * 0.15f, h * 0.15f))
            for (i in 1..5) {
                drawLine(
                    color = Color.Gray.copy(alpha = 0.2f),
                    start = Offset(w * 0.15f, h * (0.15f + i * 0.12f)),
                    end = Offset(w * 0.85f, h * (0.15f + i * 0.12f)),
                    strokeWidth = 1f
                )
            }
        }
        Mithai.PETHA -> {
            // Translucent white cube
            drawRect(color = Color.White.copy(alpha = 0.8f), size = Size(w * 0.7f, h * 0.7f), topLeft = Offset(w * 0.15f, h * 0.15f))
            drawRect(color = Color.White, size = Size(w * 0.7f, h * 0.7f), topLeft = Offset(w * 0.15f, h * 0.15f), style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
        }
    }
}

@Composable
fun DivineGauge(progress: Float, characterName: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("Divine Gauge ($characterName)", fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text("${(progress * 100).toInt()}%", fontSize = 12.sp)
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = Color(0xFFFFD700),
            trackColor = Color.LightGray
        )
    }
}

@Composable
fun GameOverDialog(score: Long, onRestart: () -> Unit, onBack: () -> Unit) {
    AlertDialog(
        onDismissRequest = { },
        title = { Text("Game Over") },
        text = { Text("Level Complete! Your Score: $score") },
        confirmButton = {
            Button(onClick = onRestart) { Text("Play Again") }
        },
        dismissButton = {
            TextButton(onClick = onBack) { Text("Back to Levels") }
        }
    )
}

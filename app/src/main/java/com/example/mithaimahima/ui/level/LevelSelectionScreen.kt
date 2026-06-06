package com.example.mithaimahima.ui.level

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mithaimahima.data.local.GameDatabase
import com.example.mithaimahima.data.local.LevelProgress
import com.example.mithaimahima.data.model.CharacterRegistry
import kotlinx.coroutines.flow.first

@Composable
fun LevelSelectionScreen(
    onLevelSelected: (Int) -> Unit,
    database: GameDatabase
) {
    val progressList by database.levelProgressDao().getAllProgress()
        .collectAsState(initial = emptyList())

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Mithai Mahima", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8B4513))
        Text("Select Level", fontSize = 24.sp, modifier = Modifier.padding(bottom = 24.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items((1..10).toList()) { levelId ->
                val progress = progressList.find { it.levelId == levelId }
                val isUnlocked = levelId == 1 || progress?.isUnlocked == true
                val stars = progress?.stars ?: 0
                val character = CharacterRegistry.getById(levelId)

                LevelCard(
                    levelId = levelId,
                    characterName = character.name,
                    stars = stars,
                    isUnlocked = isUnlocked,
                    onClick = { if (isUnlocked) onLevelSelected(levelId) }
                )
            }
        }
    }
}

@Composable
fun LevelCard(
    levelId: Int,
    characterName: String,
    stars: Int,
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable(enabled = isUnlocked) { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) Color(0xFFFFF8DC) else Color.LightGray
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Level $levelId", fontWeight = FontWeight.Bold)
            Text(characterName, fontSize = 14.sp)
            Row {
                repeat(3) { index ->
                    Text(
                        text = if (index < stars) "★" else "☆",
                        color = if (index < stars) Color.Yellow else Color.Gray,
                        fontSize = 20.sp
                    )
                }
            }
            if (!isUnlocked) {
                Text("Locked", fontSize = 10.sp, color = Color.Red)
            }
        }
    }
}

// Helper to use StateFlow in Compose without collecting multiple times if not needed, 
// though collectAsState is standard.
@Composable
fun <T> mutableStateFlowOf(value: T): MutableState<T> = remember { mutableStateOf(value) }

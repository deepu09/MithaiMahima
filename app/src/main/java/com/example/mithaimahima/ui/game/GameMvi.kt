package com.example.mithaimahima.ui.game

import com.example.mithaimahima.data.model.Character
import com.example.mithaimahima.data.model.Mithai
import com.example.mithaimahima.logic.GridPosition

data class GameState(
    val grid: List<List<Mithai>> = emptyList(),
    val score: Long = 0,
    val movesLeft: Int = 20,
    val divineGauge: Float = 0f, // 0.0 to 1.0
    val currentCharacter: Character? = null,
    val isGameOver: Boolean = false,
    val selectedPosition: GridPosition? = null,
    val levelId: Int = 1,
    val isAnimating: Boolean = false
)

sealed class GameIntent {
    data class SelectLevel(val levelId: Int) : GameIntent()
    data class TapTile(val position: GridPosition) : GameIntent()
    object ActivatePower : GameIntent()
    object RestartGame : GameIntent()
}

sealed class GameEffect {
    data class ShowMessage(val message: String) : GameEffect()
    object NavigateBack : GameEffect()
}

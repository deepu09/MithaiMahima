package com.example.mithaimahima.ui.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mithaimahima.data.local.GameDatabase
import com.example.mithaimahima.data.local.LevelProgress
import com.example.mithaimahima.data.model.CharacterRegistry
import com.example.mithaimahima.data.model.Mithai
import com.example.mithaimahima.logic.GameEngine
import com.example.mithaimahima.logic.GridPosition
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val db = GameDatabase.getDatabase(application)
    private val engine = GameEngine()

    private val _viewState = MutableStateFlow(GameState())
    val viewState: StateFlow<GameState> = _viewState.asStateFlow()

    private val _effect = Channel<GameEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun handleIntent(intent: GameIntent) {
        when (intent) {
            is GameIntent.SelectLevel -> initLevel(intent.levelId)
            is GameIntent.TapTile -> handleTap(intent.position)
            GameIntent.ActivatePower -> activatePower()
            GameIntent.RestartGame -> initLevel(_viewState.value.levelId)
        }
    }

    private fun initLevel(levelId: Int) {
        val character = CharacterRegistry.getById(levelId)
        _viewState.value = GameState(
            grid = engine.generateInitialGrid(),
            currentCharacter = character,
            levelId = levelId,
            movesLeft = 20 + (levelId * 2)
        )
    }

    private fun handleTap(position: GridPosition) {
        val currentSelected = _viewState.value.selectedPosition
        if (currentSelected == null) {
            _viewState.value = _viewState.value.copy(selectedPosition = position)
        } else {
            if (isAdjacent(currentSelected, position)) {
                swapAndProcess(currentSelected, position)
            }
            _viewState.value = _viewState.value.copy(selectedPosition = null)
        }
    }

    private fun isAdjacent(p1: GridPosition, p2: GridPosition): Boolean {
        return (abs(p1.row - p2.row) == 1 && p1.col == p2.col) ||
               (abs(p1.col - p2.col) == 1 && p1.row == p2.row)
    }

    private fun swapAndProcess(p1: GridPosition, p2: GridPosition) {
        viewModelScope.launch {
            _viewState.value = _viewState.value.copy(isAnimating = true)
            
            val (newGrid, matches) = engine.swapAndCheck(_viewState.value.grid, p1, p2)
            if (matches.isNotEmpty()) {
                _viewState.value = _viewState.value.copy(
                    grid = newGrid,
                    movesLeft = _viewState.value.movesLeft - 1
                )
                // Small delay to show the swap before clearing
                kotlinx.coroutines.delay(300)
                processMatches(newGrid, matches)
            } else {
                // If no match, we can still show a "failed swap" or just update the grid back
                // For now, let's allow the swap visually but it will be rejected by the engine logic 
                // in the next frame if we wanted to be strict.
                // The current engine.swapAndCheck returns original grid if no matches.
                // Let's force a brief swap animation anyway for feedback.
                val tempGrid = _viewState.value.grid.map { it.toMutableList() }
                val temp = tempGrid[p1.row][p1.col]
                tempGrid[p1.row][p1.col] = tempGrid[p2.row][p2.col]
                tempGrid[p2.row][p2.col] = temp
                
                _viewState.value = _viewState.value.copy(grid = tempGrid)
                kotlinx.coroutines.delay(200)
                _viewState.value = _viewState.value.copy(grid = newGrid) // Back to original
            }
            
            _viewState.value = _viewState.value.copy(isAnimating = false)
        }
    }

    private fun processMatches(grid: List<List<Mithai>>, matches: Set<GridPosition>) {
        val scoreGain = matches.size * 10L
        val gaugeGain = matches.size * 0.05f
        
        val refilledGrid = engine.applyGravityAndRefill(grid, matches)
        val furtherMatches = engine.findMatches(refilledGrid)

        _viewState.value = _viewState.value.copy(
            grid = refilledGrid,
            score = _viewState.value.score + scoreGain,
            divineGauge = (_viewState.value.divineGauge + gaugeGain).coerceAtMost(1.0f)
        )

        if (furtherMatches.isNotEmpty()) {
            processMatches(refilledGrid, furtherMatches)
        } else if (_viewState.value.movesLeft <= 0) {
            _viewState.value = _viewState.value.copy(isGameOver = true)
            saveProgress()
        }
    }

    private fun activatePower() {
        if (_viewState.value.divineGauge < 1.0f) return

        val character = _viewState.value.currentCharacter ?: return
        val grid = _viewState.value.grid
        
        val affected = when (character.id) {
            1 -> emptySet<GridPosition>() // Ganesha: Placeholder for blockers
            2 -> engine.activateHanumanPower(grid, GridPosition(engine.rows / 2, engine.cols / 2))
            4 -> engine.activateDurgaPower(grid, GridPosition(engine.rows / 2, engine.cols / 2))
            6 -> engine.activateShivaPower(grid)
            7 -> {
                _viewState.value = _viewState.value.copy(movesLeft = _viewState.value.movesLeft + 5)
                emptySet()
            }
            else -> emptySet()
        }

        if (affected.isNotEmpty()) {
            processMatches(grid, affected)
        }
        _viewState.value = _viewState.value.copy(divineGauge = 0f)
    }

    private fun saveProgress() {
        val score = _viewState.value.score
        val levelId = _viewState.value.levelId
        val stars = when {
            score > 2000 -> 3
            score > 1000 -> 2
            score > 500 -> 1
            else -> 0
        }
        viewModelScope.launch {
            db.levelProgressDao().insertProgress(
                LevelProgress(levelId, stars, score, true)
            )
            // Unlock next level
            if (levelId < 10) {
                db.levelProgressDao().insertProgress(
                    LevelProgress(levelId + 1, 0, 0, true)
                )
            }
        }
    }
}

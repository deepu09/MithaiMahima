package com.example.mithaimahima.logic

import com.example.mithaimahima.data.model.Mithai
import kotlin.random.Random

data class GridPosition(val row: Int, val col: Int)

class GameEngine(val rows: Int = 8, val cols: Int = 8) {

    fun generateInitialGrid(): List<List<Mithai>> {
        var grid: MutableList<MutableList<Mithai>>
        do {
            grid = MutableList(rows) {
                MutableList(cols) { Mithai.entries[Random.nextInt(Mithai.entries.size)] }
            }
        } while (findMatches(grid).isNotEmpty())
        return grid
    }

    fun findMatches(grid: List<List<Mithai>>): Set<GridPosition> {
        val matches = mutableSetOf<GridPosition>()

        // Horizontal matches
        for (r in 0 until rows) {
            var count = 1
            for (c in 1 until cols) {
                if (grid[r][c] == grid[r][c - 1]) {
                    count++
                } else {
                    if (count >= 3) {
                        for (i in 0 until count) matches.add(GridPosition(r, c - 1 - i))
                    }
                    count = 1
                }
            }
            if (count >= 3) {
                for (i in 0 until count) matches.add(GridPosition(r, cols - 1 - i))
            }
        }

        // Vertical matches
        for (c in 0 until cols) {
            var count = 1
            for (r in 1 until rows) {
                if (grid[r][c] == grid[r - 1][c]) {
                    count++
                } else {
                    if (count >= 3) {
                        for (i in 0 until count) matches.add(GridPosition(r - 1 - i, c))
                    }
                    count = 1
                }
            }
            if (count >= 3) {
                for (i in 0 until count) matches.add(GridPosition(rows - 1 - i, c))
            }
        }

        return matches
    }

    fun swapAndCheck(grid: List<List<Mithai>>, pos1: GridPosition, pos2: GridPosition): Pair<List<List<Mithai>>, Set<GridPosition>> {
        val newGrid = grid.map { it.toMutableList() }
        val temp = newGrid[pos1.row][pos1.col]
        newGrid[pos1.row][pos1.col] = newGrid[pos2.row][pos2.col]
        newGrid[pos2.row][pos2.col] = temp

        val matches = findMatches(newGrid)
        return if (matches.isNotEmpty()) {
            newGrid to matches
        } else {
            grid to emptySet()
        }
    }

    fun applyGravityAndRefill(grid: List<List<Mithai>>, matchedPositions: Set<GridPosition>): List<List<Mithai>> {
        val newGrid = grid.map { it.toMutableList() }
        
        // Remove matches
        for (pos in matchedPositions) {
            newGrid[pos.row][pos.col] = Mithai.BATASHA // Temporary placeholder, should use null-like if possible
        }

        // Apply gravity
        for (c in 0 until cols) {
            var emptyIndex = rows - 1
            for (r in rows - 1 downTo 0) {
                if (!matchedPositions.contains(GridPosition(r, c))) {
                    newGrid[emptyIndex][c] = newGrid[r][c]
                    if (emptyIndex != r) {
                        // Mark as empty if it moved
                    }
                    emptyIndex--
                }
            }
            // Refill
            for (r in emptyIndex downTo 0) {
                newGrid[r][c] = Mithai.entries[Random.nextInt(Mithai.entries.size)]
            }
        }
        return newGrid
    }

    // Power Implementations
    fun activateHanumanPower(grid: List<List<Mithai>>, center: GridPosition): Set<GridPosition> {
        val affected = mutableSetOf<GridPosition>()
        for (r in (center.row - 1)..(center.row + 1)) {
            for (c in (center.col - 1)..(center.col + 1)) {
                if (r in 0 until rows && c in 0 until cols) {
                    affected.add(GridPosition(r, c))
                }
            }
        }
        return affected
    }

    fun activateDurgaPower(grid: List<List<Mithai>>, center: GridPosition): Set<GridPosition> {
        val affected = mutableSetOf<GridPosition>()
        for (r in 0 until rows) affected.add(GridPosition(r, center.col))
        for (c in 0 until cols) affected.add(GridPosition(center.row, c))
        return affected
    }

    fun activateShivaPower(grid: List<List<Mithai>>): Set<GridPosition> {
        val randomColor = Mithai.entries[Random.nextInt(Mithai.entries.size)]
        val affected = mutableSetOf<GridPosition>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (grid[r][c] == randomColor) {
                    affected.add(GridPosition(r, c))
                }
            }
        }
        return affected
    }
}

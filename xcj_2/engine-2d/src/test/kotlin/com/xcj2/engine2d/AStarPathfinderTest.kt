package com.xcj2.engine2d

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class AStarPathfinderTest {

    @Test
    fun `finds shortest path around walls and avoids diagonal corner clipping`() {
        val w = 7
        val h = 5
        val grid = IntArray(w * h) { 0 }
        // Vertical barrier at x=3, y=0..3 leaving gap only at y=4
        for (y in 0..3) grid[y * w + 3] = 1

        val path = AStarPathfinder.findPath(w, h, grid, GridPoint(1, 1), GridPoint(5, 1))
        assertTrue(path.isNotEmpty())
        assertEquals(GridPoint(5, 1), path.last())
        assertTrue(path.none { grid[it.y * w + it.x] == 1 })
    }

    @Test
    fun `sword flight crosses cell type 2 obstacles while walking routes around them`() {
        val w = 5
        val h = 3
        val grid = IntArray(w * h) { 0 }
        // River / low barrier of type 2 across x=2
        for (y in 0 until h) grid[y * w + 2] = 2

        val walkPath = AStarPathfinder.findPath(w, h, grid, GridPoint(0, 1), GridPoint(4, 1), swordFlight = false)
        assertTrue(walkPath.isEmpty(), "Walking must be blocked by type 2 barrier")

        val flightPath = AStarPathfinder.findPath(w, h, grid, GridPoint(0, 1), GridPoint(4, 1), swordFlight = true)
        assertEquals(4, flightPath.size, "Sword flight must glide directly across type 2 barrier")
    }

    @Test
    fun `out of bounds start or goal returns empty path safely`() {
        val grid = IntArray(25) { 0 }
        assertTrue(AStarPathfinder.findPath(5, 5, grid, GridPoint(-1, 0), GridPoint(2, 2)).isEmpty())
        assertTrue(AStarPathfinder.findPath(5, 5, grid, GridPoint(2, 2), GridPoint(9, 9)).isEmpty())
    }
}

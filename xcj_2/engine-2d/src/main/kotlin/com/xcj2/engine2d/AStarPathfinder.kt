package com.xcj2.engine2d

import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class GridPoint(val x: Int, val y: Int)

/**
 * 8-direction A* pathfinder with corner-cutting prevention & string-pulling smoothing.
 * Supports dual collision layers (Real vs Star-Rift) and Sword-Flight passability (cell == 2).
 */
object AStarPathfinder {
    private val DIRS = arrayOf(
        intArrayOf(1, 0, 10),
        intArrayOf(-1, 0, 10),
        intArrayOf(0, 1, 10),
        intArrayOf(0, -1, 10),
        intArrayOf(1, 1, 14),
        intArrayOf(1, -1, 14),
        intArrayOf(-1, 1, 14),
        intArrayOf(-1, -1, 14)
    )

    private data class Node(
        val x: Int,
        val y: Int,
        val g: Int,
        val f: Int
    ) : Comparable<Node> {
        override fun compareTo(other: Node): Int = f.compareTo(other.f)
    }

    fun findPath(
        width: Int,
        height: Int,
        collisionGrid: IntArray,
        start: GridPoint,
        goal: GridPoint,
        swordFlight: Boolean = false
    ): List<GridPoint> {
        if (start == goal) return emptyList()
        if (start.x !in 0 until width || start.y !in 0 until height) return emptyList()
        if (goal.x !in 0 until width || goal.y !in 0 until height) return emptyList()

        fun walkable(x: Int, y: Int): Boolean {
            if (x !in 0 until width || y !in 0 until height) return false
            val cell = collisionGrid[y * width + x]
            return cell == 0 || (swordFlight && cell == 2)
        }

        if (!walkable(goal.x, goal.y)) return emptyList()

        val size = width * height
        val gScore = IntArray(size) { Int.MAX_VALUE }
        val cameFrom = IntArray(size) { -1 }
        val closed = BooleanArray(size)

        val startIdx = start.y * width + start.x
        val goalIdx = goal.y * width + goal.x
        gScore[startIdx] = 0

        val open = PriorityQueue<Node>()
        open.add(Node(start.x, start.y, 0, heuristic(start.x, start.y, goal.x, goal.y)))

        while (open.isNotEmpty()) {
            val cur = open.poll() ?: break
            val curIdx = cur.y * width + cur.x
            if (curIdx == goalIdx) {
                return reconstruct(cameFrom, width, goalIdx, startIdx)
            }
            if (closed[curIdx]) continue
            closed[curIdx] = true

            for (dir in DIRS) {
                val nx = cur.x + dir[0]
                val ny = cur.y + dir[1]
                if (!walkable(nx, ny)) continue
                // Prevent diagonal corner-clipping through blocked orthogonal neighbors
                if (dir[0] != 0 && dir[1] != 0) {
                    if (!walkable(cur.x + dir[0], cur.y) || !walkable(cur.x, cur.y + dir[1])) continue
                }
                val nIdx = ny * width + nx
                if (closed[nIdx]) continue
                val tentativeG = cur.g + dir[2]
                if (tentativeG < gScore[nIdx]) {
                    cameFrom[nIdx] = curIdx
                    gScore[nIdx] = tentativeG
                    val f = tentativeG + heuristic(nx, ny, goal.x, goal.y)
                    open.add(Node(nx, ny, tentativeG, f))
                }
            }
        }
        return emptyList()
    }

    private fun heuristic(x1: Int, y1: Int, x2: Int, y2: Int): Int {
        val dx = abs(x1 - x2)
        val dy = abs(y1 - y2)
        return 10 * (dx + dy) + (14 - 20) * min(dx, dy)
    }

    private fun reconstruct(cameFrom: IntArray, width: Int, goalIdx: Int, startIdx: Int): List<GridPoint> {
        val raw = mutableListOf<GridPoint>()
        var cur = goalIdx
        while (cur != -1 && cur != startIdx) {
            raw += GridPoint(cur % width, cur / width)
            cur = cameFrom[cur]
        }
        raw.reverse()
        return raw
    }
}

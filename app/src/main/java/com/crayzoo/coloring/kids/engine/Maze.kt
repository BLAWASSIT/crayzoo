package com.crayzoo.coloring.kids.engine

import kotlin.random.Random

/**
 * A grid maze made with a randomized depth-first search, so every cell is reachable
 * and there is exactly one path between any two cells. Start is top-left, goal bottom-right.
 */
class Maze(val cols: Int, val rows: Int, rnd: Random) {
    /** Walls per cell: bit 0 = north, 1 = east, 2 = south, 3 = west. */
    private val walls = IntArray(cols * rows) { 0b1111 }

    init {
        val seen = BooleanArray(cols * rows)
        val stack = ArrayDeque<Int>()
        stack.addLast(0); seen[0] = true
        while (stack.isNotEmpty()) {
            val cur = stack.last()
            val cx = cur % cols; val cy = cur / cols
            val next = DIRS.indices.filter { d ->
                val nx = cx + DX[d]; val ny = cy + DY[d]
                nx in 0 until cols && ny in 0 until rows && !seen[ny * cols + nx]
            }
            if (next.isEmpty()) { stack.removeLast(); continue }
            val d = next[rnd.nextInt(next.size)]
            val n = (cy + DY[d]) * cols + (cx + DX[d])
            walls[cur] = walls[cur] and (1 shl d).inv()
            walls[n] = walls[n] and (1 shl OPP[d]).inv()
            seen[n] = true
            stack.addLast(n)
        }
    }

    fun wall(x: Int, y: Int, dir: Int): Boolean = walls[y * cols + x] and (1 shl dir) != 0

    /** True if one step from (x, y) in [dir] is open. */
    fun canMove(x: Int, y: Int, dir: Int): Boolean {
        val nx = x + DX[dir]; val ny = y + DY[dir]
        return nx in 0 until cols && ny in 0 until rows && !wall(x, y, dir)
    }

    val goalX get() = cols - 1
    val goalY get() = rows - 1

    /** Shortest path from start to goal as cell indices (used by tests and the hint). */
    fun solve(): List<Int> {
        val prev = IntArray(cols * rows) { -1 }
        val q = ArrayDeque<Int>(); q.add(0); prev[0] = 0
        while (q.isNotEmpty()) {
            val c = q.removeFirst()
            val x = c % cols; val y = c / cols
            for (d in DIRS.indices) if (canMove(x, y, d)) {
                val n = (y + DY[d]) * cols + (x + DX[d])
                if (prev[n] == -1) { prev[n] = c; q.add(n) }
            }
        }
        val goal = goalY * cols + goalX
        if (prev[goal] == -1) return emptyList()
        val path = ArrayList<Int>()
        var c = goal
        while (c != 0) { path += c; c = prev[c] }
        path += 0
        return path.reversed()
    }

    companion object {
        val DIRS = intArrayOf(0, 1, 2, 3)
        val DX = intArrayOf(0, 1, 0, -1)
        val DY = intArrayOf(-1, 0, 1, 0)
        val OPP = intArrayOf(2, 3, 0, 1)
    }
}

package com.crayzoo.coloring.kids.games

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import com.crayzoo.coloring.kids.R
import com.crayzoo.coloring.kids.Sound
import com.crayzoo.coloring.kids.Ui
import com.crayzoo.coloring.kids.art.Art
import com.crayzoo.coloring.kids.engine.Maze

/** Slide a finger to walk Leo through the maze to the cake. */
class MazeView(host: Host) : GameView(host) {
    private lateinit var maze: Maze
    private var px = 0
    private var py = 0
    private val trail = ArrayList<Pair<Int, Int>>()
    private val board = RectF()
    private var cell = 0f
    private val wall = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; color = Ui.WHITE }
    private val path = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND; color = 0xAAFFC93C.toInt() }

    init { restart() }

    override fun restart() {
        val level = host.prefs.level(host.def.id)
        val (c, r) = listOf(5 to 4, 7 to 5, 9 to 6)[level]
        maze = Maze(c, r, rnd)
        px = 0; py = 0
        trail.clear(); trail += 0 to 0
        layoutGame()
        ask(str(R.string.ask_maze))
    }

    override fun layoutGame() {
        if (!::maze.isInitialized || area.width() <= 0f) return
        cell = minOf(area.width() * 0.9f / maze.cols, area.height() / maze.rows)
        val w = cell * maze.cols; val h = cell * maze.rows
        board.set(area.centerX() - w / 2, area.top + (area.height() - h) / 2, area.centerX() + w / 2, area.top + (area.height() - h) / 2 + h)
    }

    override fun drawGame(c: Canvas) {
        Ui.candy(c, RectF(board).apply { inset(-cell * 0.15f, -cell * 0.15f) }, 0xFF4CC38A.toInt(), cell * 0.3f)
        path.strokeWidth = cell * 0.3f
        val p = android.graphics.Path()
        trail.forEachIndexed { i, (x, y) -> val cx = board.left + (x + 0.5f) * cell; val cy = board.top + (y + 0.5f) * cell; if (i == 0) p.moveTo(cx, cy) else p.lineTo(cx, cy) }
        c.drawPath(p, path)
        wall.strokeWidth = cell * 0.12f
        for (y in 0 until maze.rows) for (x in 0 until maze.cols) {
            val l = board.left + x * cell; val t = board.top + y * cell
            if (maze.wall(x, y, 0)) c.drawLine(l, t, l + cell, t, wall)
            if (maze.wall(x, y, 3)) c.drawLine(l, t, l, t + cell, wall)
            if (x == maze.cols - 1 && maze.wall(x, y, 1)) c.drawLine(l + cell, t, l + cell, t + cell, wall)
            if (y == maze.rows - 1 && maze.wall(x, y, 2)) c.drawLine(l, t + cell, l + cell, t + cell, wall)
        }
        fun box(x: Int, y: Int, s: Float) = RectF(board.left + (x + 0.5f - s / 2) * cell, board.top + (y + 0.5f - s / 2) * cell, board.left + (x + 0.5f + s / 2) * cell, board.top + (y + 0.5f + s / 2) * cell)
        Art.cupcake.draw(c, box(maze.goalX, maze.goalY, 0.8f))
        Art.lion.draw(c, box(px, py, 0.85f))
    }

    override fun touchGame(e: MotionEvent): Boolean {
        if (e.actionMasked != MotionEvent.ACTION_DOWN && e.actionMasked != MotionEvent.ACTION_MOVE) return false
        val tx = ((e.x - board.left) / cell).toInt(); val ty = ((e.y - board.top) / cell).toInt()
        if (tx !in 0 until maze.cols || ty !in 0 until maze.rows) return false
        var moved = false
        // Step toward the finger while the way is open, one cell at a time.
        repeat(maze.cols + maze.rows) {
            val dir = when {
                tx > px && maze.canMove(px, py, 1) -> 1
                tx < px && maze.canMove(px, py, 3) -> 3
                ty > py && maze.canMove(px, py, 2) -> 2
                ty < py && maze.canMove(px, py, 0) -> 0
                else -> -1
            }
            if (dir < 0) return@repeat
            px += Maze.DX[dir]; py += Maze.DY[dir]
            // Walking back erases the trail.
            if (trail.size >= 2 && trail[trail.size - 2] == (px to py)) trail.removeAt(trail.size - 1) else trail += px to py
            moved = true
        }
        if (moved) {
            host.sound.play(Sound.Fx.TAP)
            if (px == maze.goalX && py == maze.goalY) { host.sound.play(Sound.Fx.GOOD); postDelayed({ win() }, 300) }
        }
        return moved
    }
}

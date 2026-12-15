package com.crayzoo.coloring.kids.engine

/**
 * Color-by-number pixel pictures. Each row is a string: '.' is background (already white),
 * digits 1..6 are the palette color the child must use.
 */
data class PixelPicture(val name: String, val rows: List<String>, val palette: List<KidColor>) {
    val cols get() = rows[0].length
    fun cell(x: Int, y: Int): Int = rows[y][x].let { if (it == '.') 0 else it - '0' }
    val cellsToFill get() = rows.sumOf { r -> r.count { it != '.' } }

    init {
        require(rows.all { it.length == cols })
        require(rows.all { r -> r.all { it == '.' || (it - '0') in 1..palette.size } })
    }
}

/** A pixel board in play: a cell fills only with its own color. */
class PixelBoard(val picture: PixelPicture) {
    private val filled = Array(picture.rows.size) { BooleanArray(picture.cols) }
    var count = 0
        private set

    fun isFilled(x: Int, y: Int) = filled[y][x]

    /** Paints cell (x, y) with palette number [color]. Returns true if it was right and new. */
    fun paint(x: Int, y: Int, color: Int): Boolean {
        val want = picture.cell(x, y)
        if (want == 0 || filled[y][x] || want != color) return false
        filled[y][x] = true
        count++
        return true
    }

    val done get() = count == picture.cellsToFill
}

object PixelPictures {
    val all = listOf(
        PixelPicture(
            "heart",
            listOf(
                "..........",
                ".111..111.",
                "1221111111",
                "1211111111",
                "1111111111",
                ".11111111.",
                "..111111..",
                "...1111...",
                "....11....",
                "..........",
            ),
            listOf(KidColor.RED, KidColor.PINK),
        ),
        PixelPicture(
            "mushroom",
            listOf(
                "...1111...",
                "..121111..",
                ".11111211.",
                "1121111111",
                "1111112111",
                "..333333..",
                "..343343..",
                "..333333..",
                "..333333..",
                "...3333...",
            ),
            listOf(KidColor.RED, KidColor.YELLOW, KidColor.ORANGE, KidColor.BROWN),
        ),
        PixelPicture(
            "fish",
            listOf(
                "..........",
                "...111....",
                ".1111111..",
                "11211111.3",
                "1111111133",
                "1111111133",
                ".11111111.",
                ".1111111..",
                "...111....",
                "..........",
            ),
            listOf(KidColor.ORANGE, KidColor.BLUE, KidColor.YELLOW),
        ),
        PixelPicture(
            "tree",
            listOf(
                "....11....",
                "...1111...",
                "..111121..",
                ".11211111.",
                "..111111..",
                ".11111211.",
                "1111111111",
                "....33....",
                "....33....",
                "...4444...",
            ),
            listOf(KidColor.GREEN, KidColor.RED, KidColor.BROWN, KidColor.YELLOW),
        ),
    )
}

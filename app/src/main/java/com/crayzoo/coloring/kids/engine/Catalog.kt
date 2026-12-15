package com.crayzoo.coloring.kids.engine

/** The kind of game an activity runs; each kind has one engine and one screen. */
enum class Kind { COLORING, COLOR_BY_NUMBER, PIXEL_ART, DRAW, TRACE, DOTS, QUIZ, BALLOONS, MEMORY, MUSIC, JIGSAW, MAZE, SCENE }

/** Grid sections. The tile background color comes from the category. */
enum class Category { COLORING, DRAWING, NUMBERS, LETTERS, PUZZLES, MUSIC, PLAY }

/**
 * One tile on the home grid.
 * [variant] picks the content inside its [kind], e.g. which picture to color or which quiz to ask.
 */
data class ActivityDef(val id: String, val kind: Kind, val category: Category, val variant: String)

object Catalog {
    private fun a(id: String, kind: Kind, cat: Category, variant: String = id) = ActivityDef(id, kind, cat, variant)

    /**
     * Every activity, in grid order (column by column, 3 rows). The order mixes categories
     * so the 20 tiles open from the start already show every kind of play.
     */
    val all: List<ActivityDef> = listOf(
        a("color_lion", Kind.COLORING, Category.COLORING, "lion"),
        a("count", Kind.QUIZ, Category.NUMBERS),
        a("piano", Kind.MUSIC, Category.MUSIC),
        a("draw_free", Kind.DRAW, Category.DRAWING, "free"),
        a("find_letter", Kind.QUIZ, Category.LETTERS),
        a("balloon_colors", Kind.BALLOONS, Category.PLAY, "colors"),
        a("color_car", Kind.COLORING, Category.COLORING, "car"),
        a("memory", Kind.MEMORY, Category.PUZZLES),
        a("trace_123", Kind.TRACE, Category.NUMBERS, "numbers"),
        a("aquarium", Kind.SCENE, Category.PLAY, "aquarium"),
        a("color_fish", Kind.COLORING, Category.COLORING, "fish"),
        a("shapes", Kind.QUIZ, Category.PUZZLES),
        a("draw_glow", Kind.DRAW, Category.DRAWING, "glow"),
        a("trace_abc", Kind.TRACE, Category.LETTERS, "letters"),
        a("drums", Kind.MUSIC, Category.MUSIC),
        a("color_house", Kind.COLORING, Category.COLORING, "house"),
        a("jigsaw", Kind.JIGSAW, Category.PUZZLES),
        a("colors", Kind.QUIZ, Category.PLAY),
        a("dots", Kind.DOTS, Category.NUMBERS),
        a("pixel_art", Kind.PIXEL_ART, Category.COLORING),
        // Unlocked by playing.
        a("cake", Kind.SCENE, Category.PLAY, "cake"),
        a("sums", Kind.QUIZ, Category.NUMBERS),
        a("color_rocket", Kind.COLORING, Category.COLORING, "rocket"),
        a("maze", Kind.MAZE, Category.PUZZLES),
        a("first_letter", Kind.QUIZ, Category.LETTERS),
        a("xylophone", Kind.MUSIC, Category.MUSIC),
        a("color_butterfly", Kind.COLORING, Category.COLORING, "butterfly"),
        a("compare", Kind.QUIZ, Category.NUMBERS),
        a("draw_mirror", Kind.DRAW, Category.DRAWING, "mirror"),
        a("balloon_numbers", Kind.BALLOONS, Category.NUMBERS, "numbers"),
        a("color_cupcake", Kind.COLORING, Category.COLORING, "cupcake"),
        a("odd_one_out", Kind.QUIZ, Category.PUZZLES),
        a("trace_shapes", Kind.TRACE, Category.DRAWING, "shapes"),
        a("dressup", Kind.SCENE, Category.PLAY, "dressup"),
        a("color_by_number", Kind.COLOR_BY_NUMBER, Category.COLORING, "house"),
        a("pattern", Kind.QUIZ, Category.PUZZLES),
        a("next_number", Kind.QUIZ, Category.NUMBERS),
        a("color_flower", Kind.COLORING, Category.COLORING, "flower"),
        a("sizes", Kind.QUIZ, Category.PUZZLES),
        a("color_mandala", Kind.COLORING, Category.COLORING, "mandala"),
    )

    const val OPEN_AT_START = 20

    fun byId(id: String): ActivityDef? = all.firstOrNull { it.id == id }
}

/** Which tiles are open: the first [Catalog.OPEN_AT_START], plus one more per finished activity and any gifts. */
object Unlocks {
    fun openCount(completions: Int, gifted: Int): Int =
        (Catalog.OPEN_AT_START + completions + gifted).coerceAtMost(Catalog.all.size)

    fun isOpen(index: Int, completions: Int, gifted: Int): Boolean = index < openCount(completions, gifted)
}

/**
 * Interstitial pacing, kept strict for a kids app: never on launch, never before the child
 * has finished [FIRST_AFTER] activities, and at most once every [MIN_GAP_MS].
 */
object AdPacing {
    const val FIRST_AFTER = 2
    const val MIN_GAP_MS = 180_000L

    fun interstitialDue(adsRemoved: Boolean, completions: Int, nowMs: Long, lastAdMs: Long, sessionStartMs: Long): Boolean {
        if (adsRemoved) return false
        if (completions < FIRST_AFTER) return false
        val since = maxOf(lastAdMs, sessionStartMs)
        return nowMs - since >= MIN_GAP_MS
    }
}

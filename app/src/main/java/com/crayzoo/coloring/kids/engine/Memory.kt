package com.crayzoo.coloring.kids.engine

import kotlin.random.Random

/** The pairs game: flip two cards; a match stays face up, a miss flips back. */
class Memory(pairs: Int, rnd: Random) {
    val cards: List<Thing> = Thing.entries.shuffled(rnd).take(pairs).flatMap { listOf(it, it) }.shuffled(rnd)
    val matched = BooleanArray(cards.size)
    var first: Int? = null
        private set
    var moves = 0
        private set

    enum class Result { FIRST, MATCH, MISS, IGNORED }

    fun faceUp(i: Int) = matched[i] || first == i

    /** Flips card [i]. On MISS the caller shows both cards briefly, then calls [hideMiss]. */
    fun flip(i: Int): Result {
        if (matched[i] || first == i) return Result.IGNORED
        val f = first
        if (f == null) { first = i; return Result.FIRST }
        moves++
        first = null
        return if (cards[f] == cards[i]) { matched[f] = true; matched[i] = true; Result.MATCH } else Result.MISS
    }

    val done get() = matched.all { it }
}

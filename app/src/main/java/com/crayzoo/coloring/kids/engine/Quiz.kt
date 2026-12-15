package com.crayzoo.coloring.kids.engine

import kotlin.random.Random

/** Something drawn on screen: as a choice to tap, or in the picture above the choices. */
sealed class Visual {
    data class Num(val n: Int) : Visual()
    data class Letter(val c: Char) : Visual()
    data class Group(val thing: Thing, val count: Int) : Visual()
    /** [slot] only tells apart repeated items in one row (odd one out). */
    data class Item(val thing: Thing, val scale: Float = 1f, val slot: Int = 0) : Visual()
    data class Shape(val shape: ShapeKind, val color: KidColor) : Visual()
    data class Balloon(val color: KidColor) : Visual()
    /** A plus or question-mark sign inside a picture row. */
    data class Sign(val text: String) : Visual()
}

/** What the question asks; the app turns it into localized text and speech. */
enum class Ask { HOW_MANY, WHICH_MORE, HOW_MUCH, FIND_LETTER, FIRST_LETTER, ODD_ONE, WHAT_NEXT, BIGGEST, FIND_SHAPE, FIND_COLOR, AFTER_NUMBER }

data class Question(
    val ask: Ask,
    /** Picture shown above the choices (may be empty). */
    val picture: List<Visual>,
    val choices: List<Visual>,
    val answer: Int,
    /** Subject of the question, used in the prompt (e.g. the thing to count). */
    val thing: Thing? = null,
    val letter: Char? = null,
    val shape: ShapeKind? = null,
    val color: KidColor? = null,
) {
    init {
        require(answer in choices.indices)
        require(choices.distinct().size == choices.size) { "choices must differ: $choices" }
    }
}

/**
 * Makes questions for the quiz activities. [level] 0..2 grows the numbers and the
 * number of choices as the child plays more.
 */
class QuizMaker(private val rnd: Random, private val lang: Lang) {

    fun make(variant: String, level: Int): Question = when (variant) {
        "count" -> count(level)
        "compare" -> compare(level)
        "sums" -> sums(level)
        "find_letter" -> findLetter(level)
        "first_letter" -> firstLetter(level)
        "odd_one_out" -> oddOne(level)
        "pattern" -> pattern(level)
        "sizes" -> sizes(level)
        "shapes" -> shapes(level)
        "colors" -> colors(level)
        "next_number" -> nextNumber(level)
        else -> error("unknown quiz $variant")
    }

    /** A round of [n] questions without the same question twice in a row. */
    fun round(variant: String, level: Int, n: Int = 5): List<Question> {
        val out = ArrayList<Question>()
        while (out.size < n) {
            val q = make(variant, level)
            if (out.lastOrNull() != q) out += q
        }
        return out
    }

    private val countable = listOf(Thing.APPLE, Thing.STAR, Thing.FISH, Thing.BALL, Thing.DUCK, Thing.HEART, Thing.FLOWER, Thing.CAR)
    private fun choiceCount(level: Int) = if (level == 0) 3 else 4

    private fun numberChoices(answer: Int, min: Int, max: Int, k: Int): Pair<List<Visual>, Int> {
        val set = linkedSetOf(answer)
        val near = (answer - 2..answer + 2).filter { it in min..max && it != answer }.shuffled(rnd)
        for (n in near) if (set.size < k) set += n
        while (set.size < k) set += rnd.nextInt(min, max + 1)
        val list = set.toList().shuffled(rnd)
        return list.map { Visual.Num(it) } to list.indexOf(answer)
    }

    private fun count(level: Int): Question {
        val max = listOf(5, 8, 10)[level]
        val n = rnd.nextInt(1, max + 1)
        val thing = countable.random(rnd)
        val (choices, ans) = numberChoices(n, 1, max, choiceCount(level))
        return Question(Ask.HOW_MANY, listOf(Visual.Group(thing, n)), choices, ans, thing = thing)
    }

    private fun compare(level: Int): Question {
        val max = listOf(5, 8, 10)[level]
        val thing = countable.random(rnd)
        var a: Int; var b: Int
        do { a = rnd.nextInt(1, max + 1); b = rnd.nextInt(1, max + 1) } while (a == b)
        val choices = listOf(Visual.Group(thing, a), Visual.Group(thing, b))
        return Question(Ask.WHICH_MORE, emptyList(), choices, if (a > b) 0 else 1, thing = thing)
    }

    private fun sums(level: Int): Question {
        val maxSum = listOf(5, 8, 10)[level]
        val a = rnd.nextInt(1, maxSum)
        val b = rnd.nextInt(1, maxSum - a + 1)
        val thing = listOf(Thing.APPLE, Thing.STAR, Thing.BALL, Thing.HEART).random(rnd)
        val (choices, ans) = numberChoices(a + b, 1, maxSum + 2, choiceCount(level))
        val pic = listOf(Visual.Group(thing, a), Visual.Sign("+"), Visual.Group(thing, b))
        return Question(Ask.HOW_MUCH, pic, choices, ans, thing = thing)
    }

    private val alphabet = ('A'..'Z').toList()

    private fun letterChoices(answer: Char, k: Int): Pair<List<Visual>, Int> {
        val others = alphabet.filter { it != answer }.shuffled(rnd).take(k - 1)
        val list = (others + answer).shuffled(rnd)
        return list.map { Visual.Letter(it) } to list.indexOf(answer)
    }

    private fun findLetter(level: Int): Question {
        val pool = if (level == 0) alphabet.take(8) else alphabet
        val target = pool.random(rnd)
        val (choices, ans) = letterChoices(target, choiceCount(level))
        return Question(Ask.FIND_LETTER, emptyList(), choices, ans, letter = target)
    }

    private fun firstLetter(level: Int): Question {
        val thing = Thing.entries.random(rnd)
        val target = thing.firstLetter(lang)
        val (choices, ans) = letterChoices(target, choiceCount(level))
        return Question(Ask.FIRST_LETTER, listOf(Visual.Item(thing)), choices, ans, thing = thing)
    }

    private fun oddOne(level: Int): Question {
        val k = choiceCount(level)
        val (same, odd) = Thing.entries.shuffled(rnd).take(2)
        val oddAt = rnd.nextInt(k)
        val items = (0 until k).map { i -> Visual.Item(if (i == oddAt) odd else same, slot = i) }
        return Question(Ask.ODD_ONE, emptyList(), items, oddAt)
    }

    private fun pattern(level: Int): Question {
        val colors = KidColor.entries.shuffled(rnd)
        val unit = if (level == 0) listOf(colors[0], colors[1]) else listOf(colors[0], colors[1], colors[2])
        val shown = if (level == 0) 5 else 5 + unit.size - 2
        val seq = (0 until shown).map { unit[it % unit.size] }
        val next = unit[shown % unit.size]
        val picture = seq.map { Visual.Balloon(it) } + Visual.Sign("?")
        // The unit's colors come first, so the right answer is always among the options.
        val options = (unit + colors.drop(unit.size)).take(choiceCount(level)).shuffled(rnd)
        return Question(Ask.WHAT_NEXT, picture, options.map { Visual.Balloon(it) }, options.indexOf(next))
    }

    private fun sizes(level: Int): Question {
        val thing = countable.random(rnd)
        val k = choiceCount(level)
        val scales = listOf(1f, 0.8f, 0.62f, 0.45f).take(k).shuffled(rnd)
        return Question(Ask.BIGGEST, emptyList(), scales.map { Visual.Item(thing, it) }, scales.indexOf(1f), thing = thing)
    }

    private fun shapes(level: Int): Question {
        val k = choiceCount(level)
        val kinds = ShapeKind.entries.shuffled(rnd).take(k)
        val target = kinds.random(rnd)
        val colors = KidColor.entries.shuffled(rnd)
        val choices = kinds.mapIndexed { i, s -> Visual.Shape(s, colors[i]) }
        return Question(Ask.FIND_SHAPE, emptyList(), choices, kinds.indexOf(target), shape = target)
    }

    private fun colors(level: Int): Question {
        val k = choiceCount(level)
        val cs = KidColor.entries.shuffled(rnd).take(k)
        val target = cs.random(rnd)
        return Question(Ask.FIND_COLOR, emptyList(), cs.map { Visual.Balloon(it) }, cs.indexOf(target), color = target)
    }

    private fun nextNumber(level: Int): Question {
        val max = listOf(5, 9, 19)[level]
        val n = rnd.nextInt(1, max)
        val (choices, ans) = numberChoices(n + 1, 1, max + 1, choiceCount(level))
        return Question(Ask.AFTER_NUMBER, listOf(Visual.Num(n), Visual.Sign("?")), choices, ans)
    }
}

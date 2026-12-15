package com.crayzoo.coloring.kids.art

import android.graphics.Path
import com.crayzoo.coloring.kids.engine.Thing
import com.crayzoo.coloring.kids.art.Shapes.circle
import com.crayzoo.coloring.kids.art.Shapes.intersect
import com.crayzoo.coloring.kids.art.Shapes.minus
import com.crayzoo.coloring.kids.art.Shapes.rect
import com.crayzoo.coloring.kids.art.Shapes.union
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Crayzoo's original drawings. Every picture is made of plain shapes in a 100 x 100 box. */
object Art {

    // Leo the lion, the Crayzoo host.
    val lion: Pic by lazy {
        pic {
            val mane = union(*Array(12) { i ->
                val a = i * PI / 6
                circle(50f + 30f * cos(a).toFloat(), 52f + 30f * sin(a).toFloat(), 13f)
            }, circle(50f, 52f, 32f))
            part(mane, 0xFFF3902B)
            circle(31f, 30f, 8f, 0xFFFFD166)
            circle(69f, 30f, 8f, 0xFFFFD166)
            circle(50f, 54f, 25f, 0xFFFFD166)
            oval(38f, 57f, 62f, 76f, 0xFFFFF1C9)
            poly(0xFF8B4A2B, 45f, 58f, 55f, 58f, 50f, 64f)
            dot(41f, 48f, 3.2f); dot(59f, 48f, 3.2f)
            line(50f, 64f, 50f, 68f)
            smile(43f, 50f, 68f, 1.5f); smile(50f, 57f, 68f, 1.5f)
        }
    }

    fun car(body: Long = 0xFFEF476F): Pic = pic {
        poly(0xFFF78C6B, 26f, 50f, 36f, 30f, 66f, 30f, 78f, 50f)
        rect(8f, 46f, 92f, 74f, body, 10f)
        poly(0xFFA8DADC, 33f, 46f, 40f, 34f, 49f, 34f, 49f, 46f)
        poly(0xFFA8DADC, 54f, 46f, 54f, 34f, 63f, 34f, 71f, 46f)
        circle(28f, 75f, 11f, 0xFF3D405B)
        circle(72f, 75f, 11f, 0xFF3D405B)
        circle(28f, 75f, 4.5f, 0xFFCED4DA)
        circle(72f, 75f, 4.5f, 0xFFCED4DA)
        circle(87f, 56f, 3.5f, 0xFFFFD166)
        line(52f, 50f, 52f, 68f)
    }

    fun fish(body: Long = 0xFFFF9F1C, fins: Long = 0xFFFFBF69, stripes: Long = 0xFFFFF3E0): Pic = pic {
        poly(fins, 22f, 50f, 4f, 30f, 4f, 70f)
        poly(fins, 40f, 31f, 52f, 14f, 64f, 31f)
        val bodyPath = Path().apply { addOval(android.graphics.RectF(16f, 26f, 86f, 74f), Path.Direction.CW) }
        part(bodyPath, body)
        part(intersect(bodyPath, rect(36f, 20f, 43f, 80f)), stripes)
        part(intersect(bodyPath, rect(52f, 20f, 59f, 80f)), stripes)
        circle(72f, 45f, 5.5f, 0xFFFFFFFF)
        dot(73f, 45f, 2.6f)
        smile(78f, 83f, 56f, 1.2f)
    }

    val house: Pic by lazy {
        pic {
            rect(0f, 84f, 100f, 100f, 0xFF90BE6D)
            circle(86f, 15f, 9f, 0xFFFFD166)
            part(Shapes.cloud(22f, 14f, 1f), 0xFFFFFFFF)
            rect(64f, 22f, 74f, 42f, 0xFFB5651D)
            poly(0xFFE63946, 12f, 48f, 50f, 20f, 88f, 48f)
            rect(20f, 48f, 80f, 86f, 0xFFFFE8A3)
            rect(43f, 62f, 57f, 86f, 0xFF8D5A3B, 3f)
            rect(26f, 56f, 38f, 68f, 0xFFA8DADC)
            rect(62f, 56f, 74f, 68f, 0xFFA8DADC)
            dot(54f, 75f, 1.4f)
            line(32f, 56f, 32f, 68f); line(26f, 62f, 38f, 62f)
            line(68f, 56f, 68f, 68f); line(62f, 62f, 74f, 62f)
        }
    }

    val rocket: Pic by lazy {
        pic {
            poly(0xFFFF9F1C, 41f, 80f, 50f, 98f, 59f, 80f)
            poly(0xFFEF476F, 36f, 60f, 22f, 84f, 38f, 79f)
            poly(0xFFEF476F, 64f, 60f, 78f, 84f, 62f, 79f)
            val body = Path().apply {
                moveTo(50f, 6f); cubicTo(66f, 20f, 66f, 42f, 63f, 80f); lineTo(37f, 80f); cubicTo(34f, 42f, 34f, 20f, 50f, 6f); close()
            }
            part(body, 0xFFE9ECEF)
            part(intersect(body, rect(0f, 0f, 100f, 24f)), 0xFFEF476F)
            part(intersect(body, rect(0f, 66f, 100f, 72f)), 0xFF4CC9F0)
            circle(50f, 42f, 9f, 0xFF4CC9F0)
            part(Shapes.star(14f, 20f, 7f, 3f), 0xFFFFD166)
            part(Shapes.star(86f, 32f, 6f, 2.6f), 0xFFFFD166)
            part(Shapes.star(84f, 70f, 5f, 2.2f), 0xFFFFD166)
        }
    }

    val butterfly: Pic by lazy {
        pic {
            rotOval(31f, 37f, 19f, 23f, -25f, 0xFFC77DFF)
            rotOval(69f, 37f, 19f, 23f, 25f, 0xFFC77DFF)
            rotOval(36f, 67f, 13f, 15f, 20f, 0xFFFF8FAB)
            rotOval(64f, 67f, 13f, 15f, -20f, 0xFFFF8FAB)
            circle(29f, 35f, 7f, 0xFFFFD166)
            circle(71f, 35f, 7f, 0xFFFFD166)
            circle(36f, 69f, 4.5f, 0xFF4CC9F0)
            circle(64f, 69f, 4.5f, 0xFF4CC9F0)
            oval(45f, 26f, 55f, 82f, 0xFF6D4C41)
            line(48f, 28f, 41f, 13f); line(52f, 28f, 59f, 13f)
            dot(41f, 13f, 2.2f); dot(59f, 13f, 2.2f)
        }
    }

    val cupcake: Pic by lazy {
        pic {
            poly(0xFF4CC9F0, 25f, 60f, 75f, 60f, 66f, 94f, 34f, 94f)
            val frosting = union(circle(31f, 55f, 12f), circle(50f, 50f, 16f), circle(69f, 55f, 12f), circle(50f, 36f, 12f), rect(21f, 54f, 79f, 64f, 5f))
            part(frosting, 0xFFFFAFCC)
            circle(50f, 19f, 7f, 0xFFE63946)
            circle(38f, 47f, 2.4f, 0xFFFFD166)
            circle(58f, 41f, 2.4f, 0xFF90BE6D)
            circle(64f, 55f, 2.4f, 0xFF4CC9F0)
            circle(46f, 57f, 2.4f, 0xFFC77DFF)
            circle(29f, 56f, 2.4f, 0xFF90BE6D)
            line(41f, 64f, 43f, 92f); line(50f, 64f, 50f, 93f); line(59f, 64f, 57f, 92f)
            line(50f, 12f, 55f, 5f)
        }
    }

    val flower: Pic by lazy {
        pic {
            rect(48f, 40f, 52f, 78f, 0xFF2A9D8F)
            rotOval(39f, 62f, 10f, 4.5f, -30f, 0xFF52B788)
            rotOval(61f, 57f, 10f, 4.5f, 30f, 0xFF52B788)
            poly(0xFFE76F51, 34f, 80f, 66f, 80f, 62f, 98f, 38f, 98f)
            rect(30f, 75f, 70f, 81f, 0xFFF4A261, 2f)
            for (i in 0 until 6) {
                val a = i * PI / 3 - PI / 2
                circle(50f + 14f * cos(a).toFloat(), 31f + 14f * sin(a).toFloat(), 10f, 0xFFFF70A6)
            }
            circle(50f, 31f, 8.5f, 0xFFFFD166)
        }
    }

    val mandala: Pic by lazy {
        pic(outline = 1.8f) {
            circle(50f, 50f, 47f, 0xFFFFFFFF)
            for (i in 0 until 12) {
                val a = i * 30f
                val r = a * PI.toFloat() / 180f
                rotOval(50f + 37f * cos(r), 50f + 37f * sin(r), 5f, 9f, a + 90f, 0xFF9B5DE5)
            }
            for (i in 0 until 8) {
                val a = i * 45f + 22.5f
                val r = a * PI.toFloat() / 180f
                rotOval(50f + 25f * cos(r), 50f + 25f * sin(r), 7f, 12f, a + 90f, 0xFFF15BB5)
            }
            circle(50f, 50f, 15f, 0xFFFEE440)
            for (i in 0 until 6) {
                val a = i * 60f
                val r = a * PI.toFloat() / 180f
                rotOval(50f + 9f * cos(r), 50f + 9f * sin(r), 3.5f, 5.5f, a + 90f, 0xFF00BBF9)
            }
            circle(50f, 50f, 4f, 0xFF00F5D4)
        }
    }

    val apple: Pic by lazy {
        pic {
            rect(48f, 16f, 52f, 34f, 0xFF8D5A3B, 2f)
            part(union(circle(39f, 58f, 25f), circle(61f, 58f, 25f)), 0xFFE63946)
            rotOval(61f, 22f, 11f, 5f, -30f, 0xFF52B788)
            rotOval(33f, 50f, 3f, 7f, 20f, 0x66FFFFFF)
        }
    }

    val ball: Pic by lazy {
        pic {
            val b = circle(50f, 50f, 40f)
            part(b, 0xFF4CC9F0)
            part(intersect(b, rect(0f, 42f, 100f, 58f)), 0xFFFFD166)
            part(intersect(b, circle(50f, 50f, 9f)), 0xFFEF476F)
        }
    }

    val cat: Pic by lazy {
        pic {
            poly(0xFFF4A261, 20f, 46f, 24f, 10f, 48f, 30f)
            poly(0xFFF4A261, 80f, 46f, 76f, 10f, 52f, 30f)
            poly(0xFFFFAFCC, 26f, 34f, 27f, 19f, 38f, 29f)
            poly(0xFFFFAFCC, 74f, 34f, 73f, 19f, 62f, 29f)
            circle(50f, 56f, 32f, 0xFFF4A261)
            oval(36f, 58f, 64f, 78f, 0xFFFFE8D1)
            dot(39f, 50f, 3.3f); dot(61f, 50f, 3.3f)
            inkPath(Shapes.poly(46f, 61f, 54f, 61f, 50f, 65f), fill = true)
            smile(44f, 50f, 67f, 1.4f); smile(50f, 56f, 67f, 1.4f)
            line(30f, 62f, 14f, 58f, width = 1.6f); line(30f, 66f, 14f, 68f, width = 1.6f)
            line(70f, 62f, 86f, 58f, width = 1.6f); line(70f, 66f, 86f, 68f, width = 1.6f)
        }
    }

    val duck: Pic by lazy {
        pic {
            oval(12f, 48f, 84f, 90f, 0xFFFFD166)
            circle(64f, 36f, 18f, 0xFFFFD166)
            poly(0xFFFF9F1C, 78f, 33f, 97f, 39f, 78f, 46f)
            oval(26f, 58f, 60f, 80f, 0xFFFFC43D)
            dot(68f, 31f, 2.8f)
        }
    }

    val egg: Pic by lazy {
        pic {
            val e = Path().apply { addOval(android.graphics.RectF(24f, 8f, 76f, 94f), Path.Direction.CW) }
            part(e, 0xFFFFF1C9)
            val zig = Shapes.poly(0f, 50f, 30f, 50f, 38f, 42f, 46f, 50f, 54f, 42f, 62f, 50f, 70f, 42f, 78f, 50f, 100f, 50f, 100f, 62f, 0f, 62f)
            part(intersect(e, zig), 0xFF8ECAE6)
            part(intersect(e, circle(42f, 28f, 5f)), 0xFFFFAFCC)
            part(intersect(e, circle(58f, 76f, 5f)), 0xFFFFAFCC)
        }
    }

    val moon: Pic by lazy {
        pic {
            part(minus(circle(46f, 52f, 38f), circle(64f, 40f, 32f)), 0xFFFFD166)
            part(Shapes.star(78f, 70f, 8f, 3.5f), 0xFFFFE8A3)
            part(Shapes.star(70f, 16f, 5f, 2.2f), 0xFFFFE8A3)
            dot(28f, 52f, 2.6f)
            smile(24f, 34f, 62f, 2f)
        }
    }

    val star: Pic by lazy {
        pic {
            part(Shapes.star(50f, 54f, 46f, 21f), 0xFFFFD166)
            dot(42f, 52f, 3f); dot(58f, 52f, 3f)
            smile(43f, 57f, 61f, 2.5f)
        }
    }

    val sun: Pic by lazy {
        pic {
            for (i in 0 until 10) {
                val a = i * PI / 5
                val c = cos(a).toFloat(); val s = sin(a).toFloat()
                val p1x = 50f + 31f * cos(a - 0.22).toFloat(); val p1y = 50f + 31f * sin(a - 0.22).toFloat()
                val p2x = 50f + 31f * cos(a + 0.22).toFloat(); val p2y = 50f + 31f * sin(a + 0.22).toFloat()
                poly(0xFFFF9F1C, p1x, p1y, 50f + 47f * c, 50f + 47f * s, p2x, p2y)
            }
            circle(50f, 50f, 29f, 0xFFFFD166)
            dot(41f, 46f, 3f); dot(59f, 46f, 3f)
            smile(41f, 59f, 56f, 3f)
        }
    }

    val tree: Pic by lazy {
        pic {
            rect(43f, 56f, 57f, 96f, 0xFF8D5A3B, 3f)
            part(union(circle(50f, 30f, 22f), circle(30f, 46f, 18f), circle(70f, 46f, 18f), circle(50f, 52f, 18f)), 0xFF52B788)
            circle(36f, 40f, 4f, 0xFFE63946)
            circle(62f, 30f, 4f, 0xFFE63946)
            circle(64f, 54f, 4f, 0xFFE63946)
            circle(44f, 58f, 4f, 0xFFE63946)
        }
    }

    val heart: Pic by lazy {
        pic {
            part(Shapes.heart(8f, 14f, 92f, 90f), 0xFFEF476F)
            rotOval(30f, 34f, 4f, 8f, 35f, 0x66FFFFFF)
        }
    }

    // Bruno the bear, for dress-up.
    val bear: Pic by lazy {
        pic {
            circle(29f, 17f, 11f, 0xFFA0522D)
            circle(71f, 17f, 11f, 0xFFA0522D)
            circle(29f, 17f, 5.5f, 0xFFDEB887)
            circle(71f, 17f, 5.5f, 0xFFDEB887)
            oval(22f, 54f, 78f, 100f, 0xFFA0522D)
            oval(35f, 64f, 65f, 96f, 0xFFDEB887)
            circle(50f, 36f, 26f, 0xFFA0522D)
            oval(39f, 38f, 61f, 56f, 0xFFDEB887)
            dot(41f, 30f, 3f); dot(59f, 30f, 3f)
            inkPath(Shapes.poly(45f, 42f, 55f, 42f, 50f, 47f), fill = true)
            smile(45f, 50f, 50f, 1.3f); smile(50f, 55f, 50f, 1.3f)
        }
    }

    // Stickers for the play scenes.
    fun hat(color: Long = 0xFF3D405B) = pic { rect(12f, 68f, 88f, 80f, color, 5f); rect(28f, 22f, 72f, 72f, color, 4f); rect(28f, 56f, 72f, 66f, 0xFFEF476F) }
    val crown: Pic by lazy { pic { poly(0xFFFFD166, 12f, 80f, 12f, 30f, 32f, 52f, 50f, 22f, 68f, 52f, 88f, 30f, 88f, 80f); circle(50f, 66f, 6f, 0xFFEF476F); circle(28f, 68f, 4f, 0xFF4CC9F0); circle(72f, 68f, 4f, 0xFF4CC9F0) } }
    val glasses: Pic by lazy {
        pic {
            part(minus(circle(30f, 50f, 18f), circle(30f, 50f, 13f)), 0xFFEF476F)
            part(minus(circle(70f, 50f, 18f), circle(70f, 50f, 13f)), 0xFFEF476F)
            circle(30f, 50f, 13f, 0x664CC9F0); circle(70f, 50f, 13f, 0x664CC9F0)
            rect(46f, 46f, 54f, 51f, 0xFFEF476F)
        }
    }
    val bow: Pic by lazy { pic { poly(0xFFFF70A6, 50f, 50f, 12f, 26f, 12f, 74f); poly(0xFFFF70A6, 50f, 50f, 88f, 26f, 88f, 74f); circle(50f, 50f, 10f, 0xFFF15BB5) } }
    val candle: Pic by lazy {
        pic {
            rect(40f, 36f, 60f, 96f, 0xFF8ECAE6, 3f)
            part(intersect(rect(40f, 36f, 60f, 96f), Shapes.poly(40f, 50f, 60f, 40f, 60f, 52f, 40f, 62f)), 0xFFFFFFFF)
            part(Path().apply { moveTo(50f, 4f); cubicTo(62f, 18f, 60f, 32f, 50f, 33f); cubicTo(40f, 32f, 38f, 18f, 50f, 4f); close() }, 0xFFFF9F1C)
        }
    }
    val cherry: Pic by lazy { pic { circle(40f, 66f, 18f, 0xFFE63946); circle(66f, 70f, 16f, 0xFFD62839); line(40f, 48f, 56f, 16f, 66f, 54f, width = 3f); rotOval(62f, 18f, 9f, 4f, -20f, 0xFF52B788) } }
    val seaweed: Pic by lazy {
        pic {
            val p = Path().apply {
                moveTo(42f, 100f); cubicTo(26f, 80f, 58f, 64f, 40f, 44f); cubicTo(28f, 30f, 50f, 16f, 44f, 2f)
                lineTo(54f, 6f); cubicTo(60f, 20f, 40f, 32f, 52f, 44f); cubicTo(70f, 64f, 38f, 80f, 56f, 100f); close()
            }
            part(p, 0xFF2A9D8F)
        }
    }
    val bubble: Pic by lazy { pic(outline = 2f) { circle(50f, 50f, 36f, 0x558ECAE6); rotOval(38f, 36f, 6f, 10f, 40f, 0xAAFFFFFF) } }
    val rock: Pic by lazy { pic { part(union(Shapes.rotOval(50f, 70f, 44f, 22f, 0f), circle(40f, 58f, 20f), circle(62f, 60f, 18f)), 0xFFADB5BD) } }
    val starfish: Pic by lazy { pic { part(Shapes.star(50f, 54f, 44f, 18f), 0xFFFF9F1C); dot(44f, 50f, 2.4f); dot(56f, 50f, 2.4f) } }

    fun of(t: Thing): Pic = when (t) {
        Thing.APPLE -> apple
        Thing.BALL -> ball
        Thing.CAT -> cat
        Thing.DUCK -> duck
        Thing.EGG -> egg
        Thing.FISH -> fishDefault
        Thing.HOUSE -> house
        Thing.LION -> lion
        Thing.MOON -> moon
        Thing.STAR -> star
        Thing.SUN -> sun
        Thing.TREE -> tree
        Thing.CAR -> carDefault
        Thing.ROCKET -> rocket
        Thing.FLOWER -> flower
        Thing.BUTTERFLY -> butterfly
        Thing.CAKE -> cupcake
        Thing.HEART -> heart
    }

    private val fishDefault by lazy { fish() }
    private val carDefault by lazy { car() }

    /** Coloring pages by catalog variant. */
    fun page(variant: String): Pic = when (variant) {
        "lion" -> lion
        "car" -> carDefault
        "fish" -> fishDefault
        "house" -> house
        "rocket" -> rocket
        "butterfly" -> butterfly
        "cupcake" -> cupcake
        "flower" -> flower
        "mandala" -> mandala
        else -> lion
    }
}

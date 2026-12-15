package com.crayzoo.coloring.kids.engine

import java.text.Normalizer

enum class Lang { EN, FR }

/** Objects drawn by the art library, with their names in each language. */
enum class Thing(val en: String, val fr: String) {
    APPLE("Apple", "Pomme"),
    BALL("Ball", "Ballon"),
    CAT("Cat", "Chat"),
    DUCK("Duck", "Canard"),
    EGG("Egg", "Œuf"),
    FISH("Fish", "Poisson"),
    HOUSE("House", "Maison"),
    LION("Lion", "Lion"),
    MOON("Moon", "Lune"),
    STAR("Star", "Étoile"),
    SUN("Sun", "Soleil"),
    TREE("Tree", "Arbre"),
    CAR("Car", "Voiture"),
    ROCKET("Rocket", "Fusée"),
    FLOWER("Flower", "Fleur"),
    BUTTERFLY("Butterfly", "Papillon"),
    CAKE("Cake", "Gâteau"),
    HEART("Heart", "Cœur");

    fun name(lang: Lang) = if (lang == Lang.FR) fr else en

    /** Lowercase plural for counting prompts ("How many apples?"). */
    fun plural(lang: Lang): String {
        val word = name(lang).lowercase()
        return if (lang == Lang.EN && this == FISH) word else word + "s"
    }

    /** First letter as a child would write it: accents dropped, Œ read as O. */
    fun firstLetter(lang: Lang): Char = plainFirstLetter(name(lang))

    companion object {
        fun plainFirstLetter(word: String): Char {
            val c = word.first()
            if (c == 'Œ' || c == 'œ') return 'O'
            val plain = Normalizer.normalize(c.toString(), Normalizer.Form.NFD).first()
            return plain.uppercaseChar()
        }
    }
}

enum class KidColor(val en: String, val fr: String, val argb: Long) {
    RED("Red", "Rouge", 0xFFF44336),
    ORANGE("Orange", "Orange", 0xFFFF9800),
    YELLOW("Yellow", "Jaune", 0xFFFFD600),
    GREEN("Green", "Vert", 0xFF4CAF50),
    BLUE("Blue", "Bleu", 0xFF2196F3),
    PURPLE("Purple", "Violet", 0xFF9C27B0),
    PINK("Pink", "Rose", 0xFFFF6FB0),
    BROWN("Brown", "Marron", 0xFF8D5A3B);

    fun name(lang: Lang) = if (lang == Lang.FR) fr else en
}

enum class ShapeKind(val en: String, val fr: String) {
    CIRCLE("Circle", "Rond"),
    SQUARE("Square", "Carré"),
    TRIANGLE("Triangle", "Triangle"),
    STAR("Star", "Étoile"),
    HEART("Heart", "Cœur"),
    RECTANGLE("Rectangle", "Rectangle");

    fun name(lang: Lang) = if (lang == Lang.FR) fr else en
}

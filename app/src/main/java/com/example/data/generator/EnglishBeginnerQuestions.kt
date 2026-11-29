package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import kotlin.random.Random

/**
 * Template-and-pool question bank for English Beginner (Rounds 1 to 6).
 *
 * Difficulty curve inside each 8-question round:
 * - Q1..3 (index 0..2) -> tier 0 (easier)
 * - Q4..6 (index 3..5) -> tier 1 (medium)
 * - Q7..8 (index 6..7) -> tier 2 (harder)
 * Exception in Round 6: Q6..8 (index 5..7) is a mixed review of Rounds 1..5.
 */
object EnglishBeginnerQuestions {

    data class VocabItem(
        val word: String,
        val emoji: String,
        val category: String,
        val tier: Int = 0
    )

    private data class ColorSpec(
        val name: String,
        val hex: Long,
        val tier: Int
    )

    private data class MissingLetterSpec(
        val word: String,
        val masked: String,
        val missing: String,
        val emoji: String,
        val tier: Int
    )

    private data class DigraphSpec(
        val word: String,
        val digraph: String,
        val emoji: String,
        val tier: Int
    )

    private data class IrregularPluralSpec(
        val singular: String,
        val plural: String,
        val emoji: String,
        val wrongs: List<String>
    )

    private data class OppositeSpec(
        val word: String,
        val opposite: String,
        val emoji: String,
        val wrongs: List<String>,
        val tier: Int
    )

    private data class CompoundSpec(
        val first: String,
        val second: String,
        val full: String,
        val emoji: String,
        val tier: Int
    )

    private data class RhymeSpec(
        val word: String,
        val rhyme: String,
        val emoji: String,
        val tier: Int
    )

    // --- Categorized Beginner Word Pools (unambiguous emojis, child-safe ages 6-7) ---

    private val foodEatPool = listOf(
        VocabItem("apple", "🍎", "food", 0),
        VocabItem("banana", "🍌", "food", 0),
        VocabItem("orange", "🍊", "food", 0),
        VocabItem("pear", "🍐", "food", 0),
        VocabItem("grapes", "🍇", "food", 0),
        VocabItem("egg", "🥚", "food", 0),
        VocabItem("bread", "🍞", "food", 0),
        VocabItem("cake", "🍰", "food", 0),
        VocabItem("pizza", "🍕", "food", 0),
        VocabItem("carrot", "🥕", "food", 1),
        VocabItem("cheese", "🧀", "food", 1),
        VocabItem("cherries", "🍒", "food", 1),
        VocabItem("pineapple", "🍍", "food", 1),
        VocabItem("mango", "🥭", "food", 1),
        VocabItem("tomato", "🍅", "food", 1),
        VocabItem("potato", "🥔", "food", 2),
        VocabItem("onion", "🧅", "food", 2),
        VocabItem("rice", "🍚", "food", 2),
        VocabItem("soup", "🍲", "food", 2),
        VocabItem("sandwich", "🥪", "food", 2)
    )

    private val drinkPool = listOf(
        VocabItem("milk", "🥛", "drink", 0),
        VocabItem("juice", "🧃", "drink", 0),
        VocabItem("water", "💧", "drink", 1)
    )

    private val schoolPool = listOf(
        VocabItem("book", "📖", "school", 0),
        VocabItem("pencil", "✏️", "school", 0),
        VocabItem("pen", "🖊️", "school", 0),
        VocabItem("bag", "🎒", "school", 0),
        VocabItem("scissors", "✂️", "school", 1),
        VocabItem("ruler", "📏", "school", 1),
        VocabItem("crayon", "🖍️", "school", 1),
        VocabItem("notebook", "📓", "school", 2),
        VocabItem("paintbrush", "🖌️", "school", 2),
        VocabItem("paperclip", "📎", "school", 2)
    )

    private val clothesPool = listOf(
        VocabItem("hat", "🎩", "clothes", 0),
        VocabItem("shirt", "👕", "clothes", 0),
        VocabItem("shoe", "👟", "clothes", 0),
        VocabItem("socks", "🧦", "clothes", 0),
        VocabItem("dress", "👗", "clothes", 1),
        VocabItem("coat", "🧥", "clothes", 1),
        VocabItem("pants", "👖", "clothes", 1),
        VocabItem("gloves", "🧤", "clothes", 2),
        VocabItem("scarf", "🧣", "clothes", 2),
        VocabItem("glasses", "🕶️", "clothes", 2)
    )

    private val bodyPool = listOf(
        VocabItem("eye", "👁️", "body", 0),
        VocabItem("ear", "👂", "body", 0),
        VocabItem("nose", "👃", "body", 0),
        VocabItem("mouth", "👄", "body", 0),
        VocabItem("hand", "✋", "body", 1),
        VocabItem("foot", "🦶", "body", 1),
        VocabItem("tooth", "🦷", "body", 1),
        VocabItem("arm", "💪", "body", 2),
        VocabItem("leg", "🦵", "body", 2)
    )

    private val homePool = listOf(
        VocabItem("bed", "🛏️", "home", 0),
        VocabItem("chair", "🪑", "home", 0),
        VocabItem("door", "🚪", "home", 0),
        VocabItem("key", "🔑", "home", 0),
        VocabItem("lamp", "💡", "home", 1),
        VocabItem("clock", "🕰️", "home", 1),
        VocabItem("sofa", "🛋️", "home", 1),
        VocabItem("bath", "🛁", "home", 1),
        VocabItem("window", "🪟", "home", 2),
        VocabItem("plate", "🍽️", "home", 2),
        VocabItem("spoon", "🥄", "home", 2),
        VocabItem("house", "🏠", "home", 2)
    )

    private val colorPool = listOf(
        ColorSpec("red", 0xFFE53935, 0),
        ColorSpec("blue", 0xFF1E88E5, 0),
        ColorSpec("green", 0xFF43A047, 0),
        ColorSpec("yellow", 0xFFFDD835, 0),
        ColorSpec("orange", 0xFFFB8C00, 1),
        ColorSpec("purple", 0xFF8E24AA, 1),
        ColorSpec("pink", 0xFFEC407A, 1),
        ColorSpec("brown", 0xFF795548, 1),
        ColorSpec("black", 0xFF212121, 2),
        ColorSpec("white", 0xFFFFFFFF, 2),
        ColorSpec("grey", 0xFF9E9E9E, 2)
    )

    private val actionPool = listOf(
        VocabItem("run", "🏃", "action", 0),
        VocabItem("swim", "🏊", "action", 0),
        VocabItem("sleep", "😴", "action", 0),
        VocabItem("read", "📖", "action", 0),
        VocabItem("dance", "💃", "action", 1),
        VocabItem("sing", "🎤", "action", 1),
        VocabItem("jump", "🤸", "action", 1),
        VocabItem("draw", "🎨", "action", 1),
        VocabItem("write", "✍️", "action", 2),
        VocabItem("walk", "🚶", "action", 2),
        VocabItem("clap", "👏", "action", 2)
    )

    private val feelingPool = listOf(
        VocabItem("happy", "😊", "feeling", 0),
        VocabItem("sad", "😢", "feeling", 0),
        VocabItem("angry", "😠", "feeling", 0),
        VocabItem("sleepy", "😴", "feeling", 1),
        VocabItem("scared", "😱", "feeling", 1),
        VocabItem("excited", "🤩", "feeling", 1),
        VocabItem("surprised", "😮", "feeling", 2),
        VocabItem("sick", "🤒", "feeling", 2)
    )

    private val weatherPool = listOf(
        VocabItem("sunny", "☀️", "weather", 0),
        VocabItem("rainy", "🌧️", "weather", 0),
        VocabItem("cloudy", "☁️", "weather", 0),
        VocabItem("snowy", "❄️", "weather", 1),
        VocabItem("windy", "💨", "weather", 1),
        VocabItem("stormy", "⛈️", "weather", 2),
        VocabItem("rainbow", "🌈", "weather", 2)
    )

    private val animalPool = listOf(
        VocabItem("cat", "🐱", "animal", 0),
        VocabItem("dog", "🐶", "animal", 0),
        VocabItem("fish", "🐟", "animal", 0),
        VocabItem("duck", "🦆", "animal", 0),
        VocabItem("frog", "🐸", "animal", 0),
        VocabItem("crab", "🦀", "animal", 1),
        VocabItem("turtle", "🐢", "animal", 1),
        VocabItem("whale", "🐳", "animal", 1),
        VocabItem("bee", "🐝", "animal", 1),
        VocabItem("owl", "🦉", "animal", 2),
        VocabItem("lion", "🦁", "animal", 2),
        VocabItem("dolphin", "🐬", "animal", 2)
    )

    private val numberWords = listOf(
        1 to "one", 2 to "two", 3 to "three", 4 to "four", 5 to "five",
        6 to "six", 7 to "seven", 8 to "eight", 9 to "nine", 10 to "ten",
        11 to "eleven", 12 to "twelve", 13 to "thirteen", 14 to "fourteen", 15 to "fifteen",
        16 to "sixteen", 17 to "seventeen", 18 to "eighteen", 19 to "nineteen", 20 to "twenty"
    )

    private val ordinalWords = listOf(
        "first", "second", "third", "fourth", "fifth",
        "sixth", "seventh", "eighth", "ninth", "tenth"
    )

    private val vowels = listOf('a', 'e', 'i', 'o', 'u')
    private val consonants = ('a'..'z').filter { it !in vowels }

    // Letters whose upper and lower case shapes look clearly distinct for 6-7 year olds
    private val distinctCaseLetters = listOf(
        'A', 'B', 'D', 'E', 'F', 'G', 'H', 'J', 'K', 'L', 'M', 'N', 'Q', 'R', 'T', 'Y'
    )

    private val missingThreeLetterWords = listOf(
        MissingLetterSpec("cat", "c _ t", "a", "🐱", 0),
        MissingLetterSpec("hat", "h _ t", "a", "🎩", 0),
        MissingLetterSpec("dog", "d _ g", "o", "🐶", 0),
        MissingLetterSpec("sun", "s _ n", "u", "☀️", 0),
        MissingLetterSpec("bus", "b _ s", "u", "🚌", 0),
        MissingLetterSpec("pen", "p _ n", "e", "🖊️", 1),
        MissingLetterSpec("bed", "b _ d", "e", "🛏️", 1),
        MissingLetterSpec("cup", "c _ p", "u", "☕", 1),
        MissingLetterSpec("hen", "h _ n", "e", "🐔", 1),
        MissingLetterSpec("pig", "p _ g", "i", "🐷", 1),
        MissingLetterSpec("egg", "e _ g", "g", "🥚", 2),
        MissingLetterSpec("map", "m _ p", "a", "🗺️", 2),
        MissingLetterSpec("box", "b _ x", "o", "📦", 2),
        MissingLetterSpec("fox", "f _ x", "o", "🦊", 2),
        MissingLetterSpec("ant", "a _ t", "n", "🐜", 2),
        MissingLetterSpec("bee", "b _ e", "e", "🐝", 2)
    )

    private val digraphSpecs = listOf(
        DigraphSpec("ship", "sh", "🚢", 2),
        DigraphSpec("shoe", "sh", "👟", 2),
        DigraphSpec("shell", "sh", "🐚", 2),
        DigraphSpec("shirt", "sh", "👕", 2),
        DigraphSpec("shark", "sh", "🦈", 2),
        DigraphSpec("chair", "ch", "🪑", 2),
        DigraphSpec("cheese", "ch", "🧀", 2),
        DigraphSpec("cherries", "ch", "🍒", 2),
        DigraphSpec("chick", "ch", "🐥", 2),
        DigraphSpec("thumb", "th", "👍", 2),
        DigraphSpec("three", "th", "3️⃣", 2),
        DigraphSpec("thunder", "th", "⚡", 2)
    )

    private val regularPlurals = listOf(
        Triple("book", "books", "📖"),
        Triple("cat", "cats", "🐱"),
        Triple("dog", "dogs", "🐶"),
        Triple("pen", "pens", "🖊️"),
        Triple("hat", "hats", "🎩"),
        Triple("frog", "frogs", "🐸"),
        Triple("star", "stars", "⭐"),
        Triple("cup", "cups", "☕"),
        Triple("bag", "bags", "🎒"),
        Triple("tree", "trees", "🌳"),
        Triple("duck", "ducks", "🦆"),
        Triple("egg", "eggs", "🥚"),
        Triple("shoe", "shoes", "👟"),
        Triple("spoon", "spoons", "🥄"),
        Triple("apple", "apples", "🍎"),
        Triple("chair", "chairs", "🪑")
    )

    private val irregularPlurals = listOf(
        IrregularPluralSpec("child", "children", "🧒", listOf("childs", "childes", "child")),
        IrregularPluralSpec("foot", "feet", "🦶", listOf("foots", "feets", "foot")),
        IrregularPluralSpec("tooth", "teeth", "🦷", listOf("tooths", "teeths", "tooth")),
        IrregularPluralSpec("mouse", "mice", "🐭", listOf("mouses", "mices", "mouse")),
        IrregularPluralSpec("man", "men", "👨", listOf("mans", "mens", "man")),
        IrregularPluralSpec("woman", "women", "👩", listOf("womans", "womens", "woman"))
    )

    private val anNouns = listOf(
        "apple" to "🍎", "orange" to "🍊", "egg" to "🥚", "elephant" to "🐘",
        "owl" to "🦉", "octopus" to "🐙", "umbrella" to "☂️", "ant" to "🐜",
        "onion" to "🧅", "igloo" to "🏠"
    )

    private val aNouns = listOf(
        "book" to "📖", "cat" to "🐱", "dog" to "🐶", "pen" to "🖊️",
        "hat" to "🎩", "banana" to "🍌", "frog" to "🐸", "cup" to "☕",
        "bag" to "🎒", "pear" to "🍐", "chair" to "🪑", "shoe" to "👟"
    )

    private val oppositeSpecs = listOf(
        OppositeSpec("big", "small", "🐘", listOf("loud", "green", "heavy"), 0),
        OppositeSpec("hot", "cold", "🔥", listOf("sweet", "fast", "tall"), 0),
        OppositeSpec("up", "down", "⬆️", listOf("near", "open", "wide"), 0),
        OppositeSpec("happy", "sad", "😊", listOf("soft", "pink", "round"), 0),
        OppositeSpec("open", "close", "🚪", listOf("bright", "clean", "kind"), 1),
        OppositeSpec("fast", "slow", "🐆", listOf("high", "warm", "loud"), 1),
        OppositeSpec("tall", "short", "🦒", listOf("wide", "soft", "full"), 1),
        OppositeSpec("day", "night", "☀️", listOf("noon", "wind", "warm"), 1),
        OppositeSpec("wet", "dry", "💧", listOf("cold", "fast", "soft"), 2),
        OppositeSpec("clean", "dirty", "🧼", listOf("shiny", "neat", "bright"), 2),
        OppositeSpec("full", "empty", "🥛", listOf("heavy", "round", "sweet"), 2),
        OppositeSpec("light", "dark", "💡", listOf("clear", "sunny", "loud"), 2)
    )

    private val rhymeSpecs = listOf(
        RhymeSpec("cat", "hat", "🐱", 0),
        RhymeSpec("bed", "red", "🛏️", 0),
        RhymeSpec("sun", "run", "☀️", 0),
        RhymeSpec("pen", "hen", "🖊️", 0),
        RhymeSpec("dog", "frog", "🐶", 0),
        RhymeSpec("fox", "box", "🦊", 1),
        RhymeSpec("star", "car", "⭐", 1),
        RhymeSpec("boat", "coat", "⛵", 1),
        RhymeSpec("cake", "lake", "🍰", 1),
        RhymeSpec("duck", "truck", "🦆", 1),
        RhymeSpec("tree", "bee", "🌳", 2),
        RhymeSpec("fish", "dish", "🐟", 2),
        RhymeSpec("bear", "chair", "🐻", 2),
        RhymeSpec("king", "ring", "👑", 2)
    )

    private val compoundSpecs = listOf(
        CompoundSpec("rain", "bow", "rainbow", "🌈", 0),
        CompoundSpec("foot", "ball", "football", "⚽", 0),
        CompoundSpec("snow", "man", "snowman", "⛄", 0),
        CompoundSpec("cup", "cake", "cupcake", "🧁", 1),
        CompoundSpec("star", "fish", "starfish", "⭐", 1),
        CompoundSpec("sun", "flower", "sunflower", "🌻", 1),
        CompoundSpec("tooth", "brush", "toothbrush", "🪥", 2),
        CompoundSpec("book", "case", "bookcase", "📚", 2),
        CompoundSpec("sea", "shell", "seashell", "🐚", 2),
        CompoundSpec("back", "pack", "backpack", "🎒", 2)
    )

    fun tierForQuestionIndex(questionIndexInRound: Int): Int = when (questionIndexInRound.coerceIn(0, 7)) {
        in 0..2 -> 0
        in 3..5 -> 1
        else -> 2
    }

    /**
     * Returns all candidate questions for the given Beginner [roundInLevel] (1..6) and
     * [questionIndexInRound] (0..7). Every round has >= 30 distinct questions across its pools.
     */
    fun generateCandidate(
        roundInLevel: Int,
        questionIndexInRound: Int,
        random: Random = Random.Default
    ): Question {
        val tier = tierForQuestionIndex(questionIndexInRound)
        val candidates = candidatesFor(roundInLevel, questionIndexInRound, random)
        val tierFiltered = candidates.filter { it.first == tier }.map { it.second }
        val pool = if (tierFiltered.isNotEmpty()) tierFiltered else candidates.map { it.second }
        return pool[random.nextInt(pool.size)]
    }

    fun candidatesFor(
        roundInLevel: Int,
        questionIndexInRound: Int,
        random: Random = Random.Default
    ): List<Pair<Int, Question>> {
        return when (roundInLevel.coerceIn(1, 6)) {
            1 -> buildRound1Candidates(random)
            2 -> buildRound2Candidates(random)
            3 -> buildRound3Candidates(random)
            4 -> buildRound4Candidates(random)
            5 -> buildRound5Candidates(random)
            else -> {
                // Round 6: Q1..5 core Round 6 topics; Q6..8 (index 5..7) mixed review of Rounds 1..5
                if (questionIndexInRound in 5..7) {
                    buildRound6ReviewCandidates(questionIndexInRound, random)
                } else {
                    buildRound6CoreCandidates(random)
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // ROUND 1: Letters and sounds
    // -------------------------------------------------------------------------
    private fun buildRound1Candidates(random: Random): List<Pair<Int, Question>> {
        val out = mutableListOf<Pair<Int, Question>>()

        // 1. Starting letter of picture word (Tier 0)
        val startingWords = (animalPool + foodEatPool + schoolPool + clothesPool)
            .distinctBy { it.word }
        for (item in startingWords) {
            val firstChar = item.word.first().uppercaseChar().toString()
            val wrongLetters = ('A'..'Z')
                .map { it.toString() }
                .filter { it != firstChar }
                .shuffled(random)
                .take(3)
            out += 0 to Question(
                prompt = "First letter of ${item.word}?",
                options = listOf(firstChar) + wrongLetters,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(item.emoji)
            )
        }

        // 2. Capital-to-small & small-to-capital match (Tier 0)
        for (upper in distinctCaseLetters) {
            val lower = upper.lowercaseChar().toString()
            val wrongLower = distinctCaseLetters
                .map { it.lowercaseChar().toString() }
                .filter { it != lower }
                .shuffled(random)
                .take(3)
            out += 0 to Question(
                prompt = "Small letter for $upper?",
                options = listOf(lower) + wrongLower,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )

            val upperStr = upper.toString()
            val wrongUpper = distinctCaseLetters
                .map { it.toString() }
                .filter { it != upperStr }
                .shuffled(random)
                .take(3)
            out += 0 to Question(
                prompt = "Capital letter for $lower?",
                options = listOf(upperStr) + wrongUpper,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }

        // 3. Missing letter in 3-letter picture word (Tier 1)
        for (spec in missingThreeLetterWords) {
            val wrongLetters = ('a'..'z')
                .map { it.toString() }
                .filter { it != spec.missing }
                .shuffled(random)
                .take(3)
            out += 1 to Question(
                prompt = "Missing letter: ${spec.masked}",
                options = listOf(spec.missing) + wrongLetters,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(spec.emoji)
            )
        }

        // 4. Next letter in the alphabet (Tier 1)
        for (ch in 'A'..'Y') {
            val next = (ch + 1).toString()
            val wrongNext = ('A'..'Z')
                .map { it.toString() }
                .filter { it != next && it != ch.toString() }
                .shuffled(random)
                .take(3)
            out += 1 to Question(
                prompt = "Next letter after $ch?",
                options = listOf(next) + wrongNext,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }

        // 5. Vowel vs consonant (Tier 2)
        for (v in vowels) {
            val wrongConsonants = consonants.shuffled(random).take(3).map { it.uppercaseChar().toString() }
            out += 2 to Question(
                prompt = "Which is a vowel?",
                options = listOf(v.uppercaseChar().toString()) + wrongConsonants,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }
        repeat(8) {
            val c = consonants[random.nextInt(consonants.size)]
            val wrongVowels = vowels.shuffled(random).take(3).map { it.uppercaseChar().toString() }
            out += 2 to Question(
                prompt = "Which is a consonant?",
                options = listOf(c.uppercaseChar().toString()) + wrongVowels,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }

        // 6. Words starting with sh, ch, or th sound (Tier 2)
        val nonDigraphWords = listOf("cat", "dog", "book", "sun", "pen", "hat", "frog", "cup", "bag")
        val allDigraphChoices = listOf("sh", "ch", "th", "st")
        for (spec in digraphSpecs) {
            val wrongSoundChoices = allDigraphChoices.filter { it != spec.digraph }
            out += 2 to Question(
                prompt = "Starts with which sound?",
                options = listOf(spec.digraph) + wrongSoundChoices,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(spec.emoji)
            )

            val otherDigraphWords = digraphSpecs
                .filter { it.digraph != spec.digraph }
                .map { it.word }
            val wrongWords = (otherDigraphWords + nonDigraphWords).distinct().shuffled(random).take(3)
            out += 2 to Question(
                prompt = "Starts with '${spec.digraph}' sound?",
                options = listOf(spec.word) + wrongWords,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }

        return out
    }

    // -------------------------------------------------------------------------
    // ROUND 2: Classroom, clothes, colours and numbers
    // -------------------------------------------------------------------------
    private fun buildRound2Candidates(random: Random): List<Pair<Int, Question>> {
        val out = mutableListOf<Pair<Int, Question>>()

        // 1. Picture -> word (classroom & clothes)
        // Avoid ambiguous pairs like pen/pencil or book/notebook in the same options
        fun avoidPair(word: String): Set<String> = when (word) {
            "pen" -> setOf("pen", "pencil")
            "pencil" -> setOf("pen", "pencil")
            "book" -> setOf("book", "notebook")
            "notebook" -> setOf("book", "notebook")
            else -> setOf(word)
        }

        for (item in schoolPool) {
            val excluded = avoidPair(item.word)
            val wrongs = schoolPool.filter { it.word !in excluded }.shuffled(random).take(3).map { it.word }
            out += item.tier to Question(
                prompt = "What is this?",
                options = listOf(item.word) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(item.emoji)
            )

            // Word -> picture (emoji bubbles)
            val wrongEmojis = schoolPool.filter { it.word !in excluded }.shuffled(random).take(3).map { it.emoji }
            out += maxOf(1, item.tier) to Question(
                prompt = "Which picture is ${item.word}?",
                options = listOf(item.emoji) + wrongEmojis,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }

        for (item in clothesPool) {
            val wrongs = clothesPool.filter { it.word != item.word }.shuffled(random).take(3).map { it.word }
            out += item.tier to Question(
                prompt = "What is this?",
                options = listOf(item.word) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(item.emoji)
            )

            val wrongEmojis = clothesPool.filter { it.word != item.word }.shuffled(random).take(3).map { it.emoji }
            out += maxOf(1, item.tier) to Question(
                prompt = "Which picture is ${item.word}?",
                options = listOf(item.emoji) + wrongEmojis,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }

        // 2. What we use to cut / draw / write / measure / carry books (Tier 1)
        val toolUses = listOf(
            Triple("What cuts paper?", "scissors", listOf("ruler", "crayon", "bag")),
            Triple("What measures length?", "ruler", listOf("scissors", "crayon", "bag")),
            Triple("What writes on paper?", "pencil", listOf("scissors", "ruler", "bag")),
            Triple("What colours pictures?", "crayon", listOf("scissors", "ruler", "paperclip")),
            Triple("What carries school books?", "bag", listOf("scissors", "ruler", "crayon")),
            Triple("What do we read?", "book", listOf("scissors", "ruler", "paperclip")),
            Triple("What paints a picture?", "paintbrush", listOf("scissors", "ruler", "paperclip")),
            Triple("What holds papers together?", "paperclip", listOf("scissors", "crayon", "bag"))
        )
        for ((prompt, answer, wrongs) in toolUses) {
            out += 1 to Question(
                prompt = prompt,
                options = listOf(answer) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }

        // 3. Drawn colour circle -> colour word
        for (color in colorPool) {
            val wrongs = colorPool.filter { it.name != color.name }.shuffled(random).take(3).map { it.name }
            out += color.tier to Question(
                prompt = "What colour is this?",
                options = listOf(color.name) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.COLOR_CIRCLE,
                visual = QuestionVisual.ColorCircle(color.name, color.hex)
            )
        }

        // 4. Count 1..20 emoji
        val countingEmojis = listOf("🐠", "🐚", "⭐", "🦀", "🍎", "🎈", "🐢", "✏️")
        for (count in 1..20) {
            val tier = when {
                count <= 9 -> 0
                count <= 15 -> 1
                else -> 2
            }
            val emoji = countingEmojis[count % countingEmojis.size]
            val wrongCounts = ((count - 3).coerceAtLeast(1)..(count + 3).coerceAtMost(22))
                .filter { it != count }
                .shuffled(random)
                .take(3)
                .map { it.toString() }
            out += tier to Question(
                prompt = "How many are there?",
                options = listOf(count.toString()) + wrongCounts,
                correctIndex = 0,
                questionType = QuestionType.COUNTING_GRID,
                visual = QuestionVisual.CountingGrid(emoji, count)
            )
        }

        // 5. Number word to digit (one to twenty)
        for ((num, word) in numberWords) {
            val tier = when {
                num <= 10 -> 0
                num <= 15 -> 1
                else -> 2
            }
            val wrongDigits = (1..20)
                .filter { it != num }
                .shuffled(random)
                .take(3)
                .map { it.toString() }
            out += tier to Question(
                prompt = "Which number is $word?",
                options = listOf(num.toString()) + wrongDigits,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }

        return out
    }

    // -------------------------------------------------------------------------
    // ROUND 3: Body, home and food
    // -------------------------------------------------------------------------
    private fun buildRound3Candidates(random: Random): List<Pair<Int, Question>> {
        val out = mutableListOf<Pair<Int, Question>>()

        // 1. Picture -> word (body, home, food, drink)
        for (item in bodyPool) {
            val wrongs = bodyPool.filter { it.word != item.word }.shuffled(random).take(3).map { it.word }
            out += item.tier to Question(
                prompt = "Which body part?",
                options = listOf(item.word) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(item.emoji)
            )
        }

        for (item in homePool) {
            val wrongs = homePool.filter { it.word != item.word }.shuffled(random).take(3).map { it.word }
            out += item.tier to Question(
                prompt = "What is this?",
                options = listOf(item.word) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(item.emoji)
            )
        }

        for (item in (foodEatPool + drinkPool)) {
            val samePool = if (item.category == "drink") drinkPool + foodEatPool else foodEatPool
            val wrongs = samePool.filter { it.word != item.word }.shuffled(random).take(3).map { it.word }
            out += item.tier to Question(
                prompt = "What is this?",
                options = listOf(item.word) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(item.emoji)
            )
        }

        // 2. "Which do we eat?" / "Which do we drink?" (Tier 1)
        val solidFoods = foodEatPool.filter { it.word != "soup" }
        val nonFoods = (schoolPool + clothesPool + homePool).map { it.word }
        for (food in solidFoods.take(10)) {
            val wrongs = nonFoods.shuffled(random).take(3)
            out += 1 to Question(
                prompt = "Which do we eat?",
                options = listOf(food.word) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }

        val nonDrinkItems = listOf("bread", "chair", "pencil", "hat", "book", "shoe", "clock", "apple")
        for (drink in drinkPool) {
            val wrongs = nonDrinkItems.shuffled(random).take(3)
            out += 1 to Question(
                prompt = "Which do we drink?",
                options = listOf(drink.word) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }

        // 3. Rooms in the home: Where do we sleep / cook / wash? (Tier 1)
        val rooms = listOf("bedroom", "kitchen", "bathroom", "living room")
        val roomQuestions = listOf(
            "Where do we sleep?" to "bedroom",
            "Where is our bed?" to "bedroom",
            "Where do we cook?" to "kitchen",
            "Where do we bake cake?" to "kitchen",
            "Where is the bath?" to "bathroom",
            "Where do we brush teeth?" to "bathroom",
            "Where is the sofa?" to "living room",
            "Where do we watch TV?" to "living room"
        )
        for ((prompt, answer) in roomQuestions) {
            val wrongs = rooms.filter { it != answer }
            out += 1 to Question(
                prompt = prompt,
                options = listOf(answer) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }

        // 4. Body senses / functions (Tier 2)
        val bodyQuestions = listOf(
            Triple("Body part we hear with?", "ear", listOf("eye", "nose", "foot")),
            Triple("Body part we see with?", "eye", listOf("ear", "nose", "hand")),
            Triple("Body part we smell with?", "nose", listOf("eye", "ear", "foot")),
            Triple("Body part we taste with?", "mouth", listOf("ear", "nose", "hand")),
            Triple("Body part we walk with?", "foot", listOf("ear", "eye", "hand")),
            Triple("Body part we wave with?", "hand", listOf("ear", "nose", "foot")),
            Triple("We chew food with?", "tooth", listOf("ear", "eye", "nose"))
        )
        for ((prompt, answer, wrongs) in bodyQuestions) {
            out += 2 to Question(
                prompt = prompt,
                options = listOf(answer) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }

        // 5. Odd one out across distinct categories (Tier 2)
        val categoryGroups = listOf(
            listOf("apple", "banana", "mango", "pear", "grapes", "orange"),
            listOf("chair", "bed", "sofa", "table", "lamp", "door"),
            listOf("hat", "shirt", "coat", "socks", "shoe", "dress"),
            listOf("book", "pencil", "ruler", "crayon", "bag", "scissors"),
            listOf("eye", "ear", "nose", "mouth", "hand", "foot")
        )
        for (i in categoryGroups.indices) {
            val major = categoryGroups[i]
            val minor = categoryGroups[(i + 1) % categoryGroups.size]
            repeat(3) {
                val sameThree = major.shuffled(random).take(3)
                val odd = minor.random(random)
                out += 2 to Question(
                    prompt = "Which is the odd one?",
                    options = listOf(odd) + sameThree,
                    correctIndex = 0,
                    questionType = QuestionType.TEXT_ONLY
                )
            }
        }

        return out
    }

    // -------------------------------------------------------------------------
    // ROUND 4: Singular and plural, a/an, is/are
    // -------------------------------------------------------------------------
    private fun buildRound4Candidates(random: Random): List<Pair<Int, Question>> {
        val out = mutableListOf<Pair<Int, Question>>()

        // 1. Regular plurals: one book, two ___ (Tier 0)
        for ((singular, plural, emoji) in regularPlurals) {
            val bad1 = singular
            val bad2 = "${singular}es"
            val bad3 = "${singular}ing"
            out += 0 to Question(
                prompt = "One $singular, two ___",
                options = listOf(plural, bad1, bad2, bad3).distinct().let { list ->
                    if (list.size == 4) list else listOf(plural, bad1, "${singular}s", "${singular}ed").distinct()
                },
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(emoji)
            )
        }

        // 2. a / an selection (Tier 0 & Tier 1)
        for ((word, emoji) in anNouns) {
            out += 0 to Question(
                prompt = "Pick the right one:",
                options = listOf("an $word", "a $word", "an ${word}s", "a ${word}s"),
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(emoji)
            )
            val wrongsConsonant = aNouns.shuffled(random).take(3).map { it.first }
            out += 1 to Question(
                prompt = "Which needs 'an'?",
                options = listOf(word) + wrongsConsonant,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }
        for ((word, emoji) in aNouns) {
            out += 0 to Question(
                prompt = "Pick the right one:",
                options = listOf("a $word", "an $word", "a ${word}s", "an ${word}s"),
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(emoji)
            )
            val wrongsVowel = anNouns.shuffled(random).take(3).map { it.first }
            out += 1 to Question(
                prompt = "Which needs 'a'?",
                options = listOf(word) + wrongsVowel,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }

        // 3. There is / There are (Tier 1)
        val pluralNounsForIsAre = listOf(
            "pens" to "🖊️", "cats" to "🐱", "books" to "📖",
            "frogs" to "🐸", "stars" to "⭐", "apples" to "🍎"
        )
        val countWords = listOf("two", "three", "four", "five")
        for ((plural, emoji) in pluralNounsForIsAre) {
            for (cnt in countWords.take(2)) {
                out += 1 to Question(
                    prompt = "There ___ $cnt $plural.",
                    options = listOf("are", "is", "am", "be"),
                    correctIndex = 0,
                    questionType = QuestionType.PICTURE_SINGLE,
                    visual = QuestionVisual.SingleEmoji(emoji)
                )
            }
        }
        val singularNounsForIsAre = listOf(
            "cat" to "🐱", "dog" to "🐶", "book" to "📖",
            "hat" to "🎩", "apple" to "🍎", "frog" to "🐸"
        )
        for ((singular, emoji) in singularNounsForIsAre) {
            out += 1 to Question(
                prompt = "There ___ one $singular.",
                options = listOf("is", "are", "am", "be"),
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(emoji)
            )
        }

        // 4. "This is a pen. These are ___" with emoji counts (Tier 1 & 2)
        val demoItems = listOf(
            Triple("pen", "pens", "🖊️"),
            Triple("book", "books", "📖"),
            Triple("apple", "apples", "🍎"),
            Triple("star", "stars", "⭐"),
            Triple("frog", "frogs", "🐸"),
            Triple("cup", "cups", "☕")
        )
        for ((sing, plur, emoji) in demoItems) {
            val count = random.nextInt(2, 5)
            val countWord = numberWords.first { it.first == count }.second
            out += 1 to Question(
                prompt = "This is a $sing.\nThese are ___",
                options = listOf("$countWord $plur", "$countWord $sing", "one $plur", "a $plur"),
                correctIndex = 0,
                questionType = QuestionType.COUNTING_GRID,
                visual = QuestionVisual.CountingGrid(emoji, count)
            )
        }

        // 5. Irregular plurals (Tier 2)
        for (spec in irregularPlurals) {
            out += 2 to Question(
                prompt = "One ${spec.singular}, two ___",
                options = listOf(spec.plural) + spec.wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(spec.emoji)
            )
        }

        return out
    }

    // -------------------------------------------------------------------------
    // ROUND 5: Action words, feelings and opposites
    // -------------------------------------------------------------------------
    private fun buildRound5Candidates(random: Random): List<Pair<Int, Question>> {
        val out = mutableListOf<Pair<Int, Question>>()

        // 1. Picture -> action word
        fun actionExclusions(word: String): Set<String> = when (word) {
            "write", "draw" -> setOf("write", "draw")
            "run", "walk" -> setOf("run", "walk")
            else -> setOf(word)
        }
        for (item in actionPool) {
            val excluded = actionExclusions(item.word)
            val wrongs = actionPool.filter { it.word !in excluded }.shuffled(random).take(3).map { it.word }
            out += item.tier to Question(
                prompt = "What is the action?",
                options = listOf(item.word) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(item.emoji)
            )
        }

        // 2. Emoji face -> feeling word
        for (item in feelingPool) {
            val wrongs = feelingPool.filter { it.word != item.word }.shuffled(random).take(3).map { it.word }
            out += item.tier to Question(
                prompt = "How do they feel?",
                options = listOf(item.word) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(item.emoji)
            )
        }

        // 3. Opposites (both directions)
        for (spec in oppositeSpecs) {
            out += spec.tier to Question(
                prompt = "Opposite of ${spec.word}?",
                options = listOf(spec.opposite) + spec.wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(spec.emoji)
            )
        }

        // 4. "I can ___" / "I can't ___" sensible choices (Tier 1)
        val canPrompts = listOf(
            Triple("I can ___.", "swim in water", listOf("fly like birds", "live on Mars", "lift a bus")),
            Triple("I can ___.", "run and play", listOf("fly in clouds", "eat big rocks", "breathe lava")),
            Triple("I can't ___.", "fly in the sky", listOf("clap my hands", "walk to school", "smile happily")),
            Triple("I can't ___.", "lift a car", listOf("read a book", "sing a song", "jump up high")),
            Triple("A fish can ___.", "swim", listOf("fly", "read", "drive")),
            Triple("A bird can ___.", "fly", listOf("drive", "cook", "read")),
            Triple("A frog can't ___.", "fly", listOf("jump", "swim", "hop")),
            Triple("A turtle can't ___.", "fly", listOf("swim", "walk", "hide"))
        )
        for ((prompt, answer, wrongs) in canPrompts) {
            out += 1 to Question(
                prompt = prompt,
                options = listOf(answer) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY
            )
        }

        // 5. "He ___ every day." / "She ___ every day." (Tier 2)
        val thirdPersonSpecs = listOf(
            Triple("He", "runs", "run") to "🏃",
            Triple("She", "reads", "read") to "📖",
            Triple("He", "sleeps", "sleep") to "😴",
            Triple("She", "swims", "swim") to "🏊",
            Triple("He", "sings", "sing") to "🎤",
            Triple("She", "dances", "dance") to "💃",
            Triple("He", "jumps", "jump") to "🤸",
            Triple("She", "writes", "write") to "✍️",
            Triple("He", "draws", "draw") to "🎨",
            Triple("She", "walks", "walk") to "🚶"
        )
        for ((triple, emoji) in thirdPersonSpecs) {
            val (pronoun, verbS, verbBase) = triple
            val ingForm = if (verbBase.endsWith("e") && verbBase != "see") {
                "${verbBase.dropLast(1)}ing"
            } else if (verbBase in listOf("run", "swim")) {
                "$verbBase${verbBase.last()}ing"
            } else {
                "${verbBase}ing"
            }
            out += 2 to Question(
                prompt = "$pronoun ___ every day.",
                options = listOf(verbS, verbBase, ingForm, "is $verbBase"),
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(emoji)
            )
        }

        return out
    }

    // -------------------------------------------------------------------------
    // ROUND 6: Place words, order, rhymes, compounds + Q6-8 mixed review
    // -------------------------------------------------------------------------
    private fun buildRound6CoreCandidates(random: Random): List<Pair<Int, Question>> {
        val out = mutableListOf<Pair<Int, Question>>()

        // 1. Place words: on, under, near, above with drawn 2-emoji picture
        val spatialScenes = listOf(
            Triple("cat", "🐱", "box" to "📦"),
            Triple("apple", "🍎", "chair" to "🪑"),
            Triple("ball", "⚽", "bed" to "🛏️"),
            Triple("bird", "🐦", "tree" to "🌳"),
            Triple("dog", "🐶", "house" to "🏠"),
            Triple("star", "⭐", "cloud" to "☁️")
        )
        val relations = listOf("on", "under", "near", "above")
        for ((subjName, subjEmoji, anchorPair) in spatialScenes) {
            val (_, anchorEmoji) = anchorPair
            for (rel in relations) {
                val tier = if (rel == "on" || rel == "under") 0 else 1
                val wrongs = relations.filter { it != rel }
                out += tier to Question(
                    prompt = "Where is the $subjName?",
                    options = listOf(rel) + wrongs,
                    correctIndex = 0,
                    questionType = QuestionType.SPATIAL_RELATION,
                    visual = QuestionVisual.SpatialRelation(
                        subjectEmoji = subjEmoji,
                        anchorEmoji = anchorEmoji,
                        relation = rel
                    )
                )
            }
        }

        // 2. Ordinal numbers first..tenth with OrdinalRow
        val rowPool = listOf("🐱", "🐶", "🐟", "🐸", "🐢", "🦀", "🦆", "🐝", "🦉", "🦁")
        for (pos in 1..10) {
            val tier = if (pos <= 5) 0 else 1
            val shuffledRow = rowPool.shuffled(random)
            val targetEmoji = shuffledRow[pos - 1]
            val wrongEmojis = shuffledRow.filter { it != targetEmoji }.shuffled(random).take(3)
            out += tier to Question(
                prompt = "Which one is ${ordinalWords[pos - 1]}?",
                options = listOf(targetEmoji) + wrongEmojis,
                correctIndex = 0,
                questionType = QuestionType.ORDINAL_ROW,
                visual = QuestionVisual.OrdinalRow(shuffledRow)
            )
        }

        // 3. Weather picture -> word
        for (item in weatherPool) {
            val wrongs = weatherPool.filter { it.word != item.word }.shuffled(random).take(3).map { it.word }
            out += item.tier to Question(
                prompt = "How is the weather?",
                options = listOf(item.word) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(item.emoji)
            )
        }

        // 4. Rhyming words
        for (spec in rhymeSpecs) {
            val wrongCandidates = (animalPool + homePool + schoolPool)
                .map { it.word }
                .filter { it != spec.word && it != spec.rhyme && it.lastOrNull() != spec.rhyme.lastOrNull() }
                .distinct()
                .shuffled(random)
                .take(3)
            out += spec.tier to Question(
                prompt = "Rhymes with ${spec.word}?",
                options = listOf(spec.rhyme) + wrongCandidates,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(spec.emoji)
            )
        }

        // 5. Compound words
        for (spec in compoundSpecs) {
            val wrongs = compoundSpecs.filter { it.full != spec.full }.shuffled(random).take(3).map { it.full }
            out += spec.tier to Question(
                prompt = "${spec.first} + ${spec.second} = ?",
                options = listOf(spec.full) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(spec.emoji)
            )

            val wrongParts = compoundSpecs.filter { it.second != spec.second }.shuffled(random).take(3).map { it.second }
            out += 1 to Question(
                prompt = "${spec.first} + ___ = ${spec.full}",
                options = listOf(spec.second) + wrongParts,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(spec.emoji)
            )
        }

        return out
    }

    private fun buildRound6ReviewCandidates(
        questionIndexInRound: Int,
        random: Random
    ): List<Pair<Int, Question>> {
        // Mixed review from Rounds 1..5: index 5 -> tier 1 items, index 6..7 -> tier 2 items
        val targetTier = if (questionIndexInRound == 5) 1 else 2
        val combined = buildList {
            for (r in 1..5) {
                addAll(candidatesFor(r, questionIndexInRound, random))
            }
        }
        val matchingTier = combined.filter { it.first == targetTier }
        return if (matchingTier.isNotEmpty()) matchingTier else combined
    }
}

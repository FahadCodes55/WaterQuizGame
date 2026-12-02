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
        val tier: Int = 0,
        val clue: String = ""
    )

    private data class ColorSpec(
        val name: String,
        val hex: Long,
        val tier: Int,
        val clue: String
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
        val wrongs: List<String>,
        val clue: String
    )

    private data class OppositeSpec(
        val word: String,
        val opposite: String,
        val emoji: String,
        val wrongs: List<String>,
        val tier: Int,
        val clue: String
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
        VocabItem("apple", "🍎", "food", 0, "Crunchy round red fruit from trees."),
        VocabItem("banana", "🍌", "food", 0, "Long curved yellow fruit you peel."),
        VocabItem("orange", "🍊", "food", 0, "Juicy round citrus fruit named for its colour."),
        VocabItem("pear", "🍐", "food", 0, "Sweet green fruit shaped like a teardrop."),
        VocabItem("grapes", "🍇", "food", 0, "Tiny round purple berries growing in bunches."),
        VocabItem("egg", "🥚", "food", 0, "Oval breakfast food with a shell."),
        VocabItem("bread", "🍞", "food", 0, "Soft baked loaf used to make toast."),
        VocabItem("cake", "🍰", "food", 0, "Sweet baked slice for birthdays."),
        VocabItem("pizza", "🍕", "food", 0, "Round cheesy slice baked in an oven."),
        VocabItem("carrot", "🥕", "food", 1, "Crunchy bright orange root rabbits love."),
        VocabItem("cheese", "🧀", "food", 1, "Yellow dairy block made from milk."),
        VocabItem("cherries", "🍒", "food", 1, "Pair of tiny bright red fruits on stems."),
        VocabItem("pineapple", "🍍", "food", 1, "Spiky tropical fruit with sweet yellow insides."),
        VocabItem("mango", "🥭", "food", 1, "Sweet tropical fruit with a big flat stone."),
        VocabItem("tomato", "🍅", "food", 1, "Juicy round red garden food used in sauce."),
        VocabItem("potato", "🥔", "food", 2, "Brown bumpy vegetable used to make chips."),
        VocabItem("onion", "🧅", "food", 2, "Layered round bulb used for cooking."),
        VocabItem("rice", "🍚", "food", 2, "Tiny white steamed grains in a bowl."),
        VocabItem("soup", "🍲", "food", 2, "Warm liquid meal eaten with a spoon."),
        VocabItem("sandwich", "🥪", "food", 2, "Filling tucked neatly between slices of toast.")
    )

    private val drinkPool = listOf(
        VocabItem("milk", "🥛", "drink", 0, "White creamy drink from cows."),
        VocabItem("juice", "🧃", "drink", 0, "Sweet fruit drink inside a box."),
        VocabItem("water", "💧", "drink", 1, "Clear cool drop that quenches thirst.")
    )

    private val schoolPool = listOf(
        VocabItem("book", "📖", "school", 0, "Open pages full of stories to read."),
        VocabItem("pencil", "✏️", "school", 0, "Wooden writing tool with an eraser tip."),
        VocabItem("pen", "🖊️", "school", 0, "Writes neatly using smooth ink."),
        VocabItem("bag", "🎒", "school", 0, "Worn on your shoulders to carry supplies."),
        VocabItem("scissors", "✂️", "school", 1, "Two blades used safely to cut paper."),
        VocabItem("ruler", "📏", "school", 1, "Straight flat strip for measuring length."),
        VocabItem("crayon", "🖍️", "school", 1, "Colorful wax stick for drawing pictures."),
        VocabItem("notebook", "📓", "school", 2, "Spiral pad with blank lined sheets."),
        VocabItem("paintbrush", "🖌️", "school", 2, "Soft bristles dipped into art colours."),
        VocabItem("paperclip", "📎", "school", 2, "Bent metal loop holding sheets together.")
    )

    private val clothesPool = listOf(
        VocabItem("hat", "🎩", "clothes", 0, "Worn right on top of your head."),
        VocabItem("shirt", "👕", "clothes", 0, "Covers your chest and arms."),
        VocabItem("shoe", "👟", "clothes", 0, "Worn on your foot with laces."),
        VocabItem("socks", "🧦", "clothes", 0, "Soft cosy pair worn inside trainers."),
        VocabItem("dress", "👗", "clothes", 1, "One-piece outfit with a skirt."),
        VocabItem("coat", "🧥", "clothes", 1, "Warm outer layer for chilly days."),
        VocabItem("pants", "👖", "clothes", 1, "Denim trousers covering both legs."),
        VocabItem("gloves", "🧤", "clothes", 2, "Keep your fingers warm in snow."),
        VocabItem("scarf", "🧣", "clothes", 2, "Wrapped around your neck in winter."),
        VocabItem("glasses", "🕶️", "clothes", 2, "Frames resting on your nose to shield eyes.")
    )

    private val bodyPool = listOf(
        VocabItem("eye", "👁️", "body", 0, "Helps you see colors and shapes."),
        VocabItem("ear", "👂", "body", 0, "Listens to music and voices."),
        VocabItem("nose", "👃", "body", 0, "Smells flowers and fresh cookies."),
        VocabItem("mouth", "👄", "body", 0, "Used to speak, smile, and eat."),
        VocabItem("hand", "✋", "body", 1, "Has five fingers for waving."),
        VocabItem("foot", "🦶", "body", 1, "Stands on the ground with five toes."),
        VocabItem("tooth", "🦷", "body", 1, "White shiny part inside your mouth for chewing."),
        VocabItem("arm", "💪", "body", 2, "Connects your shoulder to your wrist."),
        VocabItem("leg", "🦵", "body", 2, "Helps you walk, run, and jump.")
    )

    private val homePool = listOf(
        VocabItem("bed", "🛏️", "home", 0, "Soft place with pillows for sleeping."),
        VocabItem("chair", "🪑", "home", 0, "Four legs and a seat for sitting."),
        VocabItem("door", "🚪", "home", 0, "Swings open so you can enter a room."),
        VocabItem("key", "🔑", "home", 0, "Turns inside a lock to open up."),
        VocabItem("lamp", "💡", "home", 1, "Shines bright light in a dark room."),
        VocabItem("clock", "🕰️", "home", 1, "Shows the hours and minutes of the day."),
        VocabItem("sofa", "🛋️", "home", 1, "Long comfy couch in the living room."),
        VocabItem("bath", "🛁", "home", 1, "Deep tub filled with warm soapy water."),
        VocabItem("window", "🪟", "home", 2, "Glass pane letting sunshine inside."),
        VocabItem("plate", "🍽️", "home", 2, "Round dish holding your dinner."),
        VocabItem("spoon", "🥄", "home", 2, "Scoops up warm cereal or soup."),
        VocabItem("house", "🏠", "home", 2, "Building with a roof where families live.")
    )

    private val colorPool = listOf(
        ColorSpec("red", 0xFFE53935, 0, "Like a ripe strawberry or fire engine."),
        ColorSpec("blue", 0xFF1E88E5, 0, "Like deep ocean waves or clear daytime sky."),
        ColorSpec("green", 0xFF43A047, 0, "Like fresh meadow grass and leaves."),
        ColorSpec("yellow", 0xFFFDD835, 0, "Like sunny beams or ripe lemons."),
        ColorSpec("orange", 0xFFFB8C00, 1, "Warm mix between sunny gold and strawberry."),
        ColorSpec("purple", 0xFF8E24AA, 1, "Like plump grapes or plums."),
        ColorSpec("pink", 0xFFEC407A, 1, "Soft rose shade like coral petals."),
        ColorSpec("brown", 0xFF795548, 1, "Like rich chocolate or tree bark."),
        ColorSpec("black", 0xFF212121, 2, "Dark like a midnight shadow."),
        ColorSpec("white", 0xFFFFFFFF, 2, "Bright and clean like fresh snow."),
        ColorSpec("grey", 0xFF9E9E9E, 2, "Soft cloudy shade between dark and light.")
    )

    private val actionPool = listOf(
        VocabItem("run", "🏃", "action", 0, "Move fast using quick legs."),
        VocabItem("swim", "🏊", "action", 0, "Glide across the pool using arms and legs."),
        VocabItem("sleep", "😴", "action", 0, "Close your eyes and dream quietly."),
        VocabItem("read", "📖", "action", 0, "Look at pages to follow a story."),
        VocabItem("dance", "💃", "action", 1, "Move happily to music beats."),
        VocabItem("sing", "🎤", "action", 1, "Make musical tunes with your voice."),
        VocabItem("jump", "🤸", "action", 1, "Leap up off the floor into the air."),
        VocabItem("draw", "🎨", "action", 1, "Create pictures using art supplies."),
        VocabItem("write", "✍️", "action", 2, "Form letters and words with a pen."),
        VocabItem("walk", "🚶", "action", 2, "Stroll step by step at a calm pace."),
        VocabItem("clap", "👏", "action", 2, "Tap both hands together to cheer.")
    )

    private val feelingPool = listOf(
        VocabItem("happy", "😊", "feeling", 0, "Big bright cheerful smile."),
        VocabItem("sad", "😢", "feeling", 0, "Tears falling when upset."),
        VocabItem("angry", "😠", "feeling", 0, "Frowning eyebrows when mad."),
        VocabItem("sleepy", "😴", "feeling", 1, "Yawning and ready for bed."),
        VocabItem("scared", "😱", "feeling", 1, "Wide eyes from a sudden fright."),
        VocabItem("excited", "🤩", "feeling", 1, "Starry eyes bursting with joy."),
        VocabItem("surprised", "😮", "feeling", 2, "Open mouth at an unexpected shock."),
        VocabItem("sick", "🤒", "feeling", 2, "Unwell with a fever thermometer.")
    )

    private val weatherPool = listOf(
        VocabItem("sunny", "☀️", "weather", 0, "Warm bright golden rays shining down."),
        VocabItem("rainy", "🌧️", "weather", 0, "Water drops falling from dark clouds."),
        VocabItem("cloudy", "☁️", "weather", 0, "Fluffy grey puffs covering the sky."),
        VocabItem("snowy", "❄️", "weather", 1, "Chilly white icy flakes drifting down."),
        VocabItem("windy", "💨", "weather", 1, "Strong blowing gusts across the air."),
        VocabItem("stormy", "⛈️", "weather", 2, "Lightning bolts flashing with heavy rain."),
        VocabItem("rainbow", "🌈", "weather", 2, "Colorful arch shining after showers.")
    )

    private val animalPool = listOf(
        VocabItem("cat", "🐱", "animal", 0, "Furry whisker pet that meows."),
        VocabItem("dog", "🐶", "animal", 0, "Friendly floppy-eared pet that barks."),
        VocabItem("fish", "🐟", "animal", 0, "Swims through water with fins."),
        VocabItem("duck", "🦆", "animal", 0, "Paddles on ponds and quacks."),
        VocabItem("frog", "🐸", "animal", 0, "Green jumper living near lily pads."),
        VocabItem("crab", "🦀", "animal", 1, "Walks sideways with two snappy claws."),
        VocabItem("turtle", "🐢", "animal", 1, "Swims slowly with a patterned shell."),
        VocabItem("whale", "🐳", "animal", 1, "Huge blue sea giant that spouts water."),
        VocabItem("bee", "🐝", "animal", 1, "Striped flyer buzzing near flowers."),
        VocabItem("owl", "🦉", "animal", 2, "Night bird with big round eyes."),
        VocabItem("lion", "🦁", "animal", 2, "Big golden cat with a fluffy mane."),
        VocabItem("dolphin", "🐬", "animal", 2, "Smart grey sea swimmer that leaps waves.")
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
        IrregularPluralSpec("child", "children", "🧒", listOf("childs", "childes", "child"), "This special plural adds -ren at the end."),
        IrregularPluralSpec("foot", "feet", "🦶", listOf("foots", "feets", "foot"), "Change the middle vowels instead of adding s."),
        IrregularPluralSpec("tooth", "teeth", "🦷", listOf("tooths", "teeths", "tooth"), "Swap the middle vowels instead of adding s."),
        IrregularPluralSpec("mouse", "mice", "🐭", listOf("mouses", "mices", "mouse"), "This tricky word changes inside without adding s."),
        IrregularPluralSpec("man", "men", "👨", listOf("mans", "mens", "man"), "Swap the middle vowel instead of adding s."),
        IrregularPluralSpec("woman", "women", "👩", listOf("womans", "womens", "woman"), "Change the middle vowel instead of adding s.")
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
        OppositeSpec("big", "small", "🐘", listOf("loud", "green", "heavy"), 0, "Think of a tiny size like an ant."),
        OppositeSpec("hot", "cold", "🔥", listOf("sweet", "fast", "tall"), 0, "Think of ice and chilly snow."),
        OppositeSpec("up", "down", "⬆️", listOf("near", "open", "wide"), 0, "Point toward the floor."),
        OppositeSpec("happy", "sad", "😊", listOf("soft", "pink", "round"), 0, "How you feel when crying."),
        OppositeSpec("open", "close", "🚪", listOf("bright", "clean", "kind"), 1, "Shut the door tight."),
        OppositeSpec("fast", "slow", "🐆", listOf("high", "warm", "loud"), 1, "Like a creeping snail."),
        OppositeSpec("tall", "short", "🦒", listOf("wide", "soft", "full"), 1, "Closer to the ground."),
        OppositeSpec("day", "night", "☀️", listOf("noon", "wind", "warm"), 1, "When stars and moon come out."),
        OppositeSpec("wet", "dry", "💧", listOf("cold", "fast", "soft"), 2, "With zero water drops left."),
        OppositeSpec("clean", "dirty", "🧼", listOf("shiny", "neat", "bright"), 2, "Covered in mud or dust."),
        OppositeSpec("full", "empty", "🥛", listOf("heavy", "round", "sweet"), 2, "Nothing left inside the cup."),
        OppositeSpec("light", "dark", "💡", listOf("clear", "sunny", "loud"), 2, "With every lamp switched off.")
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
                visual = QuestionVisual.SingleEmoji(item.emoji),
                clue = "Say '${item.word}' out loud and check its very beginning letter."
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
                questionType = QuestionType.TEXT_ONLY,
                clue = "Match the lowercase shape for capital $upper."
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
                questionType = QuestionType.TEXT_ONLY,
                clue = "Match the uppercase shape for lowercase $lower."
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
                visual = QuestionVisual.SingleEmoji(spec.emoji),
                clue = "Look at this picture and sound out the blank spot."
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
                questionType = QuestionType.TEXT_ONLY,
                clue = "Sing the alphabet song starting from $ch to hear what follows."
            )
        }

        // 5. Vowel vs consonant (Tier 2)
        for (v in vowels) {
            val wrongConsonants = consonants.shuffled(random).take(3).map { it.uppercaseChar().toString() }
            out += 2 to Question(
                prompt = "Which is a vowel?",
                options = listOf(v.uppercaseChar().toString()) + wrongConsonants,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY,
                clue = "Vowels are open mouth sounds, not blocked by tongue or lips."
            )
        }
        repeat(8) {
            val c = consonants[random.nextInt(consonants.size)]
            val wrongVowels = vowels.shuffled(random).take(3).map { it.uppercaseChar().toString() }
            out += 2 to Question(
                prompt = "Which is a consonant?",
                options = listOf(c.uppercaseChar().toString()) + wrongVowels,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY,
                clue = "Pick the letter that is NOT one of the five open vowel sounds."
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
                visual = QuestionVisual.SingleEmoji(spec.emoji),
                clue = "Say the picture word slowly and listen to its opening blend."
            )

            val otherDigraphWords = digraphSpecs
                .filter { it.digraph != spec.digraph }
                .map { it.word }
            val wrongWords = (otherDigraphWords + nonDigraphWords).distinct().shuffled(random).take(3)
            out += 2 to Question(
                prompt = "Starts with '${spec.digraph}' sound?",
                options = listOf(spec.word) + wrongWords,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY,
                clue = "Say each choice out loud and listen for the '${spec.digraph}' opening."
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
                visual = QuestionVisual.SingleEmoji(item.emoji),
                clue = item.clue
            )

            // Word -> picture (emoji bubbles)
            val wrongEmojis = schoolPool.filter { it.word !in excluded }.shuffled(random).take(3).map { it.emoji }
            out += maxOf(1, item.tier) to Question(
                prompt = "Which picture is ${item.word}?",
                options = listOf(item.emoji) + wrongEmojis,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY,
                clue = item.clue
            )
        }

        for (item in clothesPool) {
            val wrongs = clothesPool.filter { it.word != item.word }.shuffled(random).take(3).map { it.word }
            out += item.tier to Question(
                prompt = "What is this?",
                options = listOf(item.word) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(item.emoji),
                clue = item.clue
            )

            val wrongEmojis = clothesPool.filter { it.word != item.word }.shuffled(random).take(3).map { it.emoji }
            out += maxOf(1, item.tier) to Question(
                prompt = "Which picture is ${item.word}?",
                options = listOf(item.emoji) + wrongEmojis,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY,
                clue = item.clue
            )
        }

        // 2. What we use to cut / draw / write / measure / carry books (Tier 1)
        val toolUses = listOf(
            listOf("What cuts paper?", "scissors", "Two blades that snip cleanly.", "ruler", "crayon", "bag"),
            listOf("What measures length?", "ruler", "Marked with numbers and lines.", "scissors", "crayon", "bag"),
            listOf("What writes on paper?", "pencil", "Wooden stick with a graphite point.", "scissors", "ruler", "bag"),
            listOf("What colours pictures?", "crayon", "Bright wax stick in an art box.", "scissors", "ruler", "paperclip"),
            listOf("What carries school books?", "bag", "Worn on your back to school.", "scissors", "ruler", "crayon"),
            listOf("What do we read?", "book", "Has printed pages and a cover.", "scissors", "ruler", "paperclip"),
            listOf("What paints a picture?", "paintbrush", "Dip its soft tip into wet colour.", "scissors", "ruler", "paperclip"),
            listOf("What holds papers together?", "paperclip", "Small bent wire loop.", "scissors", "crayon", "bag")
        )
        for (spec in toolUses) {
            out += 1 to Question(
                prompt = spec[0],
                options = listOf(spec[1], spec[3], spec[4], spec[5]),
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY,
                clue = spec[2]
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
                visual = QuestionVisual.ColorCircle(color.name, color.hex),
                clue = color.clue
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
                visual = QuestionVisual.CountingGrid(emoji, count),
                clue = "Tap and count each picture from top left to bottom right."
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
                questionType = QuestionType.TEXT_ONLY,
                clue = "Count slowly from start up to $word to match the digits."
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
                visual = QuestionVisual.SingleEmoji(item.emoji),
                clue = item.clue
            )
        }

        for (item in homePool) {
            val wrongs = homePool.filter { it.word != item.word }.shuffled(random).take(3).map { it.word }
            out += item.tier to Question(
                prompt = "What is this?",
                options = listOf(item.word) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(item.emoji),
                clue = item.clue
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
                visual = QuestionVisual.SingleEmoji(item.emoji),
                clue = item.clue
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
                questionType = QuestionType.TEXT_ONLY,
                clue = "Pick something tasty that goes on your plate."
            )
        }

        val nonDrinkItems = listOf("bread", "chair", "pencil", "hat", "book", "shoe", "clock", "apple")
        for (drink in drinkPool) {
            val wrongs = nonDrinkItems.shuffled(random).take(3)
            out += 1 to Question(
                prompt = "Which do we drink?",
                options = listOf(drink.word) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY,
                clue = "Pick the liquid you pour into a cup."
            )
        }

        // 3. Rooms in the home: Where do we sleep / cook / wash? (Tier 1)
        val rooms = listOf("bedroom", "kitchen", "bathroom", "living room")
        val roomQuestions = listOf(
            Triple("Where do we sleep?", "bedroom", "Room named after where you rest at night."),
            Triple("Where is our bed?", "bedroom", "Room where you go to sleep."),
            Triple("Where do we cook?", "kitchen", "Room with a stove, sink, and pots."),
            Triple("Where do we bake cake?", "kitchen", "Room with an oven and fridge."),
            Triple("Where is the bath?", "bathroom", "Room with a tub and toothbrush."),
            Triple("Where do we brush teeth?", "bathroom", "Room where you wash your face and hands."),
            Triple("Where is the sofa?", "living room", "Cozy family space with soft seats."),
            Triple("Where do we watch TV?", "living room", "Main sitting space for family time.")
        )
        for ((prompt, answer, clue) in roomQuestions) {
            val wrongs = rooms.filter { it != answer }
            out += 1 to Question(
                prompt = prompt,
                options = listOf(answer) + wrongs,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY,
                clue = clue
            )
        }

        // 4. Body senses / functions (Tier 2)
        val bodyQuestions = listOf(
            listOf("Body part we hear with?", "ear", "Sits on the side of your head for sounds.", "eye", "nose", "foot"),
            listOf("Body part we see with?", "eye", "You blink this when looking around.", "ear", "nose", "hand"),
            listOf("Body part we smell with?", "nose", "Sniffs flowers in the middle of your face.", "eye", "ear", "foot"),
            listOf("Body part we taste with?", "mouth", "Holds your tongue and lips.", "ear", "nose", "hand"),
            listOf("Body part we walk with?", "foot", "Fits inside your shoe or sock.", "ear", "eye", "hand"),
            listOf("Body part we wave with?", "hand", "Has five fingers at the end of your arm.", "ear", "nose", "foot"),
            listOf("We chew food with?", "tooth", "Hard white piece inside your mouth.", "ear", "eye", "nose")
        )
        for (spec in bodyQuestions) {
            out += 2 to Question(
                prompt = spec[0],
                options = listOf(spec[1], spec[3], spec[4], spec[5]),
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY,
                clue = spec[2]
            )
        }

        // 5. Odd one out across distinct categories (Tier 2)
        val categoryGroups = listOf(
            "tasty fruit" to listOf("apple", "banana", "mango", "pear", "grapes", "orange"),
            "home furniture" to listOf("chair", "bed", "sofa", "table", "lamp", "door"),
            "clothes" to listOf("hat", "shirt", "coat", "socks", "shoe", "dress"),
            "school items" to listOf("book", "pencil", "ruler", "crayon", "bag", "scissors"),
            "body parts" to listOf("eye", "ear", "nose", "mouth", "hand", "foot")
        )
        for (i in categoryGroups.indices) {
            val (groupName, major) = categoryGroups[i]
            val minor = categoryGroups[(i + 1) % categoryGroups.size].second
            repeat(3) {
                val sameThree = major.shuffled(random).take(3)
                val odd = minor.random(random)
                out += 2 to Question(
                    prompt = "Which is the odd one?",
                    options = listOf(odd) + sameThree,
                    correctIndex = 0,
                    questionType = QuestionType.TEXT_ONLY,
                    clue = "Three choices are $groupName; pick the one that isn't."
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
                visual = QuestionVisual.SingleEmoji(emoji),
                clue = "Add one letter at the end of $singular for more than one."
            )
        }

        // 2. a / an selection (Tier 0 & Tier 1)
        for ((word, emoji) in anNouns) {
            out += 0 to Question(
                prompt = "Pick the right one:",
                options = listOf("an $word", "a $word", "an ${word}s", "a ${word}s"),
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(emoji),
                clue = "Listen to the first sound: vowel (a, e, i, o, u) or consonant?"
            )
            val wrongsConsonant = aNouns.shuffled(random).take(3).map { it.first }
            out += 1 to Question(
                prompt = "Which needs 'an'?",
                options = listOf(word) + wrongsConsonant,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY,
                clue = "Pick the word starting with an open vowel sound."
            )
        }
        for ((word, emoji) in aNouns) {
            out += 0 to Question(
                prompt = "Pick the right one:",
                options = listOf("a $word", "an $word", "a ${word}s", "an ${word}s"),
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(emoji),
                clue = "Listen to the first sound: vowel (a, e, i, o, u) or consonant?"
            )
            val wrongsVowel = anNouns.shuffled(random).take(3).map { it.first }
            out += 1 to Question(
                prompt = "Which needs 'a'?",
                options = listOf(word) + wrongsVowel,
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY,
                clue = "Pick the word starting with a consonant sound."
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
                    visual = QuestionVisual.SingleEmoji(emoji),
                    clue = "More than one item uses the plural helper verb."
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
                visual = QuestionVisual.SingleEmoji(emoji),
                clue = "Just one single item uses the singular helper verb."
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
                visual = QuestionVisual.CountingGrid(emoji, count),
                clue = "Count the pictures, then use the plural form of $sing."
            )
        }

        // 5. Irregular plurals (Tier 2)
        for (spec in irregularPlurals) {
            out += 2 to Question(
                prompt = "One ${spec.singular}, two ___",
                options = listOf(spec.plural) + spec.wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(spec.emoji),
                clue = spec.clue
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
                visual = QuestionVisual.SingleEmoji(item.emoji),
                clue = item.clue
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
                visual = QuestionVisual.SingleEmoji(item.emoji),
                clue = item.clue
            )
        }

        // 3. Opposites (both directions)
        for (spec in oppositeSpecs) {
            out += spec.tier to Question(
                prompt = "Opposite of ${spec.word}?",
                options = listOf(spec.opposite) + spec.wrongs,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(spec.emoji),
                clue = spec.clue
            )
        }

        // 4. "I can ___" / "I can't ___" sensible choices (Tier 1)
        val canPrompts = listOf(
            listOf("I can ___.", "swim in water", "Think of something kids really do in a pool.", "fly like birds", "live on Mars", "lift a bus"),
            listOf("I can ___.", "run and play", "Pick a real everyday playground activity.", "fly in clouds", "eat big rocks", "breathe lava"),
            listOf("I can't ___.", "fly in the sky", "Pick something people cannot do without wings.", "clap my hands", "walk to school", "smile happily"),
            listOf("I can't ___.", "lift a car", "Pick something way too heavy for hands.", "read a book", "sing a song", "jump up high"),
            listOf("A fish can ___.", "swim", "How creatures with fins move underwater.", "fly", "read", "drive"),
            listOf("A bird can ___.", "fly", "How winged animals soar through air.", "drive", "cook", "read"),
            listOf("A frog can't ___.", "fly", "Frogs hop and paddle, without wings.", "jump", "swim", "hop"),
            listOf("A turtle can't ___.", "fly", "Turtles have heavy shells and zero wings.", "swim", "walk", "hide")
        )
        for (spec in canPrompts) {
            out += 1 to Question(
                prompt = spec[0],
                options = listOf(spec[1], spec[3], spec[4], spec[5]),
                correctIndex = 0,
                questionType = QuestionType.TEXT_ONLY,
                clue = spec[2]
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
                visual = QuestionVisual.SingleEmoji(emoji),
                clue = "With '$pronoun', add -s to the everyday action word."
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
                val placeClue = when (rel) {
                    "on" -> "Check if the $subjName rests right at the top surface."
                    "under" -> "Check if the $subjName is tucked below the object."
                    "near" -> "Check if the $subjName sits closely beside it."
                    else -> "Check if the $subjName floats higher up in space."
                }
                out += tier to Question(
                    prompt = "Where is the $subjName?",
                    options = listOf(rel) + wrongs,
                    correctIndex = 0,
                    questionType = QuestionType.SPATIAL_RELATION,
                    visual = QuestionVisual.SpatialRelation(
                        subjectEmoji = subjEmoji,
                        anchorEmoji = anchorEmoji,
                        relation = rel
                    ),
                    clue = placeClue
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
                visual = QuestionVisual.OrdinalRow(shuffledRow),
                clue = "Count carefully from the left starting with first."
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
                visual = QuestionVisual.SingleEmoji(item.emoji),
                clue = item.clue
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
                visual = QuestionVisual.SingleEmoji(spec.emoji),
                clue = "Say '${spec.word}' out loud and match the ending sound."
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
                visual = QuestionVisual.SingleEmoji(spec.emoji),
                clue = "Join both small words together to form one compound word."
            )

            val wrongParts = compoundSpecs.filter { it.second != spec.second }.shuffled(random).take(3).map { it.second }
            out += 1 to Question(
                prompt = "${spec.first} + ___ = ${spec.full}",
                options = listOf(spec.second) + wrongParts,
                correctIndex = 0,
                questionType = QuestionType.PICTURE_SINGLE,
                visual = QuestionVisual.SingleEmoji(spec.emoji),
                clue = "Remove '${spec.first}' from '${spec.full}' to find the rest."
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

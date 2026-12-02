package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual

internal object EnglishHardRounds1To2 {

    private fun pic(
        emoji: String,
        prompt: String,
        answer: String,
        w1: String,
        w2: String,
        w3: String,
        clue: String
    ): Pair<Int, Question> =
        0 to Question(
            prompt = prompt,
            options = listOf(answer, w1, w2, w3),
            correctIndex = 0,
            clue = clue,
            questionType = QuestionType.PICTURE_SINGLE,
            visual = QuestionVisual.SingleEmoji(emoji)
        )

    private fun icon(
        kind: String,
        prompt: String,
        answer: String,
        w1: String,
        w2: String,
        w3: String,
        clue: String
    ): Pair<Int, Question> =
        0 to Question(
            prompt = prompt,
            options = listOf(answer, w1, w2, w3),
            correctIndex = 0,
            clue = clue,
            questionType = QuestionType.WEATHER_NATURE_ICON,
            visual = QuestionVisual.WeatherNatureIcon(kind)
        )

    private fun def(
        tier: Int,
        prompt: String,
        answer: String,
        w1: String,
        w2: String,
        w3: String,
        clue: String
    ): Pair<Int, Question> =
        tier to Question(
            prompt = prompt,
            options = listOf(answer, w1, w2, w3),
            correctIndex = 0,
            clue = clue,
            questionType = QuestionType.WORD_DEFINITION
        )

    private fun buildWord(
        tier: Int,
        prompt: String,
        answer: String,
        w1: String,
        w2: String,
        w3: String,
        clue: String
    ): Pair<Int, Question> =
        tier to Question(
            prompt = prompt,
            options = listOf(answer, w1, w2, w3),
            correctIndex = 0,
            clue = clue,
            questionType = QuestionType.WORD_BUILDING
        )

    private fun odd(
        tier: Int,
        answer: String,
        o1: String,
        o2: String,
        o3: String,
        clue: String,
        prompt: String = "Which word does not belong?"
    ): Pair<Int, Question> =
        tier to Question(
            prompt = prompt,
            options = listOf(answer, o1, o2, o3),
            correctIndex = 0,
            clue = clue,
            questionType = QuestionType.ODD_ONE_OUT
        )

    private fun blank(
        tier: Int,
        prompt: String,
        answer: String,
        w1: String,
        w2: String,
        w3: String,
        clue: String
    ): Pair<Int, Question> =
        tier to Question(
            prompt = prompt,
            options = listOf(answer, w1, w2, w3),
            correctIndex = 0,
            clue = clue,
            questionType = QuestionType.FILL_BLANK
        )

    private fun sent(
        right: String,
        w1: String,
        w2: String,
        w3: String,
        clue: String
    ): Pair<Int, Question> =
        2 to Question(
            prompt = "Choose the correct sentence:",
            options = listOf(right, w1, w2, w3),
            correctIndex = 0,
            clue = clue,
            questionType = QuestionType.CORRECT_SENTENCE
        )

    private fun transform(
        prompt: String,
        right: String,
        w1: String,
        w2: String,
        w3: String,
        clue: String
    ): Pair<Int, Question> =
        2 to Question(
            prompt = prompt,
            options = listOf(right, w1, w2, w3),
            correctIndex = 0,
            clue = clue,
            questionType = QuestionType.TRANSFORMATION
        )

    private fun read(
        passageAndQuestion: String,
        answer: String,
        w1: String,
        w2: String,
        w3: String,
        clue: String
    ): Pair<Int, Question> =
        2 to Question(
            prompt = passageAndQuestion,
            options = listOf(answer, w1, w2, w3),
            correctIndex = 0,
            clue = clue,
            questionType = QuestionType.MINI_READING
        )

    // =========================================================================
    // ROUND 1: My world and Sport (44 questions: 12 Tier 0, 16 Tier 1, 16 Tier 2)
    // =========================================================================
    val round1: List<Pair<Int, Question>> = listOf(
        // --- Tier 0 (12 easy) ---
        pic("🎾", "Which sport equipment hits the ball?", "racket", "helmet", "whistle", "compass", "Has strings and a handle for striking balls."),
        pic("🧭", "Which tool helps map readers find north?", "compass", "racket", "goggles", "trophy", "Has a magnetic needle pointing north."),
        pic("🥗", "Which meal gives vitamins from fresh greens?", "salad", "biscuit", "soda", "candy", "Crisp bowl of raw vegetables and greens."),
        pic("🥽", "Which gear keeps pool water out of eyes?", "goggles", "shin pads", "trainers", "gloves", "Clear eyepieces strapped tightly around your head."),
        def(0, "Feeling worried before a big test:", "anxious", "thrilled", "relieved", "proud", "Means nervous and uneasy about what is next."),
        def(0, "Feeling super excited and joyful:", "thrilled", "furious", "nervous", "exhausted", "Means bursting with excitement and joy."),
        def(0, "Feeling very angry about something unfair:", "furious", "calm", "relieved", "cheerful", "Strong feeling word meaning full of rage."),
        def(0, "Feeling calm after bad news turns good:", "relieved", "furious", "anxious", "confused", "Worry melts away and you breathe easily."),
        odd(0, "atlas", "anxious", "thrilled", "relieved", "Three are emotions. One is a book of maps."),
        odd(0, "degree", "tennis", "cycling", "swimming", "Three are active sports. One measures map lines."),
        odd(0, "helmet", "lungs", "muscles", "skeleton", "Three are parts inside the body. One is gear."),
        buildWord(0, "Noun from the adjective 'kind':", "kindness", "kindly", "kinder", "kindest", "Add -ness to turn the trait into a noun."),

        // --- Tier 1 (16 medium) ---
        buildWord(1, "Noun from the adjective 'brave':", "bravery", "bravely", "braver", "bravest", "Drop e and add -ery to name the quality."),
        buildWord(1, "Adjective from the noun 'strength':", "strong", "strongly", "strongest", "strengthen", "Pick the root describing word here."),
        buildWord(1, "Noun from the adjective 'honest':", "honesty", "honestly", "honester", "dishonest", "Add -y to turn the trait into a noun."),
        buildWord(1, "Adjective from the noun 'energy':", "energetic", "energize", "energetically", "energies", "Ends in -etic to describe lively people."),
        def(1, "Number pair showing an exact map spot:", "coordinates", "equator", "stadium", "trophy", "Written as two numbers like (40°N, 12°W)."),
        def(1, "Two lines that stay the same distance apart:", "parallel", "curved", "crossed", "vertical", "Like straight train tracks that never meet."),
        def(1, "The northernmost or southernmost Earth point:", "pole", "degree", "border", "island", "Think of Arctic or Antarctic top and bottom."),
        def(1, "Mineral that builds strong bones and teeth:", "calcium", "sugar", "oxygen", "vinegar", "Dairy milk is famous for carrying this mineral."),
        def(1, "Organs inside your chest that breathe air:", "lungs", "knees", "elbows", "ankles", "Pair of spongy organs that fill when you inhale."),
        odd(1, "racket", "pole", "degree", "coordinates", "Three belong on maps. One is tennis gear."),
        odd(1, "protein", "stadium", "referee", "scoreboard", "Three belong to games. One is a food nutrient."),
        blank(1, "I have just ___ my lap.", "finished", "finish", "finishes", "finishing", "After 'have just', use the -ed past participle."),
        blank(1, "Maya has ___ three goals today.", "scored", "score", "scoring", "scores", "Present perfect uses 'has' plus past participle."),
        blank(1, "He took my water bottle ___ mistake.", "by", "on", "in", "at", "Short preposition paired with accidental mistake."),
        blank(1, "Sea turtles are ___ danger from plastic.", "in", "by", "on", "under", "Fixed phrase before 'danger' when at risk."),
        blank(1, "Our coach is ___ holiday this week.", "on", "by", "at", "with", "Fixed phrase used before 'holiday'."),

        // --- Tier 2 (16 hard) ---
        blank(2, "If it rains, we ___ inside.", "will stay", "stayed", "would stay", "staying", "First conditional result clause uses future modal + base verb."),
        blank(2, "You won't win ___ you practise daily.", "unless", "because", "although", "while", "Means 'if you do not' in one word."),
        blank(2, "You ___ wear a helmet when cycling.", "should", "mustn't", "need", "wouldn't", "Friendly safety advice uses this modal word."),
        blank(2, "Divers ___ touch wild coral reefs.", "mustn't", "need to", "should", "have to", "Strong warning NOT to harm living reefs."),
        blank(2, "Athletes ___ drink water to stay hydrated.", "need to", "mustn't", "shouldn't", "cannot", "Means it is essential for health (two words)."),
        sent("She has never visited the South Pole.", "She has never visit the South Pole.", "She never have visited the South Pole.", "She has never visiting the South Pole.", "Singular pronoun uses 'has', adverb, and -ed participle."),
        sent("If we leave early, we will arrive.", "If we will leave early, we arrive.", "If we left early, we will arrive.", "If we leaves early, we will arrive.", "Condition clause uses present tense; result uses future modal."),
        sent("You mustn't dive into shallow water.", "You mustn't to dive into shallow water.", "You don't must dive in shallow water.", "You mustn't diving into shallow water.", "Negative obligation pairs modal directly with base verb."),
        sent("Have you ever read coordinates on maps?", "Have you ever readed coordinates on maps?", "Has you ever read coordinates on maps?", "Have you ever reading coordinates on maps?", "Plural question helper pairs with unchanged irregular participle."),
        transform(
            "Rewrite using 'unless': If you don't stretch, you will ache.",
            "Unless you stretch, you will ache.",
            "Unless you don't stretch, you ache.",
            "Unless you stretched, you will ache.",
            "If unless you stretch, you will ache.",
            "Replace negative 'If' clause with positive verb after conjunction."
        ),
        transform(
            "Make present perfect: Sam (train) for six months.",
            "Sam has trained for six months.",
            "Sam have trained for six months.",
            "Sam has training for six months.",
            "Sam was train for six months.",
            "Singular name pairs present perfect helper with -ed verb."
        ),
        transform(
            "Give advice using 'should': Eat balanced meals daily.",
            "You should eat balanced meals daily.",
            "You should to eat balanced meals.",
            "You should eating balanced meals.",
            "You mustn't eat balanced meals daily.",
            "Advice modal takes plain base verb directly without 'to'."
        ),
        read(
            "Lena checked the compass before the hike. Dark clouds made her anxious at first. When sunlight broke through, she felt relieved.\nWhy was Lena relieved?",
            "Sunlight broke through",
            "She lost her compass",
            "It started snowing",
            "The hike ended early",
            "Look at sentence three for what changed."
        ),
        read(
            "Marco drinks milk for strong bones. He also stretches his leg muscles before running. His coach reminded him to rest enough.\nWhat strengthens Marco's bones?",
            "Drinking milk",
            "Skipping breakfast",
            "Running faster",
            "Lifting rocks",
            "Check sentence one for what strengthens bones."
        ),
        read(
            "Our map shows trails at forty degrees north. Two paths run parallel beside the river. Neither path crosses the steep cliff.\nHow do the paths run?",
            "Parallel beside the river",
            "Across the steep cliff",
            "Under the river bridge",
            "In opposite circles",
            "Check sentence two for their exact layout."
        ),
        read(
            "Tia dropped her racket by mistake before finals. Her teammate lent a spare one right away. Tia felt thrilled to finish the match.\nHow did Tia feel at the end?",
            "Thrilled",
            "Furious",
            "Anxious",
            "Bored",
            "Check the last sentence for Tia's final mood."
        )
    )

    // =========================================================================
    // ROUND 2: Living things and Inventions (44 questions: 12 Tier 0, 16 Tier 1, 16 Tier 2)
    // =========================================================================
    val round2: List<Pair<Int, Question>> = listOf(
        // --- Tier 0 (12 easy) ---
        icon("penguin", "Which flightless bird swims in icy seas?", "penguin", "eagle", "parrot", "sparrow", "Tuxedo-like polar bird built for icy swimming."),
        pic("🤖", "Which invention follows programmed tasks?", "robot", "fossil", "cactus", "coral", "Metal helper built and coded by engineers."),
        pic("🔋", "Which device stores power for gadgets?", "battery", "feather", "nectar", "pebble", "Cylinder or pack holding electrical charge."),
        pic("🪸", "What ocean structure shelters tiny reef fish?", "coral", "desert", "glacier", "meadow", "Colorful reef colony built by tiny sea polyps."),
        def(0, "An animal that hunts other animals for food:", "predator", "prey", "producer", "seedling", "Hunter at a higher level of a food chain."),
        def(0, "An animal hunted by another animal for food:", "prey", "predator", "inventor", "robot", "Creature caught by a hunter for dinner."),
        def(0, "The natural home where a species lives:", "habitat", "gadget", "engine", "circuit", "Forest, ocean, or desert home of wild creatures."),
        def(0, "Colors or patterns helping creatures hide safely:", "camouflage", "migration", "invention", "gravity", "Blending colors with leaves, sand, or snow."),
        odd(0, "battery", "penguin", "whale", "dolphin", "Three are marine animals. One powers gadgets."),
        odd(0, "coral", "sensor", "microchip", "keyboard", "Three are electronic parts. One lives underwater."),
        odd(0, "tablet", "nectar", "petal", "stem", "Three are flower parts. One is a digital device."),
        buildWord(0, "Person who creates a new machine (invent + -or):", "inventor", "inventist", "inventer", "inventions", "Check the exact -or spelling shown in brackets."),

        // --- Tier 1 (16 medium) ---
        def(1, "A plant that traps and digests small insects:", "carnivorous plant", "seaweed", "pine tree", "fern", "Uses sticky or snapping traps to eat bugs."),
        def(1, "First working model built to test a design:", "prototype", "habitat", "fossil", "food web", "Early test version before mass production."),
        def(1, "Living thing like algae that makes its own food:", "producer", "predator", "scavenger", "battery", "Starts the food chain using sunlight energy."),
        def(1, "Panel that turns sunlight into electricity:", "solar panel", "magnifying glass", "compass", "submarine", "Flat roof tiles catching sunbeams for power."),
        buildWord(1, "Someone who designs bridges and engines (design + -er):", "designer", "designor", "designist", "designed", "Check the exact -er suffix shown in brackets."),
        buildWord(1, "Compound noun for light + room/tower guiding ships:", "lighthouse", "lighthome", "glowtower", "sunhouse", "Tall coastal tower shining beams for ships."),
        odd(1, "pitcher plant", "solar panel", "microchip", "prototype", "Three are modern tech items. One eats bugs."),
        odd(1, "predator", "which", "where", "whose", "Three are relative clause question words."),
        blank(1, "Sea otters ___ crabs using flat stones.", "crack", "cracks", "cracking", "cracked", "Plural subject 'otters' takes base verb without -s."),
        blank(1, "A scientist ___ studies reefs works underwater.", "who", "which", "where", "when", "Relative pronoun for a person (like a scientist)."),
        blank(1, "This is the lab ___ engineers test robots.", "where", "who", "which", "whose", "Relative word pointing to a place (the lab)."),
        blank(1, "She built a drone ___ floats on water.", "that", "who", "where", "whom", "Relative pronoun for an object (like a drone)."),
        blank(1, "___ invented the first printing press?", "Who", "Which", "Where", "Whose", "Question word asking about a person."),
        blank(1, "You can ___ new words in a dictionary.", "look up", "give up", "set off", "put off", "Phrasal verb meaning search for information."),
        blank(1, "Never ___ when an experiment fails twice.", "give up", "look up", "set off", "turn down", "Phrasal verb meaning quit trying."),
        blank(1, "The explorers will ___ at sunrise.", "set off", "find out", "look up", "give up", "Phrasal verb meaning start a journey."),

        // --- Tier 2 (16 hard) ---
        blank(2, "Clean solar drones ___ replace noisy boats soon.", "will", "did", "was", "have", "Future prediction word before base verb 'replace'."),
        blank(2, "Researchers ___ out how octopuses open jars yesterday.", "found", "find", "will find", "finding", "Yesterday signals past simple of 'find'."),
        blank(2, "Thomas Edison ___ a practical electric bulb in 1879.", "tested", "tests", "will test", "testing", "The past year 1879 calls for -ed past simple."),
        blank(2, "___ robot arm is faster at sorting plastic?", "Which", "Who", "Where", "Whom", "Question word choosing between specific options."),
        sent("A Venus flytrap snaps shut when insects land.", "A Venus flytrap snap shut when insects land.", "A Venus flytrap snapping shut when insects land.", "A Venus flytrap snaps shut when insect lands.", "Singular subject adds -s; plural subject takes base verb."),
        sent("This is the sensor that measures water depth.", "This is the sensor who measures water depth.", "This is the sensor where measures water depth.", "This is the sensor whom measures water depth.", "Thing relative clause uses non-human pronoun and -s verb."),
        sent("Robots will help oceanographers map deep trenches.", "Robots will helps oceanographers map trenches.", "Robots will helped oceanographers map trenches.", "Robots willing help oceanographers map trenches.", "Future modal takes plain base verb without -s or -ed."),
        sent("When did engineers build the first solar glider?", "When did engineers built the first solar glider?", "When engineers did build the first solar glider?", "When did engineers building the first solar glider?", "Past question puts helper before subject, then base verb."),
        transform(
            "Join with 'which': I built a filter. It cleans rainwater.",
            "I built a filter which cleans rainwater.",
            "I built a filter who cleans rainwater.",
            "I built a filter where cleans rainwater.",
            "I built a filter which clean rainwater.",
            "Use the requested relative pronoun after the noun."
        ),
        transform(
            "Change to future prediction with 'will': Drones deliver seeds.",
            "Drones will deliver seeds.",
            "Drones will delivered seeds.",
            "Drones will delivering seeds.",
            "Drones did deliver seeds.",
            "Future modal takes plain base action verb."
        ),
        transform(
            "Replace 'discover' with a phrasal verb: We must discover the cause.",
            "We must find out the cause.",
            "We must give up the cause.",
            "We must set off the cause.",
            "We must look up the cause.",
            "Pick the two-word phrasal verb meaning learn or uncover."
        ),
        transform(
            "Rewrite as a past simple question: They designed a submarine.",
            "Did they design a submarine?",
            "Did they designed a submarine?",
            "Were they design a submarine?",
            "Do they designed a submarine?",
            "Past question uses past helper plus base verb."
        ),
        read(
            "Pitcher plants grow in poor soil without enough nutrients. Their slippery leaves form deep cups filled with sweet nectar. Bugs slip inside and get digested.\nWhy do pitcher plants trap bugs?",
            "Their soil lacks nutrients",
            "To store rainwater",
            "To shade small frogs",
            "To hide from birds",
            "Read sentence one to see why extra bugs help."
        ),
        read(
            "In a coral food chain, tiny algae make energy from sunlight. Parrotfish eat algae, and reef sharks hunt fish. Sharks sit near the top.\nWhich is the producer?",
            "Tiny algae",
            "Parrotfish",
            "Reef sharks",
            "Sea turtles",
            "Check sentence one for what makes food from sun."
        ),
        read(
            "Nora tested a mini wind turbine at school. Her first prototype spun slowly, so she curved the blades. Then the bulb lit up.\nWhat fixed Nora's prototype?",
            "Curving the blades",
            "Changing the battery",
            "Adding solar panels",
            "Turning off the fan",
            "Look at what Nora changed in sentence two."
        ),
        read(
            "Emperor penguins huddle together against freezing winds. Each penguin shifts from the icy outer edge toward the warm center. Then another takes a turn.\nWhy do penguins shift places?",
            "To share warmth fairly",
            "To hunt tiny shrimp",
            "To learn to fly",
            "To build mud nests",
            "Check why everyone takes turns near the center."
        )
    )
}

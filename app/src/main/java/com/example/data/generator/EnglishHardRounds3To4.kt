package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual

internal object EnglishHardRounds3To4 {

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
    // ROUND 3: Money and People and work (44 questions: 12 Tier 0, 16 Tier 1, 16 Tier 2)
    // =========================================================================
    val round3: List<Pair<Int, Question>> = listOf(
        // --- Tier 0 (12 easy) ---
        icon("coin", "What round piece of metal is used as money?", "coin", "budget", "receipt", "sleeve", "Small shiny disc carried inside pockets or purses."),
        pic("👔", "Which part of a shirt goes around your neck?", "collar", "pocket", "cuff", "hem", "Folded fabric band circling your throat."),
        pic("🪥", "Which compound item cleans your teeth?", "toothbrush", "bookshelf", "sunglasses", "backpack", "Bristled handle paired with minty paste."),
        pic("🕶️", "Which compound item shields eyes from sun?", "sunglasses", "toothbrush", "raincoat", "bookshelf", "Dark tinted lenses worn on bright sunny days."),
        def(0, "A plan for how to spend and save money:", "budget", "salary", "pocket", "receipt", "Written money plan balancing income and spending."),
        def(0, "Extra money made after paying all costs:", "profit", "debt", "borrow", "pocket", "Earnings left over after subtracting expenses."),
        def(0, "To get money by working hard at a job:", "earn", "borrow", "lose", "spend", "Receive pay in return for doing work."),
        def(0, "To use someone's item and return it later:", "borrow", "earn", "sell", "donate", "Ask to use an item temporarily before giving back."),
        buildWord(0, "A person who plays the piano is a ___:", "pianist", "pianoer", "pianoor", "pianoman", "Add -ist to the instrument name (drop the o)."),
        buildWord(0, "A person who creates tall statues (sculpt + -or):", "sculptor", "sculpter", "sculptist", "sculpture", "Check the exact -or ending shown in brackets."),
        odd(0, "sleeve", "budget", "profit", "price", "Three are money terms. One is part of a shirt."),
        odd(0, "coin", "collar", "pocket", "button", "Three are clothing parts. One is money."),

        // --- Tier 1 (16 medium) ---
        buildWord(1, "A person who works in science (science + -ist):", "scientist", "sciencer", "sciencor", "scientific", "Drop -ce and add -tist to the root word."),
        buildWord(1, "A person who directs actors in a play (direct + -or):", "director", "directer", "directist", "directed", "Check the exact -or ending shown in brackets."),
        buildWord(1, "Compound noun for shelves holding books:", "bookshelf", "bookpocket", "paperchair", "pagetable", "Joins the item stored plus a flat wooden board."),
        buildWord(1, "Person who constructs houses and schools (build + -er):", "builder", "buildor", "buildist", "building", "Check the exact -er ending shown in brackets."),
        def(1, "Doctor trained to perform operations:", "surgeon", "architect", "journalist", "cashier", "Hospital specialist working inside an operating room."),
        def(1, "Person who plans buildings before construction:", "architect", "plumber", "surgeon", "carpenter", "Draws blueprints before construction crews start."),
        def(1, "Always showing up on time and keeping promises:", "reliable", "careless", "selfish", "impatient", "A dependable friend others can always trust."),
        def(1, "A book costs $7. You pay $10. Change left?", "$3", "$4", "$2", "$17", "Subtract the book price from what you paid."),
        def(1, "Lemonade costs $4 to make and sells for $9. Profit?", "$5", "$4", "$13", "$6", "Subtract the cost from the selling price."),
        odd(1, "sunglasses", "patient", "reliable", "helpful", "Three describe positive character traits."),
        odd(1, "pocket", "architect", "surgeon", "teacher", "Three are skilled careers. One is part of clothes."),
        blank(1, "My sister is really good ___ solving puzzles.", "at", "of", "in", "on", "Fixed preposition after 'good' for skills."),
        blank(1, "Liam is very interested ___ ocean careers.", "in", "at", "of", "to", "Fixed preposition paired with 'interested'."),
        blank(1, "Some divers were afraid ___ the dark cave.", "of", "in", "at", "with", "Fixed preposition paired with 'afraid'."),
        blank(1, "I tied my apron straps all by ___.", "myself", "himself", "ourselves", "themselves", "Reflexive pronoun matching subject 'I'."),
        blank(1, "The workers repaired the roof by ___.", "themselves", "myself", "herself", "yourself", "Plural reflexive pronoun matching 'The workers'."),

        // --- Tier 2 (16 hard) ---
        blank(2, "Wait! That locked box ___ be full of old coins.", "could", "has", "did", "was", "Modal verb showing possibility without being sure."),
        blank(2, "We only have ___ coins left in the jar.", "a few", "a little", "much", "enough of", "Small countable amount for plural nouns."),
        blank(2, "There isn't ___ ink left in the printer.", "much", "many", "several", "a few", "Uncountable negative quantity for liquids."),
        blank(2, "Nadia checked the receipt ___ than last time.", "more carefully", "carefuller", "most careful", "careful", "Long -ly adverbs compare using a helper word, not -er."),
        blank(2, "Our new cashier counts change ___ than before.", "faster", "more fast", "fastest", "fastly", "Short one-syllable adverb adds -er to compare."),
        sent("Ben said he needed to save twenty dollars.", "Ben said he needs saved twenty dollars.", "Ben said he need to saved twenty dollars.", "Ben told he needed to save twenty dollars.", "Reported speech shifts past reporting verb and past verb."),
        sent("She works more carefully than her brother.", "She works more careful than her brother.", "She works carefullier than her brother.", "She work more carefully than her brother.", "Compare actions using -ly adverb plus comparison word."),
        sent("Have we got enough flour for twelve loaves?", "Have we got enough flours for twelve loaves?", "Have we got many flour for twelve loaves?", "Have we got a few flour for twelve loaves?", "Uncountable baking ingredient stays singular after quantity word."),
        sent("That glowing shell could be a rare pearl.", "That glowing shell could being a rare pearl.", "That glowing shell could to be a rare pearl.", "That glowing shell could been a rare pearl.", "Possibility modal pairs directly with base linking verb."),
        transform(
            "Report speech: Leo said, 'I like my new job.'",
            "Leo said he liked his new job.",
            "Leo said he likes my new job.",
            "Leo said he liking his new job.",
            "Leo said I liked my new job.",
            "Reported speech shifts pronoun and backshifts verb tense."
        ),
        transform(
            "Report speech: Mia said, 'I am baking bread.'",
            "Mia said she was baking bread.",
            "Mia said she is baking bread.",
            "Mia said I was baking bread.",
            "Mia said she baked breads.",
            "Reported continuous shifts pronoun plus past helper."
        ),
        transform(
            "Compare with adverb 'hard': Ava trains more than Ken.",
            "Ava trains harder than Ken.",
            "Ava trains more hard than Ken.",
            "Ava trains hardest than Ken.",
            "Ava trains hardly than Ken.",
            "Short adverb forms comparative by adding -er."
        ),
        read(
            "Sam earns six dollars weekly walking dogs. He saves half in his jar and spends two on snacks. He budgets every coin.\nHow much does Sam save weekly?",
            "Three dollars",
            "Two dollars",
            "Four dollars",
            "Six dollars",
            "Take half of what Sam earns each week."
        ),
        read(
            "Priya wears a white lab coat with deep pockets. She checks sketches before builders pour concrete. She loves designing safe green libraries.\nWhat is Priya's job?",
            "Architect",
            "Surgeon",
            "Pianist",
            "Baker",
            "Check what Priya loves designing on sketches."
        ),
        read(
            "Jon borrowed forty coins for a craft stall. He sold painted shells for sixty-five coins total. First, he paid his friend back.\nHow much profit remained?",
            "Twenty-five coins",
            "Forty coins",
            "Sixty-five coins",
            "Fifteen coins",
            "Subtract forty from sixty-five to find earnings."
        ),
        read(
            "Carla's chef jacket had a loose button on one sleeve. She stitched it tightly by herself before dinner service. Guests praised her neat uniform.\nWho fixed the button?",
            "Carla herself",
            "A friend",
            "A tailor",
            "Her manager",
            "Check who stitched the uniform before dinner."
        )
    )

    // =========================================================================
    // ROUND 4: Nature's power, Entertainment and Amazing arts (44 questions: 12 Tier 0, 16 Tier 1, 16 Tier 2)
    // =========================================================================
    val round4: List<Pair<Int, Question>> = listOf(
        // --- Tier 0 (12 easy) ---
        icon("volcano", "Which mountain erupts with hot melted rock?", "volcano", "glacier", "canyon", "meadow", "Cone-shaped mountain with crater and lava."),
        icon("lightning", "What bright electric flash lights storm skies?", "lightning", "rainbow", "breeze", "drizzle", "Sudden bright bolt flashing from storm clouds."),
        icon("piano", "Which keyboard instrument has black and white keys?", "piano", "violin", "trumpet", "flute", "Large musical instrument played with fingers on keys."),
        icon("guitar", "Which stringed instrument do musicians strum?", "guitar", "drum", "piano", "cymbal", "Wooden musical instrument with six plucked strings."),
        def(0, "Sudden shaking of the ground from Earth's crust:", "earthquake", "waterfall", "rainbow", "tide", "Plates underground slip and rattle buildings."),
        def(0, "A painted picture created on a large wall:", "mural", "sculpture", "novel", "chorus", "Huge colorful artwork painted straight onto walls."),
        def(0, "Three-dimensional art carved from stone or clay:", "sculpture", "mural", "poem", "trailer", "3D statue shaped from marble, wood, or bronze."),
        def(0, "Soft earth material shaped and baked into pots:", "clay", "charcoal", "velvet", "copper", "Wet muddy earth molded on a potter's wheel."),
        odd(0, "guitar", "volcano", "earthquake", "lightning", "Three are wild forces of Earth. One plays music."),
        odd(0, "director", "clay", "charcoal", "watercolor", "Three are art supplies. One leads actors."),
        odd(0, "freeze", "violin", "piano", "guitar", "Three are musical instruments. One changes water."),
        buildWord(0, "Art made with water + color paints:", "watercolor", "waterpaint", "colorink", "wetbrush", "Compound noun joining both bolded words in order."),

        // --- Tier 1 (16 medium) ---
        def(1, "When solid ice warms and turns into liquid water:", "melt", "freeze", "evaporate", "erupt", "Warmth turns solid frozen cubes back into liquid."),
        def(1, "When liquid water warms and rises as invisible vapor:", "evaporate", "freeze", "melt", "tremble", "Heat lifts liquid puddles invisibly into sky."),
        def(1, "Written pages of actors' lines for a film:", "script", "canvas", "easel", "symphony", "Booklet showing dialogue and stage cues."),
        def(1, "Early movie made before recorded voice soundtracks:", "silent film", "podcast", "cartoon strip", "concert", "Early black-and-white cinema with title cards only."),
        def(1, "Strong cloth stretched on frames for oil painting:", "canvas", "marble", "microphone", "clay", "Woven fabric surface artists prime before painting."),
        buildWord(1, "Adjective describing a roller coaster ride (excite):", "exciting", "excited", "excitingly", "excitement", "Use -ing to describe an object causing thrills."),
        buildWord(1, "Adjective describing how a sleepy viewer feels (bore):", "bored", "boring", "boredom", "boringly", "Use -ed to describe a person's own feeling."),
        odd(1, "charcoal", "already", "seldom", "frequently", "Three tell how often. One is a drawing stick."),
        odd(1, "evaporate", "anyone", "nobody", "something", "Three are indefinite pronouns. One is an action."),
        blank(1, "The loud thunder left the campers ___.", "frightened", "frightening", "frighten", "fright", "Use -ed to describe how the campers felt inside."),
        blank(1, "The magician's shadow show was truly ___!", "amazing", "amazed", "amaze", "amazes", "Use -ing to describe the show itself."),
        blank(1, "We ___ watching a classic film at eight.", "were", "was", "are", "be", "Past continuous helper matching plural subject 'We'."),
        blank(1, "___ the lightning flashed, campers hurried indoors.", "As soon as", "Although", "During", "Until", "Time connector meaning right when it happened."),
        blank(1, "___ the volcano looked quiet, scientists stayed alert.", "Although", "Unless", "Because", "Since", "Contrast word meaning even though it looked calm."),
        blank(1, "The gallery has displayed that mural ___ 2018.", "since", "for", "during", "from", "Used with present perfect before a starting year."),
        blank(1, "Our school orchestra has practiced ___ two hours.", "for", "since", "ago", "while", "Used with present perfect before a length of time."),

        // --- Tier 2 (16 hard) ---
        blank(2, "Did ___ hear the cello solo backstage?", "anyone", "nobody", "nothing", "somewhere", "Questions normally use this any- pronoun for people."),
        blank(2, "___ touched the wet sculpture before it dried.", "Nobody", "Anyone", "Anything", "Ever", "Negative subject meaning zero people touched it."),
        blank(2, "The famous portrait ___ painted in 1889.", "was", "were", "has", "did", "Singular passive past matching 'The famous portrait'."),
        blank(2, "Those ancient stone drums ___ found near the cave.", "were", "was", "is", "are", "Plural passive past matching 'stone drums'."),
        blank(2, "She ___ draws with charcoal—only once a year.", "seldom", "always", "already", "hourly", "Adverb meaning rarely or almost never."),
        sent("He kicked a small round red ball.", "He kicked a red round small ball.", "He kicked a round small red ball.", "He kicked a red small round ball.", "Adjective order puts size, then shape, then color."),
        sent("They found two shiny silver coins.", "They found silver two shiny coins.", "They found shiny two silver coins.", "They found two silver shiny coins.", "Adjective order puts number, opinion, then material."),
        sent("While Noah was tuning his guitar, lights flickered.", "While Noah tuning his guitar, lights flickered.", "While Noah was tune his guitar, lights flickered.", "While Noah were tuning his guitar, lights flickered.", "Background action uses singular past continuous before main verb."),
        sent("This silent film was filmed in black and white.", "This silent film filmed in black and white.", "This silent film were filmed in black and white.", "This silent film was film in black and white.", "Singular passive past pairs singular helper with -ed participle."),
        transform(
            "Make passive past: An artist painted the mural.",
            "The mural was painted by an artist.",
            "The mural is painted by an artist.",
            "The mural were painted by an artist.",
            "The mural painted an artist.",
            "Passive puts object first, singular past helper, and participle."
        ),
        transform(
            "Make passive past: Crew members built two stage sets.",
            "Two stage sets were built by crew.",
            "Two stage sets was built by crew.",
            "Two stage sets are build by crew.",
            "Two stage sets built the crew.",
            "Plural passive puts object first plus plural past helper."
        ),
        transform(
            "Join with 'while': I sketched. Rain tapped the window.",
            "Rain tapped while I was sketching.",
            "Rain tapped while I sketching.",
            "Rain while was tapping I sketched.",
            "While rain tapping, I was sketch.",
            "Ongoing background action uses past continuous after time word."
        ),
        read(
            "In 1902, early filmmakers had no recorded dialogue yet. Live piano players sat beside the screen to set the mood. Audiences watched stories unfold through action.\nWho played live music for silent films?",
            "Piano players",
            "Sculptors",
            "Actors",
            "Architects",
            "Check sentence two for who sat beside screens."
        ),
        read(
            "Heat from the midday sun warmed the shallow tide pool. Slowly, clear water evaporated into the breeze. White sea salt sparkled along the rocks.\nWhat happened to the pool water?",
            "It evaporated",
            "It froze solid",
            "It boiled underground",
            "It flooded paths",
            "Check sentence two for what happened to clear water."
        ),
        read(
            "Maya has painted ocean murals for six years. Yesterday she finished a small bright blue whale on canvas. Nobody noticed the hidden tiny crab inside.\nWhat is hidden inside Maya's painting?",
            "A tiny crab",
            "A red ball",
            "A silver coin",
            "A cello",
            "Check sentence three for what nobody noticed inside."
        ),
        read(
            "Tremors rattled studio lamps while Ken was filming. As soon as the shaking stopped, everyone checked the tripods safely. No camera fell down.\nWhen did everyone check the tripods?",
            "After shaking stopped",
            "Before filming started",
            "During lunch break",
            "Next morning",
            "Read sentence two for when tripods were checked."
        )
    )
}

package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import com.example.data.model.SizeComparisonItem

internal object EnglishMediumRounds1To3 {

    private fun pic(emoji: String, answer: String, w1: String, w2: String, w3: String, prompt: String = "What is this?"): Pair<Int, Question> =
        0 to Question(prompt, listOf(answer, w1, w2, w3), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji(emoji))

    private fun icon(kind: String, answer: String, w1: String, w2: String, w3: String, prompt: String = "What is this?"): Pair<Int, Question> =
        0 to Question(prompt, listOf(answer, w1, w2, w3), 0, questionType = QuestionType.WEATHER_NATURE_ICON, visual = QuestionVisual.WeatherNatureIcon(kind))

    private fun odd(tier: Int, answer: String, o1: String, o2: String, o3: String, prompt: String = "Which word is the odd one out?"): Pair<Int, Question> =
        tier to Question(prompt, listOf(answer, o1, o2, o3), 0, questionType = QuestionType.ODD_ONE_OUT)

    private fun blank(tier: Int, prompt: String, answer: String, w1: String, w2: String, w3: String): Pair<Int, Question> =
        tier to Question(prompt, listOf(answer, w1, w2, w3), 0, questionType = QuestionType.FILL_BLANK)

    private fun opp(tier: Int, prompt: String, answer: String, w1: String, w2: String, w3: String): Pair<Int, Question> =
        tier to Question(prompt, listOf(answer, w1, w2, w3), 0, questionType = QuestionType.OPPOSITE_OR_COMPARE)

    private fun size(tier: Int, prompt: String, items: List<SizeComparisonItem>, answer: String, w1: String, w2: String, w3: String): Pair<Int, Question> =
        tier to Question(prompt, listOf(answer, w1, w2, w3), 0, questionType = QuestionType.OPPOSITE_OR_COMPARE, visual = QuestionVisual.SizeComparison(items))

    private fun read(passageAndQuestion: String, answer: String, w1: String, w2: String, w3: String): Pair<Int, Question> =
        2 to Question(passageAndQuestion, listOf(answer, w1, w2, w3), 0, questionType = QuestionType.MINI_READING)

    private fun sent(right: String, w1: String, w2: String, w3: String): Pair<Int, Question> =
        2 to Question("Which sentence is right?", listOf(right, w1, w2, w3), 0, questionType = QuestionType.CORRECT_SENTENCE)

    // ROUND 1: Our community (46 questions)
    val round1: List<Pair<Int, Question>> = listOf(
        // Tier 0 (15)
        pic("🧑‍⚕️", "nurse", "baker", "farmer", "coach"),
        pic("👨‍🚒", "firefighter", "teacher", "nurse", "baker"),
        pic("👨‍🍳", "baker", "farmer", "coach", "teacher"),
        pic("👩‍🏫", "teacher", "nurse", "baker", "firefighter"),
        pic("👨‍🌾", "farmer", "coach", "firefighter", "nurse"),
        pic("📣", "coach", "baker", "teacher", "farmer", "Who leads the team?"),
        pic("🏊", "swimming", "baking", "farming", "painting"),
        pic("🚴", "cycling", "swimming", "reading", "skating"),
        pic("🎨", "painting", "soccer", "cycling", "fishing"),
        pic("⚽", "soccer", "painting", "reading", "baking"),
        pic("⛸️", "skating", "fishing", "surfing", "baking"),
        pic("🏄", "surfing", "reading", "farming", "cycling"),
        odd(0, "carrot", "nurse", "baker", "teacher"),
        odd(0, "lamp", "kind", "brave", "friendly"),
        odd(0, "bread", "swimming", "soccer", "cycling"),

        // Tier 1 (17)
        blank(1, "Ollie ___ swimming in the pool.", "enjoys", "enjoy", "enjoying", "enjoyed"),
        blank(1, "Marina loves ___ seashells.", "painting", "paint", "paints", "painted"),
        blank(1, "Kai likes ___ his bike daily.", "riding", "ride", "rides", "rode"),
        blank(1, "The ___ diver helped the crab.", "kind", "loud", "empty", "sour"),
        blank(1, "A ___ firefighter saves people.", "brave", "sleepy", "lazy", "shy"),
        blank(1, "Our town park is ___ and fun.", "lively", "broken", "dusty", "silent"),
        blank(1, "Coach Kai is ___ to every player.", "fair", "rude", "late", "mean"),
        blank(1, "Mia and Leo ___ play soccer.", "both", "too", "never", "much"),
        blank(1, "Ollie swims, and Marina swims ___.", "too", "both", "many", "between"),
        blank(1, "I ___ brush my teeth at night.", "always", "never", "rarely", "both"),
        blank(1, "We ___ visit Grandma on Sundays.", "usually", "never", "too", "both"),
        blank(1, "They ___ eat lunch at the beach.", "sometimes", "always", "both", "too"),
        blank(1, "Fish ___ walk on dry roads.", "never", "always", "usually", "often"),
        blank(1, "She enjoys ___ storybooks.", "reading", "read", "reads", "reader"),
        opp(1, "brave → ?", "scared", "strong", "kind", "proud"),
        opp(1, "friendly → ?", "unfriendly", "helpful", "lively", "fair"),
        opp(1, "always → ?", "never", "usually", "often", "both"),

        // Tier 2 (14)
        read("Lena bakes warm bread at dawn. Kids wave to her.\nWhat is Lena's job?", "baker", "nurse", "farmer", "coach"),
        read("Coach Sam blows his whistle gently. Both teams shake hands.\nHow is Coach Sam?", "fair", "angry", "shy", "sleepy"),
        read("Nurse Maya helps hurt dolphins. She is calm every day.\nWho does Maya help?", "dolphins", "bakers", "farmers", "bikes"),
        read("Ollie usually swims after school. On Fridays he paints shells.\nWhen does Ollie paint?", "Fridays", "Mondays", "always", "never"),
        read("Leo loves cycling on coastal paths. His sister Mia likes it too.\nWhat do both kids like?", "cycling", "baking", "farming", "skating"),
        read("A brave crew cleaned Reef Town. Everyone felt proud.\nWhat kind of crew helped?", "brave", "tired", "mean", "quiet"),
        read("Sam never misses soccer practice. He enjoys running with friends.\nHow often does Sam go?", "always", "never", "rarely", "once"),
        sent("She enjoys swimming.", "She enjoy swimming.", "She enjoys swim.", "She enjoying swims."),
        sent("Both boys play soccer.", "Both boy plays soccer.", "Both boys playing soccer.", "Too boys play soccer."),
        sent("He is a helpful friend.", "He are a helpful friend.", "He is helpfully friend.", "He am a helpful friend."),
        sent("I like painting too.", "I liking painting too.", "I like paint too.", "Me like painting too."),
        sent("We usually ride bikes.", "We usual ride bikes.", "We usually riding bikes.", "Us usually ride bikes."),
        sent("They love reading books.", "They loves reading books.", "They love read books.", "Them love reading books."),
        sent("Kai is always kind.", "Kai always are kind.", "Kai is kind alwaysly.", "Kai be always kind.")
    )

    // ROUND 2: Earth and beyond and Homes (46 questions)
    val round2: List<Pair<Int, Question>> = listOf(
        // Tier 0 (15)
        icon("sun", "sun", "moon", "planet", "flood"),
        icon("storm", "storm", "sun", "snow", "cottage"),
        icon("volcano", "volcano", "tent", "flat", "orbit"),
        icon("flood", "flood", "star", "kitchen", "moon"),
        pic("🪐", "planet", "cottage", "attic", "volcano"),
        pic("🌙", "moon", "sun", "tent", "flood"),
        pic("⭐", "star", "flood", "flat", "brick"),
        pic("⛺", "tent", "planet", "volcano", "orbit"),
        pic("🏡", "cottage", "moon", "earthquake", "orbit"),
        pic("🛋️", "living room", "volcano", "planet", "tent"),
        pic("🛏️", "bedroom", "flood", "orbit", "kitchen"),
        pic("🛁", "bathroom", "attic", "planet", "storm"),
        odd(0, "cottage", "sun", "moon", "planet"),
        odd(0, "volcano", "kitchen", "bedroom", "bathroom"),
        odd(0, "star", "tent", "flat", "treehouse"),

        // Tier 1 (17)
        size(
            1, "Which sea friend is the biggest?",
            listOf(SizeComparisonItem("Crab", "🦀", 0.55f), SizeComparisonItem("Fish", "🐟", 0.85f), SizeComparisonItem("Whale", "🐳", 1.35f)),
            "Whale", "Crab", "Fish", "Shrimp"
        ),
        size(
            1, "Which home is the smallest?",
            listOf(SizeComparisonItem("Tent", "⛺", 0.55f), SizeComparisonItem("Cottage", "🏡", 0.90f), SizeComparisonItem("Castle", "🏰", 1.30f)),
            "Tent", "Cottage", "Castle", "Palace"
        ),
        size(
            1, "Which space rock is bigger than Earth?",
            listOf(SizeComparisonItem("Moon", "🌙", 0.45f), SizeComparisonItem("Earth", "🌍", 0.85f), SizeComparisonItem("Jupiter", "🪐", 1.35f)),
            "Jupiter", "Moon", "Earth", "Comet"
        ),
        blank(1, "Eight planets ___ around our sun.", "orbit", "orbits", "orbiting", "orbited"),
        blank(1, "A ___ has strong wind and lightning.", "storm", "cottage", "attic", "flat"),
        blank(1, "An ___ makes the ground shake.", "earthquake", "orbit", "attic", "treehouse"),
        blank(1, "That cozy treehouse is ___ wood.", "made of", "made in", "orbit of", "used to"),
        blank(1, "A bright window is made of ___.", "glass", "water", "cloud", "wind"),
        blank(1, "Look at dark clouds! It ___ rain.", "might", "orbits", "made", "mustn't"),
        blank(1, "I use a key ___ open the door.", "to", "for", "of", "by"),
        blank(1, "I use a lamp to ___ at night.", "see", "seeing", "saw", "seen"),
        blank(1, "The reef is ___ than that rock.", "bigger", "big", "biggest", "more big"),
        blank(1, "Coral Reef is ___ colorful place.", "the most", "more", "moster", "much"),
        blank(1, "Mars is ___ than the moon.", "larger", "largest", "large", "more large"),
        blank(1, "We cook warm soup in the ___.", "kitchen", "orbit", "flood", "tent"),
        opp(1, "biggest → ?", "smallest", "taller", "brighter", "wider"),
        opp(1, "more beautiful → ?", "uglier", "prettier", "bigger", "newer"),

        // Tier 2 (14)
        read("Earth orbits the sun every year. Our moon orbits Earth.\nWhat does the moon orbit?", "Earth", "Mars", "a star", "a flat"),
        read("Kai built a small treehouse. It is made of strong pine wood.\nWhat is it made of?", "wood", "glass", "bricks", "ice"),
        read("Heavy rain filled the coastal road. Boats helped people stay dry.\nWhat happened there?", "a flood", "a quake", "an orbit", "a sunset"),
        read("Ollie uses a telescope to watch stars. Tonight the sky looks clear.\nWhy does Ollie use it?", "watch stars", "cook food", "build tents", "swim fast"),
        read("Marina lives in a sunny flat. Her cousin camps in a tent.\nWhere does Marina live?", "a flat", "a tent", "a cave", "an attic"),
        read("Jupiter is huge, and Saturn has rings. Jupiter is the biggest planet.\nWhich planet is biggest?", "Jupiter", "Saturn", "Earth", "Mars"),
        read("Dark clouds are rolling over the cove. It might storm soon.\nWhat might happen soon?", "a storm", "an orbit", "a drought", "snow"),
        sent("Jupiter is the biggest.", "Jupiter is biggest than.", "Jupiter is more big.", "Jupiter are the biggest."),
        sent("This cup is made of glass.", "This cup is make of glass.", "This cup made glass.", "This cup are made of glass."),
        sent("It might rain later.", "It mights rain later.", "It might raining later.", "It might to rain later."),
        sent("I use a pen to write.", "I use a pen write.", "I using a pen to write.", "I use a pen for wrote."),
        sent("Coral is more beautiful.", "Coral is beautifuller.", "Coral is moster beautiful.", "Coral are more beautiful."),
        sent("Our flat is near the sea.", "Our flat are near the sea.", "Our flat is near sea.", "Us flat is near the sea."),
        sent("Planets orbit the sun.", "Planets orbits the sun.", "Planets orbiting the sun.", "Planet orbit the sun.")
    )

    // ROUND 3: Food and Adventures (46 questions)
    val round3: List<Pair<Int, Question>> = listOf(
        // Tier 0 (15)
        pic("🍋", "sour", "salty", "sweet", "spicy"),
        pic("🌶️", "spicy", "sweet", "sour", "creamy"),
        pic("🍯", "sweet", "sour", "salty", "spicy"),
        pic("🥨", "salty", "sour", "sweet", "fresh"),
        pic("🍎", "crunchy", "salty", "spicy", "sour"),
        pic("🥗", "fresh", "salty", "burnt", "stale"),
        pic("📖", "book", "chapter", "author", "page"),
        pic("✍️", "author", "cover", "title", "page", "Who writes a book?"),
        pic("🥞", "sweet", "salty", "spicy", "sour"),
        pic("🍿", "salty", "sour", "spicy", "juicy"),
        pic("🥒", "crunchy", "sweet", "spicy", "melted"),
        pic("🍓", "sweet", "salty", "spicy", "bitter"),
        odd(0, "chapter", "sweet", "sour", "salty"),
        odd(0, "mango", "title", "author", "cover"),
        odd(0, "crunchy", "walked", "played", "jumped"),

        // Tier 1 (17)
        blank(1, "We have ___ juicy pears left.", "some", "any", "much", "a"),
        blank(1, "Do you have ___ cold water?", "any", "some", "many", "a few"),
        blank(1, "How ___ shells did Kai find?", "many", "much", "any", "little"),
        blank(1, "How ___ milk is in the jug?", "much", "many", "a few", "some"),
        blank(1, "There are ___ stars in the sky.", "a lot of", "much", "any", "a little"),
        blank(1, "Only ___ crabs hid under rocks.", "a few", "much", "any", "little"),
        blank(1, "I was thirsty, ___ I drank water.", "so", "but", "because", "or"),
        blank(1, "We stayed inside ___ it stormed.", "because", "so", "but", "and"),
        blank(1, "Ollie smiled ___ he found gold.", "and", "but", "or", "much"),
        blank(1, "The soup was hot ___ tasty.", "but", "because", "so", "any"),
        blank(1, "The name on the front is the ___.", "title", "author", "chapter", "page"),
        blank(1, "Yesterday, Marina ___ to the cove.", "went", "go", "goes", "going"),
        blank(1, "Last night, Ollie ___ a bright star.", "saw", "see", "sees", "seeing"),
        blank(1, "We ___ sweet mangoes after lunch.", "ate", "eat", "eats", "eating"),
        blank(1, "Kai ___ a photo of a sea turtle.", "took", "take", "takes", "taking"),
        blank(1, "They ___ on the beach all morning.", "played", "play", "plays", "playing"),
        opp(1, "sweet → ?", "sour", "fresh", "crunchy", "warm"),

        // Tier 2 (14)
        read("Mia opened a blue book. Chapter One told of brave sailors.\nWhich part did Mia read?", "Chapter One", "the cover", "the back", "the author"),
        read("Ollie packed crunchy apples. He forgot his juice, so he drank water.\nWhy did Ollie drink water?", "forgot juice", "too salty", "liked sour", "saw rain"),
        read("Yesterday Kai walked to Coral Bay. He saw three silver fish.\nWhat did Kai see?", "three fish", "two crabs", "four boats", "a book"),
        read("Grandpa has curly grey hair. He always wears round glasses.\nWhat does Grandpa wear?", "glasses", "boots", "gloves", "helmets"),
        read("We ate a few grapes on deck. We did not have any bread.\nDid they have bread?", "No", "Yes", "A lot", "Two loaves"),
        read("The chef cooked spicy soup. It was hot, but everyone ate it.\nHow did the soup taste?", "spicy", "sweet", "sour", "cold"),
        read("Leo took a red notebook. He wrote a story about whales.\nWho is the author here?", "Leo", "whales", "Marina", "Ollie"),
        sent("She went to school yesterday.", "She go to school yesterday.", "She gone to school yesterday.", "She going to school."),
        sent("Do we have any apples?", "Do we have some apples?", "Do we has any apples?", "Does we have any apples?"),
        sent("He ate a crunchy carrot.", "He eated a crunchy carrot.", "He eat a crunchy carrot.", "He eating a crunchy carrot."),
        sent("How much water is left?", "How many water is left?", "How much waters is left?", "How few water is left?"),
        sent("I stayed because it rained.", "I stayed so it rained.", "I staying because it rained.", "I stayed because rained."),
        sent("They saw a huge whale.", "They seen a huge whale.", "They sawed a huge whale.", "They see a huge whale yesterday."),
        sent("She has curly brown hair.", "She have curly brown hair.", "She is curly brown hair.", "Her has curly brown hair.")
    )
}

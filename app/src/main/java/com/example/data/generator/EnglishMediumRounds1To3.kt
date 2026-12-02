package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual
import com.example.data.model.SizeComparisonItem

internal object EnglishMediumRounds1To3 {

    private fun pic(emoji: String, answer: String, w1: String, w2: String, w3: String, clue: String, prompt: String = "What is this?"): Pair<Int, Question> =
        0 to Question(prompt, listOf(answer, w1, w2, w3), 0, clue = clue, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji(emoji))

    private fun icon(kind: String, answer: String, w1: String, w2: String, w3: String, clue: String, prompt: String = "What is this?"): Pair<Int, Question> =
        0 to Question(prompt, listOf(answer, w1, w2, w3), 0, clue = clue, questionType = QuestionType.WEATHER_NATURE_ICON, visual = QuestionVisual.WeatherNatureIcon(kind))

    private fun odd(tier: Int, answer: String, o1: String, o2: String, o3: String, clue: String, prompt: String = "Which word is the odd one out?"): Pair<Int, Question> =
        tier to Question(prompt, listOf(answer, o1, o2, o3), 0, clue = clue, questionType = QuestionType.ODD_ONE_OUT)

    private fun blank(tier: Int, prompt: String, answer: String, w1: String, w2: String, w3: String, clue: String): Pair<Int, Question> =
        tier to Question(prompt, listOf(answer, w1, w2, w3), 0, clue = clue, questionType = QuestionType.FILL_BLANK)

    private fun opp(tier: Int, prompt: String, answer: String, w1: String, w2: String, w3: String, clue: String): Pair<Int, Question> =
        tier to Question(prompt, listOf(answer, w1, w2, w3), 0, clue = clue, questionType = QuestionType.OPPOSITE_OR_COMPARE)

    private fun size(tier: Int, prompt: String, items: List<SizeComparisonItem>, answer: String, w1: String, w2: String, w3: String, clue: String): Pair<Int, Question> =
        tier to Question(prompt, listOf(answer, w1, w2, w3), 0, clue = clue, questionType = QuestionType.OPPOSITE_OR_COMPARE, visual = QuestionVisual.SizeComparison(items))

    private fun read(passageAndQuestion: String, answer: String, w1: String, w2: String, w3: String, clue: String): Pair<Int, Question> =
        2 to Question(passageAndQuestion, listOf(answer, w1, w2, w3), 0, clue = clue, questionType = QuestionType.MINI_READING)

    private fun sent(right: String, w1: String, w2: String, w3: String, clue: String): Pair<Int, Question> =
        2 to Question("Which sentence is right?", listOf(right, w1, w2, w3), 0, clue = clue, questionType = QuestionType.CORRECT_SENTENCE)

    // ROUND 1: Our community (46 questions)
    val round1: List<Pair<Int, Question>> = listOf(
        // Tier 0 (15)
        pic("🧑‍⚕️", "nurse", "baker", "farmer", "coach", "Takes care of people who feel sick."),
        pic("👨‍🚒", "firefighter", "teacher", "nurse", "baker", "Sprays water and rescues people."),
        pic("👨‍🍳", "baker", "farmer", "coach", "teacher", "Makes warm bread and sweet cakes."),
        pic("👩‍🏫", "teacher", "nurse", "baker", "firefighter", "Helps children learn inside school."),
        pic("👨‍🌾", "farmer", "coach", "firefighter", "nurse", "Grows crops and cares for animals."),
        pic("📣", "coach", "baker", "teacher", "farmer", "Guides sports players with a whistle.", "Who leads the team?"),
        pic("🏊", "swimming", "baking", "farming", "painting", "Moving through water using your arms."),
        pic("🚴", "cycling", "swimming", "reading", "skating", "Riding fast on two spinning wheels."),
        pic("🎨", "painting", "soccer", "cycling", "fishing", "Making colorful art with a brush."),
        pic("⚽", "soccer", "painting", "reading", "baking", "Kicking a round ball toward a net."),
        pic("⛸️", "skating", "fishing", "surfing", "baking", "Gliding smoothly across shiny ice."),
        pic("🏄", "surfing", "reading", "farming", "cycling", "Standing on a board over ocean waves."),
        odd(0, "carrot", "nurse", "baker", "teacher", "Three are community jobs. One is food."),
        odd(0, "lamp", "kind", "brave", "friendly", "Three describe nice people. One gives light."),
        odd(0, "bread", "swimming", "soccer", "cycling", "Three are active sports. One is food."),

        // Tier 1 (17)
        blank(1, "Ollie ___ swimming in the pool.", "enjoys", "enjoy", "enjoying", "enjoyed", "One person takes the verb ending in -s."),
        blank(1, "Marina loves ___ seashells.", "painting", "paint", "paints", "painted", "After loves, pick the -ing action form."),
        blank(1, "Kai likes ___ his bike daily.", "riding", "ride", "rides", "rode", "After likes, pick the -ing verb form."),
        blank(1, "The ___ diver helped the crab.", "kind", "loud", "empty", "sour", "Pick a caring word for someone helpful."),
        blank(1, "A ___ firefighter saves people.", "brave", "sleepy", "lazy", "shy", "You need great courage to rescue others."),
        blank(1, "Our town park is ___ and fun.", "lively", "broken", "dusty", "silent", "Means full of energy, games, and cheers."),
        blank(1, "Coach Kai is ___ to every player.", "fair", "rude", "late", "mean", "Treats everyone with the exact same rules."),
        blank(1, "Mia and Leo ___ play soccer.", "both", "too", "never", "much", "Names two friends doing something together."),
        blank(1, "Ollie swims, and Marina swims ___.", "too", "both", "many", "between", "Short word at the end meaning also."),
        blank(1, "I ___ brush my teeth at night.", "always", "never", "rarely", "both", "Every single night without missing one!"),
        blank(1, "We ___ visit Grandma on Sundays.", "usually", "never", "too", "both", "Happens most Sundays, almost every week."),
        blank(1, "They ___ eat lunch at the beach.", "sometimes", "always", "both", "too", "Not every day, just once in a while."),
        blank(1, "Fish ___ walk on dry roads.", "never", "always", "usually", "often", "Zero times! Fish have fins, not feet."),
        blank(1, "She enjoys ___ storybooks.", "reading", "read", "reads", "reader", "After enjoys, pick the -ing action word."),
        opp(1, "brave → ?", "scared", "strong", "kind", "proud", "Opposite of feeling fearless."),
        opp(1, "friendly → ?", "unfriendly", "helpful", "lively", "fair", "Add un- to make the opposite word."),
        opp(1, "always → ?", "never", "usually", "often", "both", "Opposite of every time (zero times)."),

        // Tier 2 (14)
        read("Lena bakes warm bread at dawn. Kids wave to her.\nWhat is Lena's job?", "baker", "nurse", "farmer", "coach", "Think of who makes warm bread at dawn."),
        read("Coach Sam blows his whistle gently. Both teams shake hands.\nHow is Coach Sam?", "fair", "angry", "shy", "sleepy", "Shaking hands shows good sportsmanship."),
        read("Nurse Maya helps hurt dolphins. She is calm every day.\nWho does Maya help?", "dolphins", "bakers", "farmers", "bikes", "Check which sea animals Maya helps."),
        read("Ollie usually swims after school. On Fridays he paints shells.\nWhen does Ollie paint?", "Fridays", "Mondays", "always", "never", "Check which weekday Ollie paints shells."),
        read("Leo loves cycling on coastal paths. His sister Mia likes it too.\nWhat do both kids like?", "cycling", "baking", "farming", "skating", "Look at the hobby shared by both."),
        read("A brave crew cleaned Reef Town. Everyone felt proud.\nWhat kind of crew helped?", "brave", "tired", "mean", "quiet", "Look at the bold word describing the crew."),
        read("Sam never misses soccer practice. He enjoys running with friends.\nHow often does Sam go?", "always", "never", "rarely", "once", "Never missing means going every time."),
        sent("She enjoys swimming.", "She enjoy swimming.", "She enjoys swim.", "She enjoying swims.", "One girl adds -s to the verb, plus -ing."),
        sent("Both boys play soccer.", "Both boy plays soccer.", "Both boys playing soccer.", "Too boys play soccer.", "Plural subject takes the base action word."),
        sent("He is a helpful friend.", "He are a helpful friend.", "He is helpfully friend.", "He am a helpful friend.", "One boy uses singular verb plus adjective."),
        sent("I like painting too.", "I liking painting too.", "I like paint too.", "Me like painting too.", "Subject pronoun comes first, then -ing form."),
        sent("We usually ride bikes.", "We usual ride bikes.", "We usually riding bikes.", "Us usually ride bikes.", "Subject pronoun puts adverb before base verb."),
        sent("They love reading books.", "They loves reading books.", "They love read books.", "Them love reading books.", "Plural pronoun takes base verb, then -ing."),
        sent("Kai is always kind.", "Kai always are kind.", "Kai is kind alwaysly.", "Kai be always kind.", "Adverb goes right after the linking verb.")
    )

    // ROUND 2: Earth and beyond and Homes (46 questions)
    val round2: List<Pair<Int, Question>> = listOf(
        // Tier 0 (15)
        icon("sun", "sun", "moon", "planet", "flood", "Shines bright yellow and warms Earth."),
        icon("storm", "storm", "sun", "snow", "cottage", "Dark clouds, heavy rain, and bright bolts."),
        icon("volcano", "volcano", "tent", "flat", "orbit", "A fiery mountain that erupts with lava."),
        icon("flood", "flood", "star", "kitchen", "moon", "Too much water covering roads and land."),
        pic("🪐", "planet", "cottage", "attic", "volcano", "A huge round world with rings around it."),
        pic("🌙", "moon", "sun", "tent", "flood", "Glows pale white in the night sky."),
        pic("⭐", "star", "flood", "flat", "brick", "Twinkles high in space far away."),
        pic("⛺", "tent", "planet", "volcano", "orbit", "A cloth shelter for camping outdoors."),
        pic("🏡", "cottage", "moon", "earthquake", "orbit", "A small cozy country house with flowers."),
        pic("🛋️", "living room", "volcano", "planet", "tent", "The sofa sits where families relax together."),
        pic("🛏️", "bedroom", "flood", "orbit", "kitchen", "Where you sleep warmly on a pillow."),
        pic("🛁", "bathroom", "attic", "planet", "storm", "Where you take a warm bubbly tub."),
        odd(0, "cottage", "sun", "moon", "planet", "Three belong in outer space. One is a home."),
        odd(0, "volcano", "kitchen", "bedroom", "bathroom", "Three are rooms inside a house."),
        odd(0, "star", "tent", "flat", "treehouse", "Three are places to live. One shines."),

        // Tier 1 (17)
        size(
            1, "Which sea friend is the biggest?",
            listOf(SizeComparisonItem("Crab", "🦀", 0.55f), SizeComparisonItem("Fish", "🐟", 0.85f), SizeComparisonItem("Whale", "🐳", 1.35f)),
            "Whale", "Crab", "Fish", "Shrimp",
            "Check which sea animal looks largest."
        ),
        size(
            1, "Which home is the smallest?",
            listOf(SizeComparisonItem("Tent", "⛺", 0.55f), SizeComparisonItem("Cottage", "🏡", 0.90f), SizeComparisonItem("Castle", "🏰", 1.30f)),
            "Tent", "Cottage", "Castle", "Palace",
            "Look at the smallest picture on the left."
        ),
        size(
            1, "Which space rock is bigger than Earth?",
            listOf(SizeComparisonItem("Moon", "🌙", 0.45f), SizeComparisonItem("Earth", "🌍", 0.85f), SizeComparisonItem("Jupiter", "🪐", 1.35f)),
            "Jupiter", "Moon", "Earth", "Comet",
            "Look at the biggest striped world."
        ),
        blank(1, "Eight planets ___ around our sun.", "orbit", "orbits", "orbiting", "orbited", "Plural worlds take the base action verb."),
        blank(1, "A ___ has strong wind and lightning.", "storm", "cottage", "attic", "flat", "Match wind and lightning to wild weather."),
        blank(1, "An ___ makes the ground shake.", "earthquake", "orbit", "attic", "treehouse", "Means the ground shakes underneath you."),
        blank(1, "That cozy treehouse is ___ wood.", "made of", "made in", "orbit of", "used to", "Shows what material builds an object."),
        blank(1, "A bright window is made of ___.", "glass", "water", "cloud", "wind", "You can see right through this clear material."),
        blank(1, "Look at dark clouds! It ___ rain.", "might", "orbits", "made", "mustn't", "Used when rain is possible, not certain."),
        blank(1, "I use a key ___ open the door.", "to", "for", "of", "by", "Short purpose word before the base verb."),
        blank(1, "I use a lamp to ___ at night.", "see", "seeing", "saw", "seen", "Use the plain base verb after 'to'."),
        blank(1, "The reef is ___ than that rock.", "bigger", "big", "biggest", "more big", "Comparing two things adds -er (double g)."),
        blank(1, "Coral Reef is ___ colorful place.", "the most", "more", "moster", "much", "Long adjectives use two words before them."),
        blank(1, "Mars is ___ than the moon.", "larger", "largest", "large", "more large", "Comparing two things adds -r to 'large'."),
        blank(1, "We cook warm soup in the ___.", "kitchen", "orbit", "flood", "tent", "Think which room holds the stove and pots."),
        opp(1, "biggest → ?", "smallest", "taller", "brighter", "wider", "Opposite of giant size (lowest size)."),
        opp(1, "more beautiful → ?", "uglier", "prettier", "bigger", "newer", "Opposite of lovely when comparing two."),

        // Tier 2 (14)
        read("Earth orbits the sun every year. Our moon orbits Earth.\nWhat does the moon orbit?", "Earth", "Mars", "a star", "a flat", "Read sentence two carefully."),
        read("Kai built a small treehouse. It is made of strong pine wood.\nWhat is it made of?", "wood", "glass", "bricks", "ice", "Check what material pine trees give."),
        read("Heavy rain filled the coastal road. Boats helped people stay dry.\nWhat happened there?", "a flood", "a quake", "an orbit", "a sunset", "Water filled roads so boats carried people."),
        read("Ollie uses a telescope to watch stars. Tonight the sky looks clear.\nWhy does Ollie use it?", "watch stars", "cook food", "build tents", "swim fast", "Check what clear skies help Ollie see."),
        read("Marina lives in a sunny flat. Her cousin camps in a tent.\nWhere does Marina live?", "a flat", "a tent", "a cave", "an attic", "Read sentence one about Marina's home."),
        read("Jupiter is huge, and Saturn has rings. Jupiter is the biggest planet.\nWhich planet is biggest?", "Jupiter", "Saturn", "Earth", "Mars", "Find the world described as biggest."),
        read("Dark clouds are rolling over the cove. It might storm soon.\nWhat might happen soon?", "a storm", "an orbit", "a drought", "snow", "Dark clouds warn wild weather may arrive."),
        sent("Jupiter is the biggest.", "Jupiter is biggest than.", "Jupiter is more big.", "Jupiter are the biggest.", "Superlative adds -est after definite article."),
        sent("This cup is made of glass.", "This cup is make of glass.", "This cup made glass.", "This cup are made of glass.", "Check verb agreement plus passive material phrase."),
        sent("It might rain later.", "It mights rain later.", "It might raining later.", "It might to rain later.", "Modal verb takes plain base action word."),
        sent("I use a pen to write.", "I use a pen write.", "I using a pen to write.", "I use a pen for wrote.", "Purpose phrase needs infinitive marker plus verb."),
        sent("Coral is more beautiful.", "Coral is beautifuller.", "Coral is moster beautiful.", "Coral are more beautiful.", "Long adjectives never add -er or -est."),
        sent("Our flat is near the sea.", "Our flat are near the sea.", "Our flat is near sea.", "Us flat is near the sea.", "Singular home takes singular linking verb."),
        sent("Planets orbit the sun.", "Planets orbits the sun.", "Planets orbiting the sun.", "Planet orbit the sun.", "Plural subject takes base verb without -s.")
    )

    // ROUND 3: Food and Adventures (46 questions)
    val round3: List<Pair<Int, Question>> = listOf(
        // Tier 0 (15)
        pic("🍋", "sour", "salty", "sweet", "spicy", "Lemons taste sharp and make you pucker!"),
        pic("🌶️", "spicy", "sweet", "sour", "creamy", "Red peppers bring hot heat to food."),
        pic("🍯", "sweet", "sour", "salty", "spicy", "Honey tastes sugary like ripe berries."),
        pic("🥨", "salty", "sour", "sweet", "fresh", "Crisp pretzels have tiny sea grains on top."),
        pic("🍎", "crunchy", "salty", "spicy", "sour", "Biting crisp apples makes a loud snap!"),
        pic("🥗", "fresh", "salty", "burnt", "stale", "Crisp green leaves just picked today."),
        pic("📖", "book", "chapter", "author", "page", "Opened paper pages bound together to read."),
        pic("✍️", "author", "cover", "title", "page", "The person whose name goes on the cover.", "Who writes a book?"),
        pic("🥞", "sweet", "salty", "spicy", "sour", "Pancakes with syrup taste sugary and nice."),
        pic("🍿", "salty", "sour", "spicy", "juicy", "Movie popcorn tastes buttery with sea grains."),
        pic("🥒", "crunchy", "sweet", "spicy", "melted", "Raw cucumbers make a crisp snap when bitten."),
        pic("🍓", "sweet", "salty", "spicy", "bitter", "Ripe red berries taste sugary, never hot."),
        odd(0, "chapter", "sweet", "sour", "salty", "Three describe flavors. One names a story part."),
        odd(0, "mango", "title", "author", "cover", "Three are parts of a story volume."),
        odd(0, "crunchy", "walked", "played", "jumped", "Three are past actions. One describes food."),

        // Tier 1 (17)
        blank(1, "We have ___ juicy pears left.", "some", "any", "much", "a", "Positive statement with plural fruit uses this."),
        blank(1, "Do you have ___ cold water?", "any", "some", "many", "a few", "Questions often use this determiner word."),
        blank(1, "How ___ shells did Kai find?", "many", "much", "any", "little", "Shells are countable, so pick countable word."),
        blank(1, "How ___ milk is in the jug?", "much", "many", "a few", "some", "Milk cannot be counted one by one."),
        blank(1, "There are ___ stars in the sky.", "a lot of", "much", "any", "a little", "Matches positive plural count in three words."),
        blank(1, "Only ___ crabs hid under rocks.", "a few", "much", "any", "little", "Countable plural nouns use this small amount."),
        blank(1, "I was thirsty, ___ I drank water.", "so", "but", "because", "or", "Being thirsty caused the result that followed."),
        blank(1, "We stayed inside ___ it stormed.", "because", "so", "but", "and", "Explains the weather reason for staying inside."),
        blank(1, "Ollie smiled ___ he found gold.", "and", "but", "or", "much", "Joins two happy events happening together."),
        blank(1, "The soup was hot ___ tasty.", "but", "because", "so", "any", "Shows gentle contrast between hot and good."),
        blank(1, "The name on the front is the ___.", "title", "author", "chapter", "page", "Main name printed across the front cover."),
        blank(1, "Yesterday, Marina ___ to the cove.", "went", "go", "goes", "going", "Irregular past tense of 'go' for yesterday."),
        blank(1, "Last night, Ollie ___ a bright star.", "saw", "see", "sees", "seeing", "Irregular past tense of 'see' for last night."),
        blank(1, "We ___ sweet mangoes after lunch.", "ate", "eat", "eats", "eating", "Irregular past tense of 'eat'."),
        blank(1, "Kai ___ a photo of a sea turtle.", "took", "take", "takes", "taking", "Irregular past tense of 'take'."),
        blank(1, "They ___ on the beach all morning.", "played", "play", "plays", "playing", "Regular past tense adds -ed."),
        opp(1, "sweet → ?", "sour", "fresh", "crunchy", "warm", "Opposite of sugary (like a lemon)."),

        // Tier 2 (14)
        read("Mia opened a blue book. Chapter One told of brave sailors.\nWhich part did Mia read?", "Chapter One", "the cover", "the back", "the author", "Check the numbered section Mia opened."),
        read("Ollie packed crunchy apples. He forgot his juice, so he drank water.\nWhy did Ollie drink water?", "forgot juice", "too salty", "liked sour", "saw rain", "Look at what Ollie left behind before drinking."),
        read("Yesterday Kai walked to Coral Bay. He saw three silver fish.\nWhat did Kai see?", "three fish", "two crabs", "four boats", "a book", "Count the silver sea creatures Kai spotted."),
        read("Grandpa has curly grey hair. He always wears round glasses.\nWhat does Grandpa wear?", "glasses", "boots", "gloves", "helmets", "Look at what sits round on Grandpa's face."),
        read("We ate a few grapes on deck. We did not have any bread.\nDid they have bread?", "No", "Yes", "A lot", "Two loaves", "Check sentence two about bread."),
        read("The chef cooked spicy soup. It was hot, but everyone ate it.\nHow did the soup taste?", "spicy", "sweet", "sour", "cold", "Look at the flavor word right before soup."),
        read("Leo took a red notebook. He wrote a story about whales.\nWho is the author here?", "Leo", "whales", "Marina", "Ollie", "Find the person who wrote the whale story."),
        sent("She went to school yesterday.", "She go to school yesterday.", "She gone to school yesterday.", "She going to school.", "Irregular past verb pairs with past time."),
        sent("Do we have any apples?", "Do we have some apples?", "Do we has any apples?", "Does we have any apples?", "Questions with plural nouns use question determiner."),
        sent("He ate a crunchy carrot.", "He eated a crunchy carrot.", "He eat a crunchy carrot.", "He eating a crunchy carrot.", "Use irregular past form, never adding -ed."),
        sent("How much water is left?", "How many water is left?", "How much waters is left?", "How few water is left?", "Uncountable liquid uses singular verb and determiner."),
        sent("I stayed because it rained.", "I stayed so it rained.", "I staying because it rained.", "I stayed because rained.", "Reason clause follows conjunction with clear subject."),
        sent("They saw a huge whale.", "They seen a huge whale.", "They sawed a huge whale.", "They see a huge whale yesterday.", "Past form stands alone without 'have'."),
        sent("She has curly brown hair.", "She have curly brown hair.", "She is curly brown hair.", "Her has curly brown hair.", "Third person singular uses matching possessive verb.")
    )
}

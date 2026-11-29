package com.example.data.generator

import com.example.data.model.MapLandmark
import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual

internal object EnglishMediumRounds4To5 {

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

    private fun map(tier: Int, prompt: String, visual: QuestionVisual.DirectionMap, answer: String, w1: String, w2: String, w3: String): Pair<Int, Question> =
        tier to Question(prompt, listOf(answer, w1, w2, w3), 0, questionType = QuestionType.DIRECTION_MAP, visual = visual)

    private fun read(passageAndQuestion: String, answer: String, w1: String, w2: String, w3: String): Pair<Int, Question> =
        2 to Question(passageAndQuestion, listOf(answer, w1, w2, w3), 0, questionType = QuestionType.MINI_READING)

    private fun sent(right: String, w1: String, w2: String, w3: String): Pair<Int, Question> =
        2 to Question("Which sentence is right?", listOf(right, w1, w2, w3), 0, questionType = QuestionType.CORRECT_SENTENCE)

    // ROUND 4: Going places and Australia (46 questions)
    val round4: List<Pair<Int, Question>> = listOf(
        // Tier 0 (15)
        pic("🚦", "traffic light", "helmet", "ticket", "platform"),
        pic("🪖", "helmet", "pavement", "ticket", "island"),
        pic("🎫", "ticket", "helmet", "coast", "desert"),
        pic("🏝️", "island", "mountain", "desert", "platform"),
        pic("⛰️", "mountain", "island", "coast", "pavement"),
        pic("🏜️", "desert", "island", "storm", "coast"),
        pic("🧗", "climb", "crawl", "sleep", "bake"),
        pic("🦘", "jump", "crawl", "sleep", "sail"),
        pic("🚂", "train", "helmet", "pavement", "zebra crossing"),
        icon("storm", "storm", "heatwave", "snow", "wind"),
        icon("sun", "heatwave", "storm", "snow", "flood", "Which hot weather?"),
        icon("wind", "wind", "snow", "storm", "sun"),
        odd(0, "banana", "helmet", "pavement", "traffic light"),
        odd(0, "pillow", "ticket", "passenger", "platform"),
        odd(0, "soup", "island", "coast", "mountain"),

        // Tier 1 (17)
        map(
            1, "Follow the path. Which way?",
            QuestionVisual.DirectionMap(
                cols = 3, rows = 2,
                landmarks = listOf(MapLandmark(0, 0, "🏫", "School", true)),
                startCol = 2, startRow = 1,
                path = listOf(2 to 1, 2 to 0, 0 to 0)
            ),
            "turn left", "turn right", "go back", "between"
        ),
        map(
            1, "Follow the arrow. Which way?",
            QuestionVisual.DirectionMap(
                cols = 3, rows = 2,
                landmarks = listOf(MapLandmark(1, 0, "🏖️", "Beach", true)),
                startCol = 1, startRow = 1,
                arrowDir = "up"
            ),
            "go straight", "turn left", "turn right", "behind"
        ),
        map(
            1, "Follow the path to the park.",
            QuestionVisual.DirectionMap(
                cols = 3, rows = 2,
                landmarks = listOf(MapLandmark(2, 0, "🌳", "Park", true)),
                startCol = 0, startRow = 1,
                path = listOf(0 to 1, 0 to 0, 2 to 0)
            ),
            "turn right", "turn left", "opposite", "behind"
        ),
        map(
            1, "Where is the Café?",
            QuestionVisual.DirectionMap(
                cols = 3, rows = 2,
                landmarks = listOf(
                    MapLandmark(0, 0, "🏦", "Bank"),
                    MapLandmark(1, 0, "☕", "Café", true),
                    MapLandmark(2, 0, "🏥", "Clinic")
                ),
                startCol = 1, startRow = 1
            ),
            "between", "behind", "opposite", "above"
        ),
        map(
            1, "Where is the Shop from Bank?",
            QuestionVisual.DirectionMap(
                cols = 3, rows = 2,
                landmarks = listOf(
                    MapLandmark(1, 0, "🏦", "Bank"),
                    MapLandmark(2, 0, "🏪", "Shop", true)
                ),
                startCol = 0, startRow = 1
            ),
            "next to", "opposite", "behind", "under"
        ),
        map(
            1, "Bank & Park face across street.",
            QuestionVisual.DirectionMap(
                cols = 3, rows = 2,
                landmarks = listOf(
                    MapLandmark(1, 0, "🏦", "Bank"),
                    MapLandmark(1, 1, "🌳", "Park", true)
                ),
                startCol = 0, startRow = 1
            ),
            "opposite", "between", "inside", "behind"
        ),
        blank(1, "Cross the street at a ___.", "zebra crossing", "mountain", "desert", "platform"),
        blank(1, "You ___ wear a bike helmet.", "should", "shouldn't", "never", "has"),
        blank(1, "You ___ run across red lights.", "shouldn't", "should", "must", "have"),
        blank(1, "Walk safely on the ___.", "pavement", "ocean", "orbit", "roof"),
        blank(1, "Wait for the train on ___ 2.", "platform", "pavement", "helmet", "desert"),
        blank(1, "Every ___ needs a bus ticket.", "passenger", "mountain", "desert", "pavement"),
        blank(1, "Marina ___ visited the reef twice.", "has", "have", "having", "was"),
        blank(1, "We ___ seen a wild kangaroo!", "have", "has", "is", "hadn't"),
        blank(1, "Ollie has ___ across the bay.", "swum", "swim", "swam", "swims"),
        blank(1, "A sunny ___ sits by the blue sea.", "coast", "platform", "traffic", "helmet"),
        opp(1, "turn left → ?", "turn right", "go straight", "behind", "next to"),

        // Tier 2 (14)
        read("Ollie wore a blue helmet. He rode along Australia's sunny coast.\nWhat kept Ollie safe?", "his helmet", "his ticket", "the desert", "a storm"),
        read("Our long train journey took two hours. We left from platform three.\nWhere did the train leave?", "platform 3", "coast", "island", "pavement"),
        read("Marina has visited Bondi Beach twice. She saw surfers ride waves.\nWho has Marina seen?", "surfers", "koalas", "trains", "clouds"),
        read("A fierce heatwave hit the red desert. Koalas rested in cool shade.\nWhy did koalas rest?", "heatwave", "snowstorm", "flood", "earthquake"),
        read("Wait on the pavement by the lights. Cross when the green man glows.\nWhen should you cross?", "green glow", "red glow", "in traffic", "running"),
        read("The baby lizard crawled under a rock. Then a wallaby jumped past.\nHow did the lizard move?", "crawled", "jumped", "flew", "sailed"),
        read("Kai has climbed an island hill. From the top he saw boats.\nWhat has Kai climbed?", "an island hill", "a platform", "a bus", "a fence"),
        sent("You should wear a helmet.", "You should to wear a helmet.", "You shouldn't wear helmet.", "You should wearing a helmet."),
        sent("She has seen a kangaroo.", "She have seen a kangaroo.", "She has saw a kangaroo.", "She seeing a kangaroo."),
        sent("We have visited an island.", "We has visited an island.", "We have visit an island.", "Us have visited an island."),
        sent("Walk on the safe pavement.", "Walk on the safe pavements.", "Walking on safe pavement.", "Walked in the pavement."),
        sent("You shouldn't cross on red.", "You shouldn't to cross on red.", "You should cross on red.", "You not should cross on red."),
        sent("The café is next to the bank.", "The café are next to bank.", "The café is next the bank.", "The café be next to bank."),
        sent("They have had a fun journey.", "They has had a fun journey.", "They have has a fun journey.", "They having a fun journey.")
    )

    // ROUND 5: Nature matters and School's out (46 questions)
    val round5: List<Pair<Int, Question>> = listOf(
        // Tier 0 (15)
        icon("recycle", "recycle", "password", "rubbish", "storm"),
        icon("snow", "snow", "wind", "sun", "recycle"),
        icon("wind", "wind", "sun", "snow", "flood"),
        icon("sun", "sun", "storm", "snow", "wind"),
        pic("🗑️", "rubbish", "keyboard", "website", "energy"),
        pic("⌨️", "keyboard", "rubbish", "plastic", "picnic"),
        pic("🏕️", "camping", "password", "rubbish", "keyboard"),
        pic("🧺", "picnic", "website", "plastic", "password"),
        pic("🔐", "password", "picnic", "camping", "coral"),
        pic("🌐", "website", "rubbish", "snorkeling", "hiking"),
        pic("🥾", "hiking", "keyboard", "download", "plastic"),
        pic("🤿", "snorkeling", "password", "rubbish", "keyboard"),
        odd(0, "keyboard", "recycle", "protect", "clean"),
        odd(0, "rubbish", "website", "password", "download"),
        odd(0, "plastic", "camping", "hiking", "snorkeling"),

        // Tier 1 (17)
        blank(1, "We must ___ paper and glass.", "recycle", "waste", "drop", "pollute"),
        blank(1, "Do not throw ___ into the sea.", "rubbish", "energy", "websites", "picnics"),
        blank(1, "Too much ___ harms sea turtles.", "plastic", "sunshine", "wind", "oxygen"),
        blank(1, "Turn off lights to save ___.", "energy", "rubbish", "plastic", "passwords"),
        blank(1, "We all help to ___ our oceans.", "protect", "litter", "pollute", "break"),
        blank(1, "The diver ___ found the pearl smiled.", "who", "which", "what", "where"),
        blank(1, "Here is the net ___ caught trash.", "that", "who", "whom", "whose"),
        blank(1, "The reef ___ glows is very healthy.", "which", "who", "whose", "whom"),
        blank(1, "I promise I ___ clean the beach.", "will", "did", "was", "having"),
        blank(1, "We ___ to wear life jackets.", "have", "has", "will", "would"),
        blank(1, "Ollie ___ like to go snorkeling.", "would", "will", "have", "going"),
        blank(1, "They are ___ to camp by the bay.", "going", "go", "will", "would"),
        blank(1, "Keep your ___ secret online.", "password", "keyboard", "picnic", "rubbish"),
        blank(1, "Type your story on a ___.", "keyboard", "website", "plastic", "tent"),
        blank(1, "Ask an adult before you ___ apps.", "download", "recycle", "camp", "hike"),
        opp(1, "clean → ?", "polluted", "fresh", "bright", "safe"),
        opp(1, "online → ?", "offline", "digital", "inside", "outside"),

        // Tier 2 (14)
        read("Our class will clean the shore. We recycle plastic bottles today.\nWhat will the class clean?", "the shore", "a website", "a keyboard", "a tent"),
        read("Marina is the girl who won. She made a poster about saving energy.\nWhat is her poster about?", "saving energy", "hiking boots", "passwords", "kayaks"),
        read("School is out on Friday! Kai is going to camp by Coral Lake.\nWhere will Kai camp?", "Coral Lake", "the school", "a website", "a road"),
        read("Ask Mum before going online. Never share your password with strangers.\nWhat must stay private?", "password", "camping", "rubbish", "picnic"),
        read("We have to protect coral reefs. Healthy reefs feed many bright fish.\nWhy protect coral reefs?", "feed fish", "make plastic", "drop trash", "hide keys"),
        read("Ollie would like to try kayaking. Leo would like a sunny picnic.\nWhat would Ollie like?", "kayaking", "hiking", "coding", "shopping"),
        read("This is the website that teaches kids. It shows safe sea games.\nWhat does the site show?", "sea games", "plastic bags", "rubbish bins", "keyboards"),
        sent("We will protect the ocean.", "We will protecting the ocean.", "We will to protect ocean.", "We willing protect ocean."),
        sent("The boy who helped is Kai.", "The boy which helped is Kai.", "The boy who help are Kai.", "The boy whom helped Kai."),
        sent("I would like to go camping.", "I would liking to camp.", "I would like go camping.", "Me would like to camp."),
        sent("They are going to snorkel.", "They is going to snorkel.", "They are go to snorkel.", "They going to snorkeling."),
        sent("We have to recycle plastic.", "We has to recycle plastic.", "We have recycle plastic.", "Us have to recycle plastic."),
        sent("Here is the fish that glows.", "Here is the fish who glows.", "Here are the fish that glow.", "Here is fish that glowing."),
        sent("Keep your password safe.", "Keep you password safe.", "Keeping your password safe.", "Keep your password safely.")
    )
}

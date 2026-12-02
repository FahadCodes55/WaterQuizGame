package com.example.data.generator

import com.example.data.model.MapLandmark
import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual

internal object EnglishMediumRounds4To5 {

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

    private fun map(tier: Int, prompt: String, visual: QuestionVisual.DirectionMap, answer: String, w1: String, w2: String, w3: String, clue: String): Pair<Int, Question> =
        tier to Question(prompt, listOf(answer, w1, w2, w3), 0, clue = clue, questionType = QuestionType.DIRECTION_MAP, visual = visual)

    private fun read(passageAndQuestion: String, answer: String, w1: String, w2: String, w3: String, clue: String): Pair<Int, Question> =
        2 to Question(passageAndQuestion, listOf(answer, w1, w2, w3), 0, clue = clue, questionType = QuestionType.MINI_READING)

    private fun sent(right: String, w1: String, w2: String, w3: String, clue: String): Pair<Int, Question> =
        2 to Question("Which sentence is right?", listOf(right, w1, w2, w3), 0, clue = clue, questionType = QuestionType.CORRECT_SENTENCE)

    // ROUND 4: Going places and Australia (46 questions)
    val round4: List<Pair<Int, Question>> = listOf(
        // Tier 0 (15)
        pic("🚦", "traffic light", "helmet", "ticket", "platform", "Shows red, amber, and green street signals."),
        pic("🪖", "helmet", "pavement", "ticket", "island", "Hard protective hat worn when riding bikes."),
        pic("🎫", "ticket", "helmet", "coast", "desert", "Paper pass needed to board buses or trains."),
        pic("🏝️", "island", "mountain", "desert", "platform", "Land completely surrounded by ocean water."),
        pic("⛰️", "mountain", "island", "coast", "pavement", "Very tall rocky peak rising high up."),
        pic("🏜️", "desert", "island", "storm", "coast", "Dry sandy land with almost zero rain."),
        pic("🧗", "climb", "crawl", "sleep", "bake", "Moving upward using hands and feet on rocks."),
        pic("🦘", "jump", "crawl", "sleep", "sail", "Springing high off the ground like a kangaroo."),
        pic("🚂", "train", "helmet", "pavement", "zebra crossing", "Long railway engine pulling cars on tracks."),
        icon("storm", "storm", "heatwave", "snow", "wind", "Dark clouds, heavy rain, and bright bolts."),
        icon("sun", "heatwave", "storm", "snow", "flood", "Many sunny days of very warm weather.", "Which hot weather?"),
        icon("wind", "wind", "snow", "storm", "sun", "Moving air blowing leaves and clouds."),
        odd(0, "banana", "helmet", "pavement", "traffic light", "Three help keep walkers and cyclists safe."),
        odd(0, "pillow", "ticket", "passenger", "platform", "Three belong to riding buses or trains."),
        odd(0, "soup", "island", "coast", "mountain", "Three are outdoor Earth landforms."),

        // Tier 1 (17)
        map(
            1, "Follow the path. Which way?",
            QuestionVisual.DirectionMap(
                cols = 3, rows = 2,
                landmarks = listOf(MapLandmark(0, 0, "🏫", "School", true)),
                startCol = 2, startRow = 1,
                path = listOf(2 to 1, 2 to 0, 0 to 0)
            ),
            "turn left", "turn right", "go back", "between",
            "Follow the blue line bending toward School."
        ),
        map(
            1, "Follow the arrow. Which way?",
            QuestionVisual.DirectionMap(
                cols = 3, rows = 2,
                landmarks = listOf(MapLandmark(1, 0, "🏖️", "Beach", true)),
                startCol = 1, startRow = 1,
                arrowDir = "up"
            ),
            "go straight", "turn left", "turn right", "behind",
            "Look at the arrow pointing directly ahead."
        ),
        map(
            1, "Follow the path to the park.",
            QuestionVisual.DirectionMap(
                cols = 3, rows = 2,
                landmarks = listOf(MapLandmark(2, 0, "🌳", "Park", true)),
                startCol = 0, startRow = 1,
                path = listOf(0 to 1, 0 to 0, 2 to 0)
            ),
            "turn right", "turn left", "opposite", "behind",
            "Follow the path bending toward Park."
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
            "between", "behind", "opposite", "above",
            "Café sits right in the middle of two places."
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
            "next to", "opposite", "behind", "under",
            "Shop sits right beside Bank."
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
            "opposite", "between", "inside", "behind",
            "Bank and Park sit directly facing each other."
        ),
        blank(1, "Cross the street at a ___.", "zebra crossing", "mountain", "desert", "platform", "Striped black-and-white path for safe walkers."),
        blank(1, "You ___ wear a bike helmet.", "should", "shouldn't", "never", "has", "Good safety advice to protect your head."),
        blank(1, "You ___ run across red lights.", "shouldn't", "should", "must", "have", "Strong advice NOT to do something unsafe."),
        blank(1, "Walk safely on the ___.", "pavement", "ocean", "orbit", "roof", "Safe walkway along the side of a road."),
        blank(1, "Wait for the train on ___ 2.", "platform", "pavement", "helmet", "desert", "Raised station edge where trains stop."),
        blank(1, "Every ___ needs a bus ticket.", "passenger", "mountain", "desert", "pavement", "A person riding inside a bus or train."),
        blank(1, "Marina ___ visited the reef twice.", "has", "have", "having", "was", "One person uses singular present perfect helper."),
        blank(1, "We ___ seen a wild kangaroo!", "have", "has", "is", "hadn't", "Plural subject pairs with plural helper."),
        blank(1, "Ollie has ___ across the bay.", "swum", "swim", "swam", "swims", "Past participle of 'swim' after 'has'."),
        blank(1, "A sunny ___ sits by the blue sea.", "coast", "platform", "traffic", "helmet", "Land meeting the bright blue ocean shore."),
        opp(1, "turn left → ?", "turn right", "go straight", "behind", "next to", "Opposite direction when steering."),

        // Tier 2 (14)
        read("Ollie wore a blue helmet. He rode along Australia's sunny coast.\nWhat kept Ollie safe?", "his helmet", "his ticket", "the desert", "a storm", "Think what cyclists wear on their heads."),
        read("Our long train journey took two hours. We left from platform three.\nWhere did the train leave?", "platform 3", "coast", "island", "pavement", "Look at the last words of sentence two."),
        read("Marina has visited Bondi Beach twice. She saw surfers ride waves.\nWho has Marina seen?", "surfers", "koalas", "trains", "clouds", "Check who Marina watched riding ocean waves."),
        read("A fierce heatwave hit the red desert. Koalas rested in cool shade.\nWhy did koalas rest?", "heatwave", "snowstorm", "flood", "earthquake", "Look at what weather struck the red desert."),
        read("Wait on the pavement by the lights. Cross when the green man glows.\nWhen should you cross?", "green glow", "red glow", "in traffic", "running", "Wait until the walking light turns this shade."),
        read("The baby lizard crawled under a rock. Then a wallaby jumped past.\nHow did the lizard move?", "crawled", "jumped", "flew", "sailed", "Check how the baby lizard moved under a rock."),
        read("Kai has climbed an island hill. From the top he saw boats.\nWhat has Kai climbed?", "an island hill", "a platform", "a bus", "a fence", "Read sentence one about Kai's climb."),
        sent("You should wear a helmet.", "You should to wear a helmet.", "You shouldn't wear helmet.", "You should wearing a helmet.", "Advice modal takes plain base verb plus article."),
        sent("She has seen a kangaroo.", "She have seen a kangaroo.", "She has saw a kangaroo.", "She seeing a kangaroo.", "Third person singular uses 'has' and participle."),
        sent("We have visited an island.", "We has visited an island.", "We have visit an island.", "Us have visited an island.", "Plural subject takes plural helper plus -ed verb."),
        sent("Walk on the safe pavement.", "Walk on the safe pavements.", "Walking on safe pavement.", "Walked in the pavement.", "Command begins with base verb and singular noun."),
        sent("You shouldn't cross on red.", "You shouldn't to cross on red.", "You should cross on red.", "You not should cross on red.", "Negative advice modal takes base verb directly."),
        sent("The café is next to the bank.", "The café are next to bank.", "The café is next the bank.", "The café be next to bank.", "Singular place uses 'is' plus two-word preposition."),
        sent("They have had a fun journey.", "They has had a fun journey.", "They have has a fun journey.", "They having a fun journey.", "Plural subject takes present perfect helper and participle.")
    )

    // ROUND 5: Nature matters and School's out (46 questions)
    val round5: List<Pair<Int, Question>> = listOf(
        // Tier 0 (15)
        icon("recycle", "recycle", "password", "rubbish", "storm", "Turn old paper and bottles into new items."),
        icon("snow", "snow", "wind", "sun", "recycle", "Soft white flakes falling during cold winters."),
        icon("wind", "wind", "sun", "snow", "flood", "Moving air blowing leaves across the ground."),
        icon("sun", "sun", "storm", "snow", "wind", "Shines bright yellow and warms Earth."),
        pic("🗑️", "rubbish", "keyboard", "website", "energy", "Trash thrown inside a waste bin."),
        pic("⌨️", "keyboard", "rubbish", "plastic", "picnic", "Buttons you press to type letters."),
        pic("🏕️", "camping", "password", "rubbish", "keyboard", "Sleeping outdoors inside a cozy tent."),
        pic("🧺", "picnic", "website", "plastic", "password", "Eating packed snacks together on grass."),
        pic("🔐", "password", "picnic", "camping", "coral", "Secret code keeping your account locked safe."),
        pic("🌐", "website", "rubbish", "snorkeling", "hiking", "An online page you visit with a browser."),
        pic("🥾", "hiking", "keyboard", "download", "plastic", "Walking long nature trails wearing sturdy boots."),
        pic("🤿", "snorkeling", "password", "rubbish", "keyboard", "Swimming with a mask and breathing tube."),
        odd(0, "keyboard", "recycle", "protect", "clean", "Three help care for nature. One is for typing."),
        odd(0, "rubbish", "website", "password", "download", "Three belong to computers and online safety."),
        odd(0, "plastic", "camping", "hiking", "snorkeling", "Three are fun outdoor holiday activities."),

        // Tier 1 (17)
        blank(1, "We must ___ paper and glass.", "recycle", "waste", "drop", "pollute", "Sorting bottles and paper to reuse materials."),
        blank(1, "Do not throw ___ into the sea.", "rubbish", "energy", "websites", "picnics", "Keep beaches clean by binning all waste."),
        blank(1, "Too much ___ harms sea turtles.", "plastic", "sunshine", "wind", "oxygen", "Man-made material used in bottles and bags."),
        blank(1, "Turn off lights to save ___.", "energy", "rubbish", "plastic", "passwords", "Power used by lamps, fans, and screens."),
        blank(1, "We all help to ___ our oceans.", "protect", "litter", "pollute", "break", "Means keeping sea life safe from harm."),
        blank(1, "The diver ___ found the pearl smiled.", "who", "which", "what", "where", "Relative pronoun for a person (like a diver)."),
        blank(1, "Here is the net ___ caught trash.", "that", "who", "whom", "whose", "Relative pronoun for things like a fishing net."),
        blank(1, "The reef ___ glows is very healthy.", "which", "who", "whose", "whom", "Relative pronoun for non-human things like reefs."),
        blank(1, "I promise I ___ clean the beach.", "will", "did", "was", "having", "Promise about the future uses this helper."),
        blank(1, "We ___ to wear life jackets.", "have", "has", "will", "would", "Plural duty before 'to' uses plural base verb."),
        blank(1, "Ollie ___ like to go snorkeling.", "would", "will", "have", "going", "Pairs with 'like to' for polite wishes."),
        blank(1, "They are ___ to camp by the bay.", "going", "go", "will", "would", "Future plan form after 'are' and before 'to'."),
        blank(1, "Keep your ___ secret online.", "password", "keyboard", "picnic", "rubbish", "Private secret code that locks your account."),
        blank(1, "Type your story on a ___.", "keyboard", "website", "plastic", "tent", "Device with letter keys used for typing."),
        blank(1, "Ask an adult before you ___ apps.", "download", "recycle", "camp", "hike", "Save new programs or files onto a device."),
        opp(1, "clean → ?", "polluted", "fresh", "bright", "safe", "Dirty water or air harmed by waste."),
        opp(1, "online → ?", "offline", "digital", "inside", "outside", "Disconnected from the internet."),

        // Tier 2 (14)
        read("Our class will clean the shore. We recycle plastic bottles today.\nWhat will the class clean?", "the shore", "a website", "a keyboard", "a tent", "Read sentence one for where kids help."),
        read("Marina is the girl who won. She made a poster about saving energy.\nWhat is her poster about?", "saving energy", "hiking boots", "passwords", "kayaks", "Check the last words of sentence two."),
        read("School is out on Friday! Kai is going to camp by Coral Lake.\nWhere will Kai camp?", "Coral Lake", "the school", "a website", "a road", "Look at where Kai plans to pitch his tent."),
        read("Ask Mum before going online. Never share your password with strangers.\nWhat must stay private?", "password", "camping", "rubbish", "picnic", "Check what must stay secret from strangers."),
        read("We have to protect coral reefs. Healthy reefs feed many bright fish.\nWhy protect coral reefs?", "feed fish", "make plastic", "drop trash", "hide keys", "Look at how healthy coral reefs help sea life."),
        read("Ollie would like to try kayaking. Leo would like a sunny picnic.\nWhat would Ollie like?", "kayaking", "hiking", "coding", "shopping", "Check Ollie's choice in sentence one."),
        read("This is the website that teaches kids. It shows safe sea games.\nWhat does the site show?", "sea games", "plastic bags", "rubbish bins", "keyboards", "Look at the last two words of sentence two."),
        sent("We will protect the ocean.", "We will protecting the ocean.", "We will to protect ocean.", "We willing protect ocean.", "Future promise uses modal helper plus base verb."),
        sent("The boy who helped is Kai.", "The boy which helped is Kai.", "The boy who help are Kai.", "The boy whom helped Kai.", "Person relative clause takes human pronoun and past verb."),
        sent("I would like to go camping.", "I would liking to camp.", "I would like go camping.", "Me would like to camp.", "Polite wish pairs modal, infinitive marker, and -ing hobby."),
        sent("They are going to snorkel.", "They is going to snorkel.", "They are go to snorkel.", "They going to snorkeling.", "Plural pronoun takes 'are' plus future intention phrase."),
        sent("We have to recycle plastic.", "We has to recycle plastic.", "We have recycle plastic.", "Us have to recycle plastic.", "Plural obligation uses base helper plus infinitive."),
        sent("Here is the fish that glows.", "Here is the fish who glows.", "Here are the fish that glow.", "Here is fish that glowing.", "Thing relative clause pairs singular verb with non-human pronoun."),
        sent("Keep your password safe.", "Keep you password safe.", "Keeping your password safe.", "Keep your password safely.", "Command ends with plain adjective describing state.")
    )
}

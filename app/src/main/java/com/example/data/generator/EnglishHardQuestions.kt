package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual

object EnglishHardQuestions {
    val list: List<Question> = listOf(
        // 1. Verbs (18 questions)
        Question("Which word is an action verb?", listOf("Jump", "Blue", "Pencil", "Cloud"), 0),
        Question("Which word is an action verb?", listOf("Dance", "Apple", "Chair", "Table"), 0),
        Question("Which word is an action verb?", listOf("Listen", "Quiet", "Music", "Soft"), 0),
        Question("Which word is an action verb?", listOf("Build", "House", "Bricks", "Heavy"), 0),
        Question("Which word is an action verb?", listOf("Write", "Paper", "Story", "Desk"), 0),
        Question("Which word is an action verb?", listOf("Explore", "Island", "Map", "Cave"), 0),
        Question("Which word is an action verb?", listOf("Climb", "Mountain", "Rock", "Steep"), 0),
        Question("Which word is an action verb?", listOf("Whisper", "Silent", "Voice", "Gentle"), 0),
        Question("Choose the verb: 'Dolphins leap high.'", listOf("leap", "high", "Dolphins", "water"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐬")),
        Question("Choose the verb: 'The ship sailed away.'", listOf("sailed", "away", "ship", "The"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🚢")),
        Question("Choose the verb: 'Birds sing sweet songs.'", listOf("sing", "sweet", "songs", "Birds"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐦")),
        Question("Choose the verb: 'The diver swims deep.'", listOf("swims", "deep", "diver", "The"), 0),
        Question("Choose the verb: 'Stars shine at night.'", listOf("shine", "night", "Stars", "dark"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("⭐")),
        Question("Choose the verb: 'Children play outside.'", listOf("play", "outside", "Children", "fun"), 0),
        Question("Choose the verb: 'Frogs catch bugs.'", listOf("catch", "bugs", "Frogs", "pond"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐸")),
        Question("Choose the verb: 'Waves crash on shore.'", listOf("crash", "shore", "Waves", "on"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🌊")),
        Question("Choose the verb: 'Turtles glide underwater.'", listOf("glide", "underwater", "Turtles", "calm"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐢")),
        Question("Choose the verb: 'Eagles soar above hills.'", listOf("soar", "above", "hills", "Eagles"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🦅")),

        // 2. Adjectives (18 questions)
        Question("Which word is an adjective?", listOf("Colorful", "Color", "Paint", "Brush"), 0),
        Question("Which word is an adjective?", listOf("Gentle", "Breeze", "Wind", "Blow"), 0),
        Question("Which word is an adjective?", listOf("Bright", "Sun", "Shine", "Sky"), 0),
        Question("Which word is an adjective?", listOf("Huge", "Whale", "Ocean", "Water"), 0),
        Question("Which word is an adjective?", listOf("Playful", "Play", "Game", "Toy"), 0),
        Question("Which word is an adjective?", listOf("Sweet", "Sugar", "Candy", "Bake"), 0),
        Question("Which word is an adjective?", listOf("Sparkling", "Diamond", "Treasure", "Chest"), 0),
        Question("Which word is an adjective?", listOf("Curious", "Explore", "Island", "Search"), 0),
        Question("Choose the adjective: 'The brave diver explored.'", listOf("brave", "diver", "explored", "The"), 0),
        Question("Choose the adjective: 'We saw a giant turtle.'", listOf("giant", "turtle", "saw", "We"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐢")),
        Question("Choose the adjective: 'The clear water was cool.'", listOf("clear", "water", "was", "sea"), 0),
        Question("Choose the adjective: 'She wore a warm jacket.'", listOf("warm", "jacket", "wore", "She"), 0),
        Question("Choose the adjective: 'A clever dolphin swam by.'", listOf("clever", "dolphin", "swam", "by"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐬")),
        Question("Choose the adjective: 'The tiny fish hid away.'", listOf("tiny", "fish", "hid", "away"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐠")),
        Question("Choose the adjective: 'Fresh fruit tastes yummy.'", listOf("Fresh", "fruit", "tastes", "food"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🍓")),
        Question("Choose the adjective: 'Golden coins filled the chest.'", listOf("Golden", "coins", "filled", "chest"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🪙")),
        Question("Choose the adjective: 'A noisy crab snapped fast.'", listOf("noisy", "crab", "snapped", "fast"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🦀")),
        Question("Choose the adjective: 'Soft sand warmed our toes.'", listOf("Soft", "sand", "warmed", "toes"), 0),

        // 3. Synonyms (18 questions)
        Question("What is a synonym for 'Glad'?", listOf("Happy", "Tired", "Angry", "Cold"), 0),
        Question("What is a synonym for 'Quick'?", listOf("Fast", "Slow", "Heavy", "Dull"), 0),
        Question("What is a synonym for 'Shut'?", listOf("Close", "Open", "Break", "Throw"), 0),
        Question("What is a synonym for 'Smart'?", listOf("Clever", "Silly", "Clumsy", "Weak"), 0),
        Question("What is a synonym for 'Large'?", listOf("Big", "Small", "Tiny", "Narrow"), 0),
        Question("What is a synonym for 'Tiny'?", listOf("Small", "Huge", "Giant", "Heavy"), 0),
        Question("What is a synonym for 'Brave'?", listOf("Courageous", "Afraid", "Scared", "Shy"), 0),
        Question("What is a synonym for 'Silent'?", listOf("Quiet", "Loud", "Noisy", "Wild"), 0),
        Question("What is a synonym for 'Neat'?", listOf("Tidy", "Messy", "Dirty", "Broken"), 0),
        Question("What is a synonym for 'Simple'?", listOf("Easy", "Hard", "Difficult", "Strange"), 0),
        Question("What is a synonym for 'Begin'?", listOf("Start", "Stop", "End", "Wait"), 0),
        Question("What is a synonym for 'Finish'?", listOf("End", "Start", "Begin", "Open"), 0),
        Question("What is a synonym for 'Gleam'?", listOf("Shine", "Fade", "Darken", "Hide"), 0),
        Question("What is a synonym for 'Calm'?", listOf("Peaceful", "Stormy", "Angry", "Loud"), 0),
        Question("What is a synonym for 'Wealthy'?", listOf("Rich", "Poor", "Empty", "Weak"), 0),
        Question("What is a synonym for 'Gaze'?", listOf("Look", "Sleep", "Run", "Jump"), 0),
        Question("What is a synonym for 'Chilly'?", listOf("Cold", "Warm", "Hot", "Dry"), 0),
        Question("What is a synonym for 'Joyful'?", listOf("Cheerful", "Gloomy", "Sad", "Bored"), 0),

        // 4. Sentence Completion (18 questions)
        Question("The sea turtle swam ___ through the clear water.", listOf("gracefully", "loud", "sandwich", "yesterday"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐢"), spokenText = "The sea turtle swam blank through the clear water."),
        Question("We must ___ quietly when reading in the library.", listOf("sit", "shout", "dance", "splash"), 0, spokenText = "We must blank quietly when reading in the library."),
        Question("The cheerful puppy was ___ to see its friends.", listOf("excited", "bored", "angry", "asleep"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐶"), spokenText = "The cheerful puppy was blank to see its friends."),
        Question("She shared her snacks because she is ___.", listOf("kind", "greedy", "mean", "grumpy"), 0, spokenText = "She shared her snacks because she is blank."),
        Question("The submarine glided ___ into the calm sea.", listOf("safely", "roughly", "noisily", "bitterly"), 0, spokenText = "The submarine glided blank into the calm sea."),
        Question("Children built a big sandcastle on the sunny ___.", listOf("beach", "kitchen", "sofa", "closet"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🏖️"), spokenText = "Children built a big sandcastle on the sunny blank."),
        Question("The diver checked his gear before taking the ___.", listOf("dive", "nap", "train", "bus"), 0, spokenText = "The diver checked his gear before taking the blank."),
        Question("Always look both ways before you ___ the street.", listOf("cross", "sleep", "sing", "write"), 0, spokenText = "Always look both ways before you blank the street."),
        Question("Bright stars ___ in the clear night sky.", listOf("twinkled", "barked", "melted", "cried"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("✨"), spokenText = "Bright stars blank in the clear night sky."),
        Question("He solved the tricky puzzle with great ___.", listOf("care", "shoes", "sand", "water"), 0, spokenText = "He solved the tricky puzzle with great blank."),
        Question("The coral reef is a healthy home for sea ___.", listOf("life", "cars", "tables", "spoons"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🪸"), spokenText = "The coral reef is a healthy home for sea blank."),
        Question("We packed our warm coats for the winter ___.", listOf("trip", "dinner", "spoon", "desk"), 0, spokenText = "We packed our warm coats for the winter blank."),
        Question("Gentle waves washed shells onto the warm ___.", listOf("sand", "bed", "ceiling", "cloud"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐚"), spokenText = "Gentle waves washed shells onto the warm blank."),
        Question("The wise owl perched silently on a high ___.", listOf("branch", "pillow", "shoe", "boat"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🦉"), spokenText = "The wise owl perched silently on a high blank."),
        Question("After the rain, a colorful ___ stretched across the sky.", listOf("rainbow", "hammer", "bucket", "pencil"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🌈"), spokenText = "After the rain, a colorful blank stretched across the sky."),
        Question("The hungry whale opened its mouth to ___.", listOf("feed", "read", "draw", "type"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐳"), spokenText = "The hungry whale opened its mouth to blank."),
        Question("Explorer scouts use a ___ to find north.", listOf("compass", "spoon", "blanket", "banana"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🧭"), spokenText = "Explorer scouts use a blank to find north."),
        Question("Our team worked together to ___ the reef.", listOf("protect", "forget", "ignore", "drop"), 0, spokenText = "Our team worked together to blank the reef.")
    )
}

package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual

object EnglishHardQuestions {
    val list: List<Question> = listOf(
        // 1. Verbs (18 questions)
        Question("Which word is an action verb?", listOf("Jump", "Blue", "Pencil", "Cloud"), 0, clue = "Look for something you can do with your body."),
        Question("Which word is an action verb?", listOf("Dance", "Apple", "Chair", "Table"), 0, clue = "Pick the word showing movement, not a thing."),
        Question("Which word is an action verb?", listOf("Listen", "Quiet", "Music", "Soft"), 0, clue = "Look for the action you do with your ears."),
        Question("Which word is an action verb?", listOf("Build", "House", "Bricks", "Heavy"), 0, clue = "Pick the doing word for putting things together."),
        Question("Which word is an action verb?", listOf("Write", "Paper", "Story", "Desk"), 0, clue = "Look for the action you do with a pencil."),
        Question("Which word is an action verb?", listOf("Explore", "Island", "Map", "Cave"), 0, clue = "Pick the doing word meaning travel and discover."),
        Question("Which word is an action verb?", listOf("Climb", "Mountain", "Rock", "Steep"), 0, clue = "Look for the action of going up a steep slope."),
        Question("Which word is an action verb?", listOf("Whisper", "Silent", "Voice", "Gentle"), 0, clue = "Pick the doing word for speaking very softly."),
        Question("Choose the verb: 'Dolphins leap high.'", listOf("leap", "high", "Dolphins", "water"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐬"), clue = "Which word tells what dolphins do?"),
        Question("Choose the verb: 'The ship sailed away.'", listOf("sailed", "away", "ship", "The"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🚢"), clue = "Look for the past-tense movement word."),
        Question("Choose the verb: 'Birds sing sweet songs.'", listOf("sing", "sweet", "songs", "Birds"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐦"), clue = "Which word tells what birds do?"),
        Question("Choose the verb: 'The diver swims deep.'", listOf("swims", "deep", "diver", "The"), 0, clue = "Which word tells what the diver does?"),
        Question("Choose the verb: 'Stars shine at night.'", listOf("shine", "night", "Stars", "dark"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("⭐"), clue = "Pick the action showing what stars do."),
        Question("Choose the verb: 'Children play outside.'", listOf("play", "outside", "Children", "fun"), 0, clue = "Which word shows what children do?"),
        Question("Choose the verb: 'Frogs catch bugs.'", listOf("catch", "bugs", "Frogs", "pond"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐸"), clue = "Pick the action the frogs perform."),
        Question("Choose the verb: 'Waves crash on shore.'", listOf("crash", "shore", "Waves", "on"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🌊"), clue = "Which word describes what the waves do?"),
        Question("Choose the verb: 'Turtles glide underwater.'", listOf("glide", "underwater", "Turtles", "calm"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐢"), clue = "Pick the smooth movement word for turtles."),
        Question("Choose the verb: 'Eagles soar above hills.'", listOf("soar", "above", "hills", "Eagles"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🦅"), clue = "Which word means flying high in the air?"),

        // 2. Adjectives (18 questions)
        Question("Which word is an adjective?", listOf("Colorful", "Color", "Paint", "Brush"), 0, clue = "Look for a describing word ending in -ful."),
        Question("Which word is an adjective?", listOf("Gentle", "Breeze", "Wind", "Blow"), 0, clue = "Pick the word describing how soft a breeze feels."),
        Question("Which word is an adjective?", listOf("Bright", "Sun", "Shine", "Sky"), 0, clue = "Pick the describing word for strong light."),
        Question("Which word is an adjective?", listOf("Huge", "Whale", "Ocean", "Water"), 0, clue = "Look for a word describing great size."),
        Question("Which word is an adjective?", listOf("Playful", "Play", "Game", "Toy"), 0, clue = "Pick the describing word ending in -ful."),
        Question("Which word is an adjective?", listOf("Sweet", "Sugar", "Candy", "Bake"), 0, clue = "Look for a word describing taste."),
        Question("Which word is an adjective?", listOf("Sparkling", "Diamond", "Treasure", "Chest"), 0, clue = "Pick the word describing how a gem looks."),
        Question("Which word is an adjective?", listOf("Curious", "Explore", "Island", "Search"), 0, clue = "Pick the word describing someone eager to learn."),
        Question("Choose the adjective: 'The brave diver explored.'", listOf("brave", "diver", "explored", "The"), 0, clue = "Which word describes the diver?"),
        Question("Choose the adjective: 'We saw a giant turtle.'", listOf("giant", "turtle", "saw", "We"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐢"), clue = "Which word describes the turtle's size?"),
        Question("Choose the adjective: 'The clear water was cool.'", listOf("clear", "water", "was", "sea"), 0, clue = "Look for the describing word right before 'water'."),
        Question("Choose the adjective: 'She wore a warm jacket.'", listOf("warm", "jacket", "wore", "She"), 0, clue = "Which word describes how the jacket feels?"),
        Question("Choose the adjective: 'A clever dolphin swam by.'", listOf("clever", "dolphin", "swam", "by"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐬"), clue = "Which word describes the dolphin's mind?"),
        Question("Choose the adjective: 'The tiny fish hid away.'", listOf("tiny", "fish", "hid", "away"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐠"), clue = "Which word describes the fish's size?"),
        Question("Choose the adjective: 'Fresh fruit tastes yummy.'", listOf("Fresh", "fruit", "tastes", "food"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🍓"), clue = "Which word before 'fruit' describes it?"),
        Question("Choose the adjective: 'Golden coins filled the chest.'", listOf("Golden", "coins", "filled", "chest"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🪙"), clue = "Which word describes the color of the coins?"),
        Question("Choose the adjective: 'A noisy crab snapped fast.'", listOf("noisy", "crab", "snapped", "fast"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🦀"), clue = "Which word before 'crab' describes it?"),
        Question("Choose the adjective: 'Soft sand warmed our toes.'", listOf("Soft", "sand", "warmed", "toes"), 0, clue = "Which word describes how the sand feels?"),

        // 3. Synonyms (18 questions)
        Question("What is a synonym for 'Glad'?", listOf("Happy", "Tired", "Angry", "Cold"), 0, clue = "A joyful feeling with a big smile."),
        Question("What is a synonym for 'Quick'?", listOf("Fast", "Slow", "Heavy", "Dull"), 0, clue = "Moving with great speed."),
        Question("What is a synonym for 'Shut'?", listOf("Close", "Open", "Break", "Throw"), 0, clue = "What you do to keep a door latched."),
        Question("What is a synonym for 'Smart'?", listOf("Clever", "Silly", "Clumsy", "Weak"), 0, clue = "Good at thinking and solving problems."),
        Question("What is a synonym for 'Large'?", listOf("Big", "Small", "Tiny", "Narrow"), 0, clue = "Taking up lots of space."),
        Question("What is a synonym for 'Tiny'?", listOf("Small", "Huge", "Giant", "Heavy"), 0, clue = "Little in size, like a pebble."),
        Question("What is a synonym for 'Brave'?", listOf("Courageous", "Afraid", "Scared", "Shy"), 0, clue = "Not letting fear stop you."),
        Question("What is a synonym for 'Silent'?", listOf("Quiet", "Loud", "Noisy", "Wild"), 0, clue = "Making almost no sound at all."),
        Question("What is a synonym for 'Neat'?", listOf("Tidy", "Messy", "Dirty", "Broken"), 0, clue = "Clean, orderly, and put away."),
        Question("What is a synonym for 'Simple'?", listOf("Easy", "Hard", "Difficult", "Strange"), 0, clue = "Not tricky or hard to do."),
        Question("What is a synonym for 'Begin'?", listOf("Start", "Stop", "End", "Wait"), 0, clue = "What you do at the very opening."),
        Question("What is a synonym for 'Finish'?", listOf("End", "Start", "Begin", "Open"), 0, clue = "Reaching the very last part."),
        Question("What is a synonym for 'Gleam'?", listOf("Shine", "Fade", "Darken", "Hide"), 0, clue = "Glow brightly with reflected light."),
        Question("What is a synonym for 'Calm'?", listOf("Peaceful", "Stormy", "Angry", "Loud"), 0, clue = "Still, gentle, and relaxed."),
        Question("What is a synonym for 'Wealthy'?", listOf("Rich", "Poor", "Empty", "Weak"), 0, clue = "Having plenty of treasure or money."),
        Question("What is a synonym for 'Gaze'?", listOf("Look", "Sleep", "Run", "Jump"), 0, clue = "Stare steadily with your eyes."),
        Question("What is a synonym for 'Chilly'?", listOf("Cold", "Warm", "Hot", "Dry"), 0, clue = "Crisp and wintry temperature."),
        Question("What is a synonym for 'Joyful'?", listOf("Cheerful", "Gloomy", "Sad", "Bored"), 0, clue = "Full of brightness and delight."),

        // 4. Sentence Completion (18 questions)
        Question("The sea turtle swam ___ through the clear water.", listOf("gracefully", "loud", "sandwich", "yesterday"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐢"), spokenText = "The sea turtle swam blank through the clear water.", clue = "Pick an adverb telling how smoothly it swam."),
        Question("We must ___ quietly when reading in the library.", listOf("sit", "shout", "dance", "splash"), 0, spokenText = "We must blank quietly when reading in the library.", clue = "Calm action expected in a reading room."),
        Question("The cheerful puppy was ___ to see its friends.", listOf("excited", "bored", "angry", "asleep"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐶"), spokenText = "The cheerful puppy was blank to see its friends.", clue = "Happy, bouncy feeling when greeting pals."),
        Question("She shared her snacks because she is ___.", listOf("kind", "greedy", "mean", "grumpy"), 0, spokenText = "She shared her snacks because she is blank.", clue = "Friendly quality of someone who shares."),
        Question("The submarine glided ___ into the calm sea.", listOf("safely", "roughly", "noisily", "bitterly"), 0, spokenText = "The submarine glided blank into the calm sea.", clue = "Calm sea calls for a smooth, safe dive."),
        Question("Children built a big sandcastle on the sunny ___.", listOf("beach", "kitchen", "sofa", "closet"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🏖️"), spokenText = "Children built a big sandcastle on the sunny blank.", clue = "Sandy place beside the ocean waves."),
        Question("The diver checked his gear before taking the ___.", listOf("dive", "nap", "train", "bus"), 0, spokenText = "The diver checked his gear before taking the blank.", clue = "Plunging down into the water."),
        Question("Always look both ways before you ___ the street.", listOf("cross", "sleep", "sing", "write"), 0, spokenText = "Always look both ways before you blank the street.", clue = "Action for walking to the other side."),
        Question("Bright stars ___ in the clear night sky.", listOf("twinkled", "barked", "melted", "cried"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("✨"), spokenText = "Bright stars blank in the clear night sky.", clue = "How starlight flickers softly above."),
        Question("He solved the tricky puzzle with great ___.", listOf("care", "shoes", "sand", "water"), 0, spokenText = "He solved the tricky puzzle with great blank.", clue = "Paying close, patient attention."),
        Question("The coral reef is a healthy home for sea ___.", listOf("life", "cars", "tables", "spoons"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🪸"), spokenText = "The coral reef is a healthy home for sea blank.", clue = "Living fish and creatures in the ocean."),
        Question("We packed our warm coats for the winter ___.", listOf("trip", "dinner", "spoon", "desk"), 0, spokenText = "We packed our warm coats for the winter blank.", clue = "Packing luggage means going on a journey."),
        Question("Gentle waves washed shells onto the warm ___.", listOf("sand", "bed", "ceiling", "cloud"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐚"), spokenText = "Gentle waves washed shells onto the warm blank.", clue = "Tiny golden grains along the shore."),
        Question("The wise owl perched silently on a high ___.", listOf("branch", "pillow", "shoe", "boat"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🦉"), spokenText = "The wise owl perched silently on a high blank.", clue = "Part of a tree where birds land."),
        Question("After the rain, a colorful ___ stretched across the sky.", listOf("rainbow", "hammer", "bucket", "pencil"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🌈"), spokenText = "After the rain, a colorful blank stretched across the sky.", clue = "Bright arch of colors when sun follows rain."),
        Question("The hungry whale opened its mouth to ___.", listOf("feed", "read", "draw", "type"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐳"), spokenText = "The hungry whale opened its mouth to blank.", clue = "What a hungry animal needs to do."),
        Question("Explorer scouts use a ___ to find north.", listOf("compass", "spoon", "blanket", "banana"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🧭"), spokenText = "Explorer scouts use a blank to find north.", clue = "Pocket tool with a magnetic needle."),
        Question("Our team worked together to ___ the reef.", listOf("protect", "forget", "ignore", "drop"), 0, spokenText = "Our team worked together to blank the reef.", clue = "Keep sea habitats safe from harm.")
    )
}

package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual

object EnglishMediumQuestions {
    val list: List<Question> = listOf(
        // 1. Opposites (18 questions)
        Question("What is the opposite of 'Big'?", listOf("Small", "Loud", "Heavy", "Green"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐘")),
        Question("What is the opposite of 'Hot'?", listOf("Cold", "Tall", "Sweet", "Fast"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🔥")),
        Question("What is the opposite of 'Up'?", listOf("Down", "Near", "Wide", "Over"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("⬆️")),
        Question("What is the opposite of 'Happy'?", listOf("Sad", "Soft", "Round", "Pink"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("😊")),
        Question("What is the opposite of 'Fast'?", listOf("Slow", "High", "Clean", "Loud"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐆")),
        Question("What is the opposite of 'Day'?", listOf("Night", "Morning", "Sun", "Noon"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("☀️")),
        Question("What is the opposite of 'Open'?", listOf("Closed", "Bright", "Far", "Kind"), 0),
        Question("What is the opposite of 'Quiet'?", listOf("Loud", "Calm", "Shy", "Soft"), 0),
        Question("What is the opposite of 'Clean'?", listOf("Dirty", "Shiny", "Bright", "Neat"), 0),
        Question("What is the opposite of 'Soft'?", listOf("Hard", "Warm", "Gentle", "Fluffy"), 0),
        Question("What is the opposite of 'Tall'?", listOf("Short", "Long", "Wide", "Huge"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🦒")),
        Question("What is the opposite of 'Light'?", listOf("Dark", "Bright", "Clear", "Sunny"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("💡")),
        Question("What is the opposite of 'Near'?", listOf("Far", "Close", "Deep", "Next"), 0),
        Question("What is the opposite of 'Young'?", listOf("Old", "New", "Fresh", "Small"), 0),
        Question("What is the opposite of 'Good'?", listOf("Bad", "Nice", "Kind", "Fair"), 0),
        Question("What is the opposite of 'Cold'?", listOf("Hot", "Cool", "Wet", "Dry"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🧊")),
        Question("What is the opposite of 'Wet'?", listOf("Dry", "Cold", "Soft", "Fast"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("💧")),
        Question("What is the opposite of 'Full'?", listOf("Empty", "Heavy", "Bright", "Round"), 0),

        // 2. Singular and plural with pictures (18 questions)
        Question("One cat, two ___", listOf("cats", "cat", "cates", "cating"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐱"), spokenText = "One cat, two blank"),
        Question("One dog, two ___", listOf("dogs", "dog", "doges", "doging"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐶"), spokenText = "One dog, two blank"),
        Question("One bird, two ___", listOf("birds", "bird", "birdes", "birdies"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐦"), spokenText = "One bird, two blank"),
        Question("One fish, two ___", listOf("fish", "fishs", "fished", "fishing"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐟"), spokenText = "One fish, two blank"),
        Question("One book, two ___", listOf("books", "book", "bookes", "booking"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("📖"), spokenText = "One book, two blank"),
        Question("One ball, two ___", listOf("balls", "ball", "balles", "balling"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("⚽"), spokenText = "One ball, two blank"),
        Question("One frog, two ___", listOf("frogs", "frog", "froges", "frogging"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐸"), spokenText = "One frog, two blank"),
        Question("One tree, two ___", listOf("trees", "tree", "treeses", "treeing"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🌳"), spokenText = "One tree, two blank"),
        Question("One duck, two ___", listOf("ducks", "duck", "duckes", "ducking"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🦆"), spokenText = "One duck, two blank"),
        Question("One star, two ___", listOf("stars", "star", "stares", "staring"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("⭐"), spokenText = "One star, two blank"),
        Question("One boat, two ___", listOf("boats", "boat", "boates", "boating"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("⛵"), spokenText = "One boat, two blank"),
        Question("One apple, two ___", listOf("apples", "apple", "appls", "appling"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🍎"), spokenText = "One apple, two blank"),
        Question("One fox, two ___", listOf("foxes", "fox", "foxs", "foxing"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🦊"), spokenText = "One fox, two blank"),
        Question("One bus, two ___", listOf("buses", "bus", "busies", "busing"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🚌"), spokenText = "One bus, two blank"),
        Question("One mouse, two ___", listOf("mice", "mouses", "mices", "mouse"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐭"), spokenText = "One mouse, two blank"),
        Question("One foot, two ___", listOf("feet", "foots", "feets", "foot"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🦶"), spokenText = "One foot, two blank"),
        Question("One tooth, two ___", listOf("teeth", "tooths", "teeths", "tooth"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🦷"), spokenText = "One tooth, two blank"),
        Question("One child, two ___", listOf("children", "childs", "childes", "childrens"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🧒"), spokenText = "One child, two blank"),

        // 3. Rhyming with pictures (16 questions)
        Question("Which word rhymes with Cat?", listOf("Hat", "Dog", "Sun", "Cup"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐱")),
        Question("Which word rhymes with Dog?", listOf("Frog", "Cat", "Duck", "Cow"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐶")),
        Question("Which word rhymes with Sun?", listOf("Run", "Star", "Moon", "Sky"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("☀️")),
        Question("Which word rhymes with Fish?", listOf("Dish", "Frog", "Crab", "Ship"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐟")),
        Question("Which word rhymes with Tree?", listOf("Bee", "Ant", "Fly", "Worm"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🌳")),
        Question("Which word rhymes with Star?", listOf("Car", "Moon", "Bird", "Boat"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("⭐")),
        Question("Which word rhymes with Boat?", listOf("Coat", "Shoe", "Sock", "Hat"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("⛵")),
        Question("Which word rhymes with Cake?", listOf("Lake", "Milk", "Pie", "Bread"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🎂")),
        Question("Which word rhymes with Fox?", listOf("Box", "Hat", "Bear", "Wolf"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🦊")),
        Question("Which word rhymes with King?", listOf("Ring", "Queen", "Crown", "Gold"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("👑")),
        Question("Which word rhymes with Train?", listOf("Rain", "Bus", "Car", "Truck"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🚂")),
        Question("Which word rhymes with Bear?", listOf("Chair", "Lion", "Tiger", "Deer"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐻")),
        Question("Which word rhymes with Duck?", listOf("Truck", "Swan", "Pond", "Frog"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🦆")),
        Question("Which word rhymes with Mouse?", listOf("House", "Cheese", "Cat", "Bird"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐭")),
        Question("Which word rhymes with Clock?", listOf("Sock", "Watch", "Hand", "Bell"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🕰️")),
        Question("Which word rhymes with Key?", listOf("Sea", "Door", "Lock", "Gate"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🔑")),

        // 4. Short sentences with a missing word (18 questions)
        Question("The frog can ___ in the pond.", listOf("jump", "bake", "drive", "type"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐸"), spokenText = "The frog can blank in the pond."),
        Question("Birds ___ high in the blue sky.", listOf("fly", "sail", "walk", "sleep"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐦"), spokenText = "Birds blank high in the blue sky."),
        Question("Fish ___ happily in the water.", listOf("swim", "read", "climb", "bark"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐠"), spokenText = "Fish blank happily in the water."),
        Question("The sun is warm and ___.", listOf("bright", "sour", "cold", "foggy"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("☀️"), spokenText = "The sun is warm and blank."),
        Question("I ___ an apple every day.", listOf("eat", "fly", "wear", "drive"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🍎"), spokenText = "I blank an apple every day."),
        Question("The dog likes to ___ the ball.", listOf("catch", "wash", "color", "sing"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐶"), spokenText = "The dog likes to blank the ball."),
        Question("We ___ nice books at school.", listOf("read", "cook", "brush", "jump"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("📖"), spokenText = "We blank nice books at school."),
        Question("She drinks a cold glass of ___.", listOf("milk", "sand", "pencil", "paper"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🥛"), spokenText = "She drinks a cold glass of blank."),
        Question("The baby went to ___ in the bed.", listOf("sleep", "drive", "swim", "fly"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🛏️"), spokenText = "The baby went to blank in the bed."),
        Question("We wash our hands with warm ___.", listOf("water", "rocks", "grass", "wood"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("💧"), spokenText = "We wash our hands with warm blank."),
        Question("The turtle walks very ___.", listOf("slowly", "loudly", "tall", "blue"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐢"), spokenText = "The turtle walks very blank."),
        Question("Bees make sweet ___ in their hive.", listOf("honey", "snow", "mud", "salt"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐝"), spokenText = "Bees make sweet blank in their hive."),
        Question("We ride the yellow ___ to school.", listOf("bus", "boat", "bed", "cup"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🚌"), spokenText = "We ride the yellow blank to school."),
        Question("At night, bright ___ shine above.", listOf("stars", "trees", "boats", "shoes"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("⭐"), spokenText = "At night, bright blank shine above."),
        Question("Use a warm ___ when it snows.", listOf("coat", "fork", "spoon", "drum"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("❄️"), spokenText = "Use a warm blank when it snows."),
        Question("The bunny likes to eat orange ___.", listOf("carrots", "stones", "socks", "pencils"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐰"), spokenText = "The bunny likes to eat orange blank."),
        Question("We sail across the ocean in a ___.", listOf("boat", "chair", "table", "clock"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("⛵"), spokenText = "We sail across the ocean in a blank."),
        Question("The happy monkey climbed up the ___.", listOf("tree", "cloud", "shoe", "plate"), 0, questionType = QuestionType.PICTURE_SINGLE, visual = QuestionVisual.SingleEmoji("🐒"), spokenText = "The happy monkey climbed up the blank.")
    )
}

package com.example.data.generator

import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.model.QuestionVisual

object EnglishEasyQuestions {

    private fun picWord(
        emoji: String,
        word: String,
        wrong1: String,
        wrong2: String,
        wrong3: String,
        clue: String
    ) = Question(
        prompt = "What is this?",
        options = listOf(word, wrong1, wrong2, wrong3),
        correctIndex = 0,
        questionType = QuestionType.PICTURE_SINGLE,
        visual = QuestionVisual.SingleEmoji(emoji),
        spokenText = "What is shown in the picture?",
        clue = clue
    )

    private fun firstLetter(
        emoji: String,
        word: String,
        correctLetter: String,
        w1: String,
        w2: String,
        w3: String
    ) = Question(
        prompt = "First letter of $word?",
        options = listOf(correctLetter, w1, w2, w3),
        correctIndex = 0,
        questionType = QuestionType.PICTURE_SINGLE,
        visual = QuestionVisual.SingleEmoji(emoji),
        spokenText = "What letter does $word start with?",
        clue = "Say '$word' out loud and listen to its very beginning sound."
    )

    private fun missingLetter(
        emoji: String,
        word: String,
        masked: String,
        correctLetter: String,
        w1: String,
        w2: String,
        w3: String
    ) = Question(
        prompt = "Missing letter: $masked",
        options = listOf(correctLetter, w1, w2, w3),
        correctIndex = 0,
        questionType = QuestionType.PICTURE_SINGLE,
        visual = QuestionVisual.SingleEmoji(emoji),
        spokenText = "Fill in the missing letter for $word.",
        clue = "Look at this picture and sound out the blank spot."
    )

    val list: List<Question> = listOf(
        // 1. Pick the correct word for a large picture (28 items)
        picWord("🐱", "Cat", "Dog", "Sun", "Bus", "A furry pet that purrs and meows."),
        picWord("🐶", "Dog", "Cat", "Pig", "Hat", "A friendly pet that wags its tail and barks."),
        picWord("🐟", "Fish", "Frog", "Duck", "Crab", "Swims underwater with fins and scales."),
        picWord("🍎", "Apple", "Banana", "Grape", "Lemon", "A round crunchy fruit, often shiny red."),
        picWord("🍌", "Banana", "Apple", "Pear", "Cherry", "A long yellow fruit you peel before eating."),
        picWord("☀️", "Sun", "Moon", "Star", "Cloud", "Shines bright gold in the daytime sky."),
        picWord("🌙", "Moon", "Sun", "Tree", "Boat", "Glows softly in the night sky."),
        picWord("⭐", "Star", "Moon", "Ball", "Book", "Twinkles high in space at night."),
        picWord("🦆", "Duck", "Frog", "Bear", "Lion", "Swims on ponds and says quack."),
        picWord("🐸", "Frog", "Fish", "Duck", "Worm", "Hops near ponds and says ribbit."),
        picWord("🐢", "Turtle", "Rabbit", "Monkey", "Horse", "Carries a hard shell on its back."),
        picWord("🚗", "Car", "Boat", "Bus", "Bike", "Drives on roads with four wheels."),
        picWord("🚌", "Bus", "Car", "Ship", "Train", "A big road vehicle carrying many riders."),
        picWord("⚽", "Ball", "Book", "Cake", "Shoe", "Round toy you kick in soccer."),
        picWord("🎩", "Hat", "Shoe", "Sock", "Coat", "You wear this on top of your head."),
        picWord("📖", "Book", "Ball", "Desk", "Pen", "Has printed pages you open and read."),
        picWord("🐻", "Bear", "Lion", "Fox", "Owl", "A big furry forest animal."),
        picWord("🐷", "Pig", "Cow", "Hen", "Duck", "A pink farm animal that says oink."),
        picWord("🦁", "Lion", "Bear", "Wolf", "Frog", "Big wild animal with a golden mane."),
        picWord("🐝", "Bee", "Ant", "Bird", "Fish", "Buzzes around flowers making honey."),
        picWord("🌳", "Tree", "Flower", "Grass", "Leaf", "Tall plant with a wooden trunk and green leaves."),
        picWord("🚢", "Ship", "Car", "Bus", "Bike", "Sails across deep ocean waters."),
        picWord("🎂", "Cake", "Bread", "Milk", "Apple", "Sweet birthday treat with candles on top."),
        picWord("🔑", "Key", "Door", "Lock", "Clock", "Small metal tool that unlocks doors."),
        picWord("🍓", "Berry", "Apple", "Lemon", "Banana", "Small sweet red fruit covered in tiny seeds."),
        picWord("🦊", "Fox", "Bear", "Dog", "Cat", "Orange woodland animal with a bushy tail."),
        picWord("🦉", "Owl", "Duck", "Bee", "Bat", "Wise night bird with big round eyes."),
        picWord("🐳", "Whale", "Crab", "Frog", "Duck", "Giant ocean mammal that spouts water."),

        // 2. Pick the first letter with a large picture (24 items)
        firstLetter("🐱", "Cat", "C", "B", "M", "T"),
        firstLetter("🐶", "Dog", "D", "P", "R", "S"),
        firstLetter("🍎", "Apple", "A", "E", "O", "M"),
        firstLetter("🍌", "Banana", "B", "D", "F", "K"),
        firstLetter("☀️", "Sun", "S", "N", "P", "W"),
        firstLetter("🐟", "Fish", "F", "B", "L", "T"),
        firstLetter("🐸", "Frog", "F", "G", "K", "P"),
        firstLetter("🐢", "Turtle", "T", "B", "D", "M"),
        firstLetter("🦁", "Lion", "L", "M", "R", "Z"),
        firstLetter("🐒", "Monkey", "M", "N", "S", "W"),
        firstLetter("🐘", "Elephant", "E", "A", "I", "U"),
        firstLetter("🦉", "Owl", "O", "A", "U", "C"),
        firstLetter("🐷", "Pig", "P", "B", "D", "G"),
        firstLetter("🦆", "Duck", "D", "C", "F", "H"),
        firstLetter("🎩", "Hat", "H", "K", "M", "R"),
        firstLetter("🚗", "Car", "C", "G", "J", "V"),
        firstLetter("🚌", "Bus", "B", "P", "T", "W"),
        firstLetter("🌳", "Tree", "T", "F", "H", "L"),
        firstLetter("⭐", "Star", "S", "C", "G", "P"),
        firstLetter("🔑", "Key", "K", "B", "L", "N"),
        firstLetter("🍇", "Grape", "G", "C", "M", "P"),
        firstLetter("🐳", "Whale", "W", "B", "F", "S"),
        firstLetter("🦀", "Crab", "C", "D", "L", "R"),
        firstLetter("🌸", "Flower", "F", "B", "N", "T"),

        // 3. Fill in the missing letter with a large picture (24 items)
        missingLetter("🐱", "Cat", "c _ t", "a", "m", "z", "p"),
        missingLetter("🐶", "Dog", "d _ g", "o", "k", "t", "r"),
        missingLetter("☀️", "Sun", "s _ n", "u", "b", "p", "d"),
        missingLetter("🐷", "Pig", "p _ g", "i", "k", "t", "w"),
        missingLetter("🎩", "Hat", "h _ t", "a", "x", "f", "q"),
        missingLetter("🦊", "Fox", "f _ x", "o", "b", "c", "d"),
        missingLetter("🚌", "Bus", "b _ s", "u", "g", "z", "y"),
        missingLetter("🚗", "Car", "c _ r", "a", "x", "m", "n"),
        missingLetter("🛏️", "Bed", "b _ d", "e", "k", "v", "j"),
        missingLetter("🐝", "Bee", "b _ e", "e", "w", "k", "q"),
        missingLetter("🦉", "Owl", "o _ l", "w", "x", "p", "z"),
        missingLetter("📦", "Box", "b _ x", "o", "l", "m", "s"),
        missingLetter("🖊️", "Pen", "p _ n", "e", "w", "b", "k"),
        missingLetter("🎒", "Bag", "b _ g", "a", "x", "p", "f"),
        missingLetter("☕", "Cup", "c _ p", "u", "k", "m", "z"),
        missingLetter("🐜", "Ant", "a _ t", "n", "k", "p", "z"),
        missingLetter("🦇", "Bat", "b _ t", "a", "k", "m", "z"),
        missingLetter("🐮", "Cow", "c _ w", "o", "m", "p", "z"),
        missingLetter("🥚", "Egg", "e _ g", "g", "k", "m", "p"),
        missingLetter("🗝️", "Key", "k _ y", "e", "a", "o", "u"),
        missingLetter("🗺️", "Map", "m _ p", "a", "k", "z", "v"),
        missingLetter("🕸️", "Web", "w _ b", "e", "k", "m", "z"),
        missingLetter("🐞", "Bug", "b _ g", "u", "k", "m", "z"),
        missingLetter("🍦", "Ice", "i _ e", "c", "k", "m", "z")
    )
}

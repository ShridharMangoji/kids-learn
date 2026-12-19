package com.example.model

import androidx.compose.ui.graphics.Color

data class AlphabetItem(
    val letter: Char,
    val word: String,
    val emoji: String,
    val phonicsSound: String,
    val funFact: String,
    val cardColor: Long,
    val exampleSentence: String
)

data class WordItem(
    val id: String,
    val word: String,
    val category: WordCategory,
    val emoji: String,
    val hint: String,
    val cardColor: Long
)

enum class WordCategory(val title: String, val emoji: String) {
    ANIMALS("Animals", "🐾"),
    FOOD("Yummy Foods", "🍎"),
    COLORS("Colors", "🎨"),
    OBJECTS("Things & Toys", "🚀")
}

data class NumberItem(
    val number: Int,
    val word: String,
    val emoji: String,
    val itemName: String,
    val cardColor: Long,
    val mathTip: String
)

data class StickerReward(
    val id: String,
    val name: String,
    val emoji: String,
    val description: String,
    val requiredStars: Int
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val speakPrompt: String,
    val targetAnswer: String,
    val options: List<String>,
    val emojiHint: String,
    val encouragementHint: String
)

enum class MascotState {
    IDLE,
    HAPPY,
    ENCOURAGING,
    DANCING,
    CELEBRATING
}

object LearningData {
    val alphabetList = listOf(
        AlphabetItem('A', "Apple", "🍎", "Ah says A!", "Apples are sweet and crunchy fruit!", 0xFFFF6B6B, "A is for Apple"),
        AlphabetItem('B', "Butterfly", "🦋", "Buh says B!", "Butterflies flutter with colorful wings!", 0xFF4D96FF, "B is for Butterfly"),
        AlphabetItem('C', "Cat", "🐱", "Kuh says C!", "Cats purr softly when they are happy!", 0xFFFFD93D, "C is for Cat"),
        AlphabetItem('D', "Dog", "🐶", "Duh says D!", "Dogs love playing fetch and wagging tails!", 0xFF6BCB77, "D is for Dog"),
        AlphabetItem('E', "Elephant", "🐘", "Eh says E!", "Elephants have long trunks to drink water!", 0xFF9D4EDD, "E is for Elephant"),
        AlphabetItem('F', "Fish", "🐠", "Fff says F!", "Fish swim gracefully through ocean waves!", 0xFF00C9A7, "F is for Fish"),
        AlphabetItem('G', "Giraffe", "🦒", "Juh says G!", "Giraffes have super tall necks to eat leaves!", 0xFFFF9F45, "G is for Giraffe"),
        AlphabetItem('H', "House", "🏠", "Huh says H!", "A cozy home where family lives together!", 0xFFFF6584, "H is for House"),
        AlphabetItem('I', "Ice Cream", "🍦", "Ih says I!", "Ice cream is cool, sweet and delicious!", 0xFF45B8AC, "I is for Ice Cream"),
        AlphabetItem('J', "Jellyfish", "🪼", "Juh says J!", "Jellyfish glow in the deep blue sea!", 0xFF845EC2, "J is for Jellyfish"),
        AlphabetItem('K', "Kite", "🪁", "Kuh says K!", "Kites fly high in the windy sky!", 0xFFFF8066, "K is for Kite"),
        AlphabetItem('L', "Lion", "🦁", "Lll says L!", "Lions are the brave kings of the savanna!", 0xFFFFC75F, "L is for Lion"),
        AlphabetItem('M', "Monkey", "🐵", "Mmm says M!", "Monkeys swing happily from tree to tree!", 0xFFB0A8B9, "M is for Monkey"),
        AlphabetItem('N', "Nest", "🪺", "Nnn says N!", "Birds build warm nests for their baby chicks!", 0xFF0089BA, "N is for Nest"),
        AlphabetItem('O', "Owl", "🦉", "Ah says O!", "Wise owls can see clearly in the dark night!", 0xFFD65DB1, "O is for Owl"),
        AlphabetItem('P', "Penguin", "🐧", "Puh says P!", "Penguins waddle on snowy ice and swim fast!", 0xFF2C73D2, "P is for Penguin"),
        AlphabetItem('Q', "Queen", "👑", "Kwuh says Q!", "Queens wear sparkling golden crowns!", 0xFFFF5E7E, "Q is for Queen"),
        AlphabetItem('R', "Rainbow", "🌈", "Rrr says R!", "Rainbows shine after a fresh rain shower!", 0xFFFF7597, "R is for Rainbow"),
        AlphabetItem('S', "Sun", "☀️", "Sss says S!", "The bright sun warms our beautiful earth!", 0xFFFFBE0B, "S is for Sun"),
        AlphabetItem('T', "Train", "🚂", "Tuh says T!", "Trains go choo-choo along the shiny tracks!", 0xFF3A86FF, "T is for Train"),
        AlphabetItem('U', "Umbrella", "☂️", "Uh says U!", "Umbrellas keep us dry on rainy days!", 0xFF8338EC, "U is for Umbrella"),
        AlphabetItem('V', "Violin", "🎻", "Vvv says V!", "Violins make lovely musical melodies!", 0xFFFB5607, "V is for Violin"),
        AlphabetItem('W', "Whale", "🐋", "Wuh says W!", "Whales are the biggest gentle ocean friends!", 0xFF06D6A0, "W is for Whale"),
        AlphabetItem('X', "Xylophone", "🎼", "Ks says X!", "Tap the rainbow bars to play musical notes!", 0xFFFF006E, "X is for Xylophone"),
        AlphabetItem('Y', "Yo-yo", "🪀", "Yuh says Y!", "A fun toy that spins up and down on a string!", 0xFF118AB2, "Y is for Yo-yo"),
        AlphabetItem('Z', "Zebra", "🦓", "Zzz says Z!", "Zebras have awesome black and white stripes!", 0xFF073B4C, "Z is for Zebra")
    )

    val wordsList = listOf(
        WordItem("w1", "CAT", WordCategory.ANIMALS, "🐱", "A playful furry pet that says meow", 0xFFFFD93D),
        WordItem("w2", "DOG", WordCategory.ANIMALS, "🐶", "A loyal friendly buddy who loves bones", 0xFF6BCB77),
        WordItem("w3", "LION", WordCategory.ANIMALS, "🦁", "The brave king of the jungle", 0xFFFF9F45),
        WordItem("w4", "FROG", WordCategory.ANIMALS, "🐸", "Hops high and catches flies with a ribbit", 0xFF00C9A7),
        WordItem("w5", "PANDA", WordCategory.ANIMALS, "🐼", "Loves chewing yummy green bamboo", 0xFFB0A8B9),
        WordItem("w6", "DUCK", WordCategory.ANIMALS, "🦆", "Swims on the pond and says quack quack", 0xFFFFBE0B),

        WordItem("w7", "APPLE", WordCategory.FOOD, "🍎", "Crisp red fruit that keeps you healthy", 0xFFFF6B6B),
        WordItem("w8", "BANANA", WordCategory.FOOD, "🍌", "Sweet yellow fruit monkeys love to peel", 0xFFFFE169),
        WordItem("w9", "COOKIE", WordCategory.FOOD, "🍪", "Warm chocolate chip baked treat", 0xFFE0A96D),
        WordItem("w10", "PIZZA", WordCategory.FOOD, "🍕", "Cheesy slice with delicious toppings", 0xFFFF7597),
        WordItem("w11", "BERRY", WordCategory.FOOD, "🍓", "Sweet red strawberry bursting with flavor", 0xFFFF5252),

        WordItem("w12", "RED", WordCategory.COLORS, "🔴", "Color of bright strawberries and fire trucks", 0xFFFF5252),
        WordItem("w13", "BLUE", WordCategory.COLORS, "🔵", "Color of the clear sky and deep ocean", 0xFF4D96FF),
        WordItem("w14", "GREEN", WordCategory.COLORS, "🟢", "Color of lush grass and tree leaves", 0xFF4EBA6F),
        WordItem("w15", "PINK", WordCategory.COLORS, "🌸", "Soft pastel color of blooming cherry blossoms", 0xFFFF85A1),

        WordItem("w16", "CAR", WordCategory.OBJECTS, "🚗", "Beep beep! Drives on the road", 0xFF3A86FF),
        WordItem("w17", "ROCKET", WordCategory.OBJECTS, "🚀", "Blasts off into outer space stars", 0xFF9D4EDD),
        WordItem("w18", "STAR", WordCategory.OBJECTS, "⭐", "Twinkles brightly in the night sky", 0xFFFFD166),
        WordItem("w19", "BALL", WordCategory.OBJECTS, "⚽", "Bounces and rolls across the playground", 0xFF06D6A0),
        WordItem("w20", "BOOK", WordCategory.OBJECTS, "📖", "Full of wonderful stories and magical adventures", 0xFFFF8A5C)
    )

    val numbersList = listOf(
        NumberItem(1, "One", "☀️", "Sun", 0xFFFF6B6B, "1 single bright star in our solar system!"),
        NumberItem(2, "Two", "🐱", "Kittens", 0xFF4D96FF, "1 + 1 = 2 fluffy friends!"),
        NumberItem(3, "Three", "🎈", "Balloons", 0xFFFFD93D, "1 + 2 = 3 floating balloons!"),
        NumberItem(4, "Four", "🍎", "Apples", 0xFF6BCB77, "2 + 2 = 4 sweet apples!"),
        NumberItem(5, "Five", "🌟", "Stars", 0xFF9D4EDD, "3 + 2 = 5 shining stars!"),
        NumberItem(6, "Six", "🐠", "Fishes", 0xFF00C9A7, "3 + 3 = 6 swimming fishes!"),
        NumberItem(7, "Seven", "🌈", "Rainbows", 0xFFFF9F45, "4 + 3 = 7 colorful arcs!"),
        NumberItem(8, "Eight", "🍓", "Strawberries", 0xFFFF6584, "4 + 4 = 8 juicy berries!"),
        NumberItem(9, "Nine", "🌸", "Blossoms", 0xFF845EC2, "5 + 4 = 9 pretty flowers!"),
        NumberItem(10, "Ten", "🚗", "Cars", 0xFF2C73D2, "5 + 5 = 10 zooming cars!"),
        NumberItem(11, "Eleven", "🚀", "Rockets", 0xFFFF7597, "10 + 1 = 11 space rockets!"),
        NumberItem(12, "Twelve", "🍪", "Cookies", 0xFFE0A96D, "A full dozen sweet treats!"),
        NumberItem(13, "Thirteen", "🦋", "Butterflies", 0xFF06D6A0, "10 + 3 = 13 fluttering wings!"),
        NumberItem(14, "Fourteen", "🍦", "Ice Creams", 0xFFFFBE0B, "7 + 7 = 14 tasty cones!"),
        NumberItem(15, "Fifteen", "⚽", "Soccer Balls", 0xFF3A86FF, "10 + 5 = 15 balls to kick!"),
        NumberItem(16, "Sixteen", "🎁", "Gift Boxes", 0xFF8338EC, "8 + 8 = 16 joyful surprises!"),
        NumberItem(17, "Seventeen", "🐥", "Little Chicks", 0xFFFFC75F, "10 + 7 = 17 cute chirps!"),
        NumberItem(18, "Eighteen", "💎", "Sparkling Gems", 0xFF0089BA, "9 + 9 = 18 shiny jewels!"),
        NumberItem(19, "Nineteen", "🍉", "Watermelon Slices", 0xFFFF5252, "10 + 9 = 19 refreshing bites!"),
        NumberItem(20, "Twenty", "🏆", "Golden Trophies", 0xFFFFD166, "10 + 10 = 20 superstar trophies!")
    )

    val stickerRewards = listOf(
        StickerReward("star_novice", "Star Explorer", "⭐", "Your first star for beginning your learning voyage!", 0),
        StickerReward("happy_lion", "Leo the Lion", "🦁", "Leo's special high-five buddy badge!", 10),
        StickerReward("super_rocket", "Cosmic Rocket", "🚀", "Soaring into the world of letters and words!", 25),
        StickerReward("magic_rainbow", "Magic Rainbow", "🌈", "Spelling master of colors and creativity!", 45),
        StickerReward("dino_buddy", "Dino Adventurer", "🦖", "Rawr! Dino loves numbers and counting!", 70),
        StickerReward("golden_trophy", "Super Champion", "🏆", "Master of Words, Letters & Numbers!", 100),
        StickerReward("space_astronaut", "Space Cadet", "👨‍🚀", "Explored all learning galaxies!", 150),
        StickerReward("magic_crown", "Learning Royalty", "👑", "Ultimate wisdom crown for brilliant kids!", 200)
    )

    val correctionPraisePhrases = listOf(
        "Awesome fix! You figured it out!",
        "Hooray! That is super smart!",
        "Yes! Great correction, little champion!",
        "You did it! Proud of you!",
        "Look at that! Perfect answer!"
    )

    val gentleEncouragements = listOf(
        "Almost there! Let's try once more!",
        "You can do it, little superstar!",
        "Great effort! Take another look!",
        "Keep going! You are doing wonderful!",
        "Mistakes help our brain grow stronger!"
    )

    val victoryCelebrations = listOf(
        "Super duper!",
        "Magnificent!",
        "You are a superstar!",
        "Brilliant thinking!",
        "Hooray for you!"
    )
}

package com.example.mithaimahima.data.model

data class Character(
    val id: Int,
    val name: String,
    val powerName: String,
    val introText: String,
    val powerDescription: String
)

object CharacterRegistry {
    val characters = listOf(
        Character(1, "Ganesha", "Obstacle Remover", "The Elephant-headed God, the Lord of Beginnings and Remover of Obstacles.", "Clears all 'blockers' or trapped tiles."),
        Character(2, "Hanuman", "Strength", "The mighty devotee of Rama, known for his immense strength and devotion.", "A 'Mace Slam' that clears a 3x3 area."),
        Character(3, "Krishna", "Divine Flute", "The eighth avatar of Vishnu, known for his divine playfulness and wisdom.", "Transforms all sweets of one type into another to create matches."),
        Character(4, "Durga", "Trishul Strike", "The goddess of war and protection, the slayer of demons.", "Clears a cross shape (+) across the entire board."),
        Character(5, "Rama", "Arrow of Truth", "The prince of Ayodhya, the embodiment of dharma and truth.", "Clears a single chosen row or column with high precision."),
        Character(6, "Shiva", "Third Eye", "The destroyer of evil and the transformer within the Trimurti.", "Dissolves all sweets of a specific color chosen at random."),
        Character(7, "Lakshmi", "Prosperity", "The goddess of wealth, fortune, and prosperity.", "Adds 5 extra moves to the current round."),
        Character(8, "Saraswati", "Wisdom", "The goddess of knowledge, music, art, speech, wisdom, and learning.", "Highlights the best possible move on the board for 10 seconds."),
        Character(9, "Vishnu", "Sudarshana Chakra", "The preserver and protector of the universe.", "A spinning disk that clears a circular radius (2-tile depth)."),
        Character(10, "Arjuna", "Focus", "The legendary archer and protagonist of the Mahabharata.", "Targets and clears all pieces of the rarest color on the board.")
    )

    fun getById(id: Int) = characters.find { it.id == id } ?: characters[0]
}

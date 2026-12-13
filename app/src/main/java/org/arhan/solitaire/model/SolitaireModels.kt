/*
 * Adapted from antonarhipov/compose-solitaire (MIT License)
 */
package org.arhan.solitaire.model

import kotlinx.serialization.Serializable

@Serializable
data class Card(
    val suit: Suit,
    val rank: Rank,
    val faceUp: Boolean
) {
    @Serializable
    enum class Suit(val symbol: String) {
        HEARTS("♥"),
        DIAMONDS("♦"),
        CLUBS("♣"),
        SPADES("♠");

        val isRed: Boolean
            get() = this == HEARTS || this == DIAMONDS
    }

    @Serializable
    enum class Rank(val value: Int, val label: String) {
        ACE(1, "A"),
        TWO(2, "2"),
        THREE(3, "3"),
        FOUR(4, "4"),
        FIVE(5, "5"),
        SIX(6, "6"),
        SEVEN(7, "7"),
        EIGHT(8, "8"),
        NINE(9, "9"),
        TEN(10, "10"),
        JACK(11, "J"),
        QUEEN(12, "Q"),
        KING(13, "K")
    }

    val isRed: Boolean
        get() = suit.isRed
}

@Serializable
data class Pile(
    val type: Type,
    val cards: List<Card> = emptyList()
) {
    @Serializable
    enum class Type {
        TABLEAU,
        FOUNDATION,
        STOCK,
        WASTE
    }

    val isEmpty: Boolean
        get() = cards.isEmpty()

    val size: Int
        get() = cards.size

    val topCard: Card?
        get() = cards.lastOrNull()

    fun addCard(card: Card): Pile = copy(cards = cards + card)
    fun removeCard(card: Card): Pile = copy(cards = cards - card)
    fun addCards(newCards: List<Card>): Pile = copy(cards = cards + newCards)
    fun removeCards(cardsToRemove: List<Card>): Pile = copy(cards = cards.filter { it !in cardsToRemove })
}

@Serializable
data class GameState(
    val tableau: List<Pile>,
    val foundation: List<Pile>,
    val stock: Pile,
    val waste: Pile,
    val moves: Int = 0
)

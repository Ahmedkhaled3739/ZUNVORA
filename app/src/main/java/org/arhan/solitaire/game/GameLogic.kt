/*
 * Adapted from antonarhipov/compose-solitaire (MIT License)
 */
package org.arhan.solitaire.game

import org.arhan.solitaire.model.Card
import org.arhan.solitaire.model.GameState
import org.arhan.solitaire.model.Pile

object GameLogic {
    fun createInitialGameState(): GameState {
        val deck = Card.Suit.entries.flatMap { suit ->
            Card.Rank.entries.map { rank ->
                Card(suit, rank, false)
            }
        }.shuffled()

        var remainingCards = deck.take(28)
        val tableau = List(7) { column ->
            val pileCards = remainingCards.take(column + 1).mapIndexed { index, card ->
                if (index == column) card.copy(faceUp = true) else card
            }
            remainingCards = remainingCards.drop(column + 1)
            Pile(Pile.Type.TABLEAU, pileCards)
        }
        val stock = Pile(Pile.Type.STOCK, deck.drop(28).map { it.copy(faceUp = false) })
        val foundation = List(4) { Pile(Pile.Type.FOUNDATION) }
        val waste = Pile(Pile.Type.WASTE)
        return GameState(tableau = tableau, foundation = foundation, stock = stock, waste = waste, moves = 0)
    }

    fun findValidMove(gameState: GameState, card: Card): Triple<Pile, Pile, Card>? {
        if (!card.faceUp) return null
        val sourcePile = findSourcePile(gameState, card) ?: return null
        val cardIndex = sourcePile.cards.indexOf(card)
        val isPartOfSequence = cardIndex < sourcePile.cards.size - 1
        if (!isPartOfSequence) {
            findFoundationMove(gameState, card)?.let { return it }
        }
        return findTableauMove(gameState, card)
    }

    private fun findFoundationMove(gameState: GameState, card: Card): Triple<Pile, Pile, Card>? {
        val sourcePile = findSourcePile(gameState, card) ?: return null
        val cardIndex = sourcePile.cards.indexOf(card)
        if (cardIndex < sourcePile.cards.size - 1) return null
        val targetPile = gameState.foundation.find { foundationPile ->
            when {
                foundationPile.isEmpty -> card.rank == Card.Rank.ACE
                foundationPile.topCard != null -> {
                    val top = foundationPile.topCard!!
                    top.suit == card.suit && top.rank.value == card.rank.value - 1
                }
                else -> false
            }
        } ?: return null
        return Triple(sourcePile, targetPile, card)
    }

    private fun findTableauMove(gameState: GameState, card: Card): Triple<Pile, Pile, Card>? {
        val sourcePile = findSourcePile(gameState, card) ?: return null
        val cardIndex = sourcePile.cards.indexOf(card)
        if (cardIndex < sourcePile.cards.size - 1) {
            val sequence = sourcePile.cards.subList(cardIndex, sourcePile.cards.size)
            if (!isValidSequence(sequence)) return null
        }
        val targetPile = gameState.tableau.find { tableauPile ->
            if (tableauPile == sourcePile) return@find false
            when {
                tableauPile.isEmpty -> card.rank == Card.Rank.KING
                tableauPile.topCard != null -> {
                    val top = tableauPile.topCard!!
                    top.isRed != card.isRed && top.rank.value == card.rank.value + 1
                }
                else -> false
            }
        } ?: return null
        return Triple(sourcePile, targetPile, card)
    }

    private fun findSourcePile(gameState: GameState, card: Card): Pile? {
        return gameState.tableau.find { it.cards.contains(card) }
            ?: if (gameState.waste.cards.contains(card)) gameState.waste else null
    }

    fun isValidSequence(cards: List<Card>): Boolean {
        if (cards.isEmpty()) return true
        return cards.zipWithNext().all { (current, next) ->
            current.isRed != next.isRed && current.rank.value == next.rank.value + 1
        }
    }

    fun executeMove(currentState: GameState, move: Triple<Pile, Pile, Card>): GameState {
        val (sourcePile, targetPile, card) = move
        val sourceIndex = when (sourcePile.type) {
            Pile.Type.TABLEAU -> currentState.tableau.indexOf(sourcePile)
            Pile.Type.WASTE -> -1
            else -> return currentState
        }
        val targetIndex = when (targetPile.type) {
            Pile.Type.TABLEAU -> currentState.tableau.indexOf(targetPile)
            Pile.Type.FOUNDATION -> currentState.foundation.indexOf(targetPile)
            else -> return currentState
        }
        val cardIndex = sourcePile.cards.indexOf(card)
        val cardsToMove = sourcePile.cards.subList(cardIndex, sourcePile.cards.size)
        val newSourcePile = sourcePile.removeCards(cardsToMove).let { pile ->
            if (pile.cards.isNotEmpty() && !pile.cards.last().faceUp) {
                pile.copy(cards = pile.cards.dropLast(1) + pile.cards.last().copy(faceUp = true))
            } else {
                pile
            }
        }
        val newTargetPile = targetPile.addCards(cardsToMove)
        return currentState.copy(
            tableau = currentState.tableau.mapIndexed { index, pile ->
                when (index) {
                    sourceIndex -> newSourcePile
                    targetIndex -> if (targetPile.type == Pile.Type.TABLEAU) newTargetPile else pile
                    else -> pile
                }
            },
            foundation = currentState.foundation.mapIndexed { index, pile ->
                if (targetPile.type == Pile.Type.FOUNDATION && index == targetIndex) newTargetPile else pile
            },
            waste = if (sourcePile.type == Pile.Type.WASTE) newSourcePile else currentState.waste,
            moves = currentState.moves + 1
        )
    }

    fun drawOrCycleStock(currentState: GameState): GameState {
        return if (currentState.stock.isEmpty) {
            val wasteCards = currentState.waste.cards.reversed().map { it.copy(faceUp = false) }
            currentState.copy(
                stock = Pile(Pile.Type.STOCK, wasteCards),
                waste = Pile(Pile.Type.WASTE),
                moves = currentState.moves + 1
            )
        } else {
            val drawn = currentState.stock.cards.last().copy(faceUp = true)
            currentState.copy(
                stock = currentState.stock.removeCard(currentState.stock.cards.last()),
                waste = currentState.waste.addCard(drawn),
                moves = currentState.moves + 1
            )
        }
    }

    fun isGameWon(gameState: GameState): Boolean {
        return gameState.foundation.size == 4 &&
            gameState.foundation.all { pile ->
                pile.cards.size == 13 &&
                    pile.cards.first().rank == Card.Rank.ACE &&
                    pile.cards.last().rank == Card.Rank.KING
            }
    }
}

/*
 * Copyright (c) 2022 Olivier Patry (opatry/wordle-kt, MIT License)
 */
package net.opatry.game.wordle

enum class AnswerFlag {
    NONE,
    PRESENT,
    ABSENT,
    CORRECT
}

class Answer(
    val letters: CharArray,
    val flags: Array<AnswerFlag>
) {
    override fun hashCode(): Int {
        var hash = 7
        hash = 31 * hash + letters.contentHashCode()
        hash = 31 * hash + flags.contentHashCode()
        return hash
    }

    override fun equals(other: Any?): Boolean {
        if (other is Answer) {
            return letters.contentEquals(other.letters) && flags.contentEquals(other.flags)
        }
        return false
    }

    override fun toString(): String = flags.joinToString("")

    companion object {
        fun computeAnswer(word: String, selectedWord: String): Answer {
            require(word.length == selectedWord.length) { "'$word' and '$selectedWord' should have the same size" }
            val flags = Array(word.length) { AnswerFlag.ABSENT }
            val candidates = selectedWord.toMutableList()
            word.forEachIndexed { index, char ->
                if (char == selectedWord[index]) {
                    flags[index] = AnswerFlag.CORRECT
                    candidates -= char
                }
            }
            for (index in word.indices) {
                if (flags[index] == AnswerFlag.CORRECT) continue
                val char = word[index]
                if (char in candidates) {
                    flags[index] = AnswerFlag.PRESENT
                    candidates -= char
                }
            }
            return Answer(word.toCharArray(), flags)
        }
    }
}

sealed class State(
    open val answers: List<Answer>,
    open val maxTries: Int,
    open val wordSize: Int
) {
    data class Playing(
        override val answers: List<Answer>,
        override val maxTries: Int,
        override val wordSize: Int
    ) : State(answers, maxTries, wordSize)

    data class Won(
        override val answers: List<Answer>,
        override val maxTries: Int,
        override val wordSize: Int,
        val selectedWord: String
    ) : State(answers, maxTries, wordSize)

    data class Lost(
        override val answers: List<Answer>,
        override val maxTries: Int,
        override val wordSize: Int,
        val selectedWord: String
    ) : State(answers, maxTries, wordSize)
}

enum class InputState {
    TOO_SHORT,
    TOO_LONG,
    NOT_IN_DICTIONARY,
    NOT_PLAYING,
    VALID
}

class WordleRules(
    inWords: List<String>,
    inSelectedWord: String = inWords.random(),
    private val maxTries: Int = 6
) {
    val words = inWords.map(String::sanitizeForWordle).distinct().filterNot(String::isBlank)
    val selectedWord: String = inSelectedWord.sanitizeForWordle()
    val wordSize = words.firstOrNull()?.length ?: 0

    var state: State = when {
        maxTries > 0 -> State.Playing(emptyList(), maxTries, wordSize)
        else -> State.Lost(emptyList(), maxTries, wordSize, selectedWord)
    }
        private set

    init {
        require(words.isNotEmpty()) { "At least one non empty word is required" }
        require(wordSize > 0) { "Empty word isn't allowed" }
        val wordleRegex = Regex("^[A-Z]{$wordSize}$")
        require(words.all { it.matches(wordleRegex) }) {
            val invalid = words.filterNot { it.matches(wordleRegex) }
            "All words should be compound of $wordSize latin letters (${invalid.size}): $invalid"
        }
        require(selectedWord in words) { "Selected word ($selectedWord) isn't part of available words" }
    }

    fun isWordValid(word: String): InputState {
        val sanitized = word.sanitizeForWordle()
        return when {
            sanitized.length < wordSize -> InputState.TOO_SHORT
            sanitized.length > wordSize -> InputState.TOO_LONG
            !words.contains(sanitized) -> InputState.NOT_IN_DICTIONARY
            else -> InputState.VALID
        }
    }

    fun playWord(word: String): InputState {
        val playingState = state as? State.Playing ?: return InputState.NOT_PLAYING
        val sanitized = word.sanitizeForWordle()
        val inputState = isWordValid(sanitized)
        if (inputState != InputState.VALID) return inputState

        val answers = playingState.answers.toMutableList().apply {
            add(Answer.computeAnswer(sanitized, selectedWord))
        }.toList()

        state = when {
            sanitized == selectedWord -> State.Won(answers, maxTries, wordSize, selectedWord)
            answers.size == maxTries -> State.Lost(answers, maxTries, wordSize, selectedWord)
            else -> playingState.copy(answers = answers)
        }
        return inputState
    }
}

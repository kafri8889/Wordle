package com.anafthdev.wordle.core.wordle

import android.content.Context
import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import timber.log.Timber
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class WordleSession {

    /**
     * Data pada sesi saat ini
     */
    private var sessionData: WordleSessionData? = null

    /**
     * Kata yg valid (dapat disubmit)
     */
    private val validWords: HashSet<String> = hashSetOf()

    /**
     * Kata umum yg valid, dapat digunakan untuk random kata yg dipilih sebagai jawaban
     *
     * validCommonWords ∈ validWords
     */
    private val validCommonWords: HashSet<String> = hashSetOf()

    fun isValidWord(word: String): Boolean = validWords.contains(word.lowercase())

    /**
     * Check if user has submit the word or not
     *
     * @return `true` if user has submit the word, `false` otherwise
     */
    fun hasSubmit(word: String): Boolean = sessionData?.submittedWords?.contains(word.lowercase()) ?: false

    @OptIn(ExperimentalUuidApi::class)
    fun createSession(context: Context, difficulty: WordleDifficulty) {
        context.assets.open(difficulty.unfilteredFileName).bufferedReader().useLines { lines ->
            validWords.clear()
            validWords.addAll(lines)
        }

        context.assets.open(difficulty.filteredFileName).bufferedReader().useLines { lines ->
            validCommonWords.clear()
            validCommonWords.addAll(lines)
        }

        sessionData = WordleSessionData(
            id = Uuid.random().toHexDashString(),
            word = validCommonWords.random(),
            difficulty = difficulty
        )
    }

    /**
     * Submit word and check it
     *
     * @return return [WordleCellStatus] for each character in the word
     */
    fun submit(word: String): List<WordleCellStatus> {
        val targetWord = sessionData?.word?.lowercase()
        val guess = word.lowercase()

        if (targetWord == null) {
            Timber.w("Target word is null")
            return emptyList()
        }

        if (guess.length != targetWord.length) {
            Timber.w("Word length is not equal to session word length (${guess.length} != ${targetWord.length})")
            return emptyList()
        }

        val result = MutableList(guess.length) { WordleCellStatus.Absent }

        // Word frequency in target word
        val freq = targetWord
            .groupingBy { it }
            .eachCount()
            .toMutableMap()

        // Mark correct first (WordleCellStatus.Correct)
        for (i in guess.indices) {
            if (guess[i] == targetWord[i]) {
                result[i] = WordleCellStatus.Correct
                freq[guess[i]] = freq[guess[i]]!! - 1
            }
        }

        // Check present (WordleCellStatus.Present)
        for (i in guess.indices) {
            if (result[i] == WordleCellStatus.Correct) continue

            val c = guess[i]
            if ((freq[c] ?: 0) > 0) {
                result[i] = WordleCellStatus.Present
                freq[c] = freq[c]!! - 1
            }
        }

        sessionData = sessionData?.let {
            it.copy(
                submittedWords = it.submittedWords + guess
            )
        }

        return result
    }
}

/**
 * @property id Id sesi permainan
 * @property word Kata yg akan ditebak
 * @property difficulty Kesulitan permainan
 * @property submittedWords Daftar kata yg sudah di submit
 * @property boardState State papan permainan pada sesi tersebut
 */
@Parcelize
@Serializable
data class WordleSessionData(
    val id: String,
    val word: String,
    val difficulty: WordleDifficulty,
    val submittedWords: List<String> = emptyList(),
    val boardState: WordleBoard? = null
): Parcelable {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as WordleSessionData

        if (word != other.word) return false
        if (difficulty != other.difficulty) return false
        if (submittedWords != other.submittedWords) return false
        if (boardState == null && other.boardState == null) return true
        if (boardState == null || other.boardState == null) return false
        if (!boardState.contentDeepEquals(other.boardState)) return false


        return true
    }

    override fun hashCode(): Int {
        var result = word.hashCode()
        result = 31 * result + difficulty.hashCode()
        result = 31 * result + submittedWords.hashCode()
        result = 31 * result + boardState.contentDeepHashCode()
        return result
    }
}

package com.anafthdev.wordle.core.wordle

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.anafthdev.wordle.core.R
import com.anafthdev.wordle.core.theme.WordleTheme
import com.anafthdev.wordle.core.wordle.WordleKeyboardDefaults.KEY_MIN_HEIGHT
import com.anafthdev.wordle.core.wordle.WordleKeyboardDefaults.KEY_MIN_WIDTH
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Serializer
import kotlinx.serialization.json.Json

@Composable
@Preview
private fun WordleKeyboardKeyPreview() {
    WordleTheme {
        WordleKeyboardKey(
            key = WordleKeyboardKey.Q,
            modifier = Modifier
                .size(KEY_MIN_WIDTH, KEY_MIN_HEIGHT)
        )
    }
}

@Composable
@Preview(showSystemUi = false, showBackground = false)
private fun WordleKeyboardRowPreview() {
    WordleTheme {
        WordleKeyboardRow(
            keys = WordleKeyboardKey.firstRow,
            state = rememberWordleKeyboardState()
        )
    }
}

@Composable
@Preview
private fun WordleKeyboardPreview() {
    WordleTheme {
        WordleKeyboard(

        )
    }
}

@Composable
fun WordleKeyboard(
    modifier: Modifier = Modifier,
    state: WordleKeyboardState = rememberWordleKeyboardState(),
    keySize: DpSize = DpSize(KEY_MIN_WIDTH, KEY_MIN_HEIGHT),
    onKeyClick: (WordleKeyboardKey) -> Unit = {}
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
    ) {
        WordleKeyboardRow(
            keys = WordleKeyboardKey.firstRow,
            keySize = keySize,
            state = state,
            onKeyClick = onKeyClick
        )

        WordleKeyboardRow(
            keys = WordleKeyboardKey.middleRow,
            keySize = keySize,
            state = state,
            onKeyClick = onKeyClick
        )

        WordleKeyboardRow(
            lastRow = true,
            keys = WordleKeyboardKey.lastRow,
            keySize = keySize,
            state = state,
            onKeyClick = onKeyClick
        )
    }
}

@Composable
private fun WordleKeyboardRow(
    keys: List<WordleKeyboardKey>,
    state: WordleKeyboardState,
    modifier: Modifier = Modifier,
    lastRow: Boolean = false,
    keySize: DpSize = DpSize(KEY_MIN_WIDTH, KEY_MIN_HEIGHT),
    onKeyClick: (WordleKeyboardKey) -> Unit = {}
) {

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        if (lastRow) {
            LastRowWordleKeyboardKey(
                enabled = false,
                containerColor = Color.Transparent,
                icon = {}
            )
        }

        for (key in keys) {
            WordleKeyboardKey(
                key = key,
                keySize = keySize,
                containerColor = keyboardKeyColor(state[key] ?: WordleCellStatus.EmptyOrFilled),
                onClick = {
                    onKeyClick(key)
                }
            )
        }

        if (lastRow) {
            LastRowWordleKeyboardKey(
                onClick = {
                    onKeyClick(WordleKeyboardKey.Backspace)
                },
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_backspace),
                        contentDescription = null
                    )
                }
            )
        }
    }
}

@Composable
private fun LastRowWordleKeyboardKey(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.contentColorFor(containerColor),
    icon: @Composable () -> Unit = {},
    onClick: () -> Unit = {}
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .sizeIn(KEY_MIN_WIDTH * 1.4f, KEY_MIN_HEIGHT)
            .then(modifier)
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            icon()
        }
    }
}

@Composable
private fun WordleKeyboardKey(
    key: WordleKeyboardKey,
    modifier: Modifier = Modifier,
    keySize: DpSize = DpSize(KEY_MIN_WIDTH, KEY_MIN_HEIGHT),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.contentColorFor(containerColor),
    onClick: () -> Unit = {}
) {

    val containerColor by animateColorAsState(containerColor, tween(256))

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .sizeIn(KEY_MIN_WIDTH, KEY_MIN_HEIGHT)
            .size(keySize)
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = key.name,
            style = MaterialTheme.typography.titleMedium,
            color = contentColor
        )
    }
}

@Composable
fun keyboardKeyColor(
    status: WordleCellStatus
): Color {
    return when (status) {
        WordleCellStatus.Present -> WordleTheme.colorScheme.statusPresent
        WordleCellStatus.Correct -> WordleTheme.colorScheme.statusCorrect
        WordleCellStatus.Absent -> WordleTheme.colorScheme.statusAbsent
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
}

@Composable
fun rememberWordleKeyboardState(): WordleKeyboardState {
    return rememberSaveable(saver = WordleKeyboardState.SAVER) {
        WordleKeyboardState()
    }
}

@Stable
class WordleKeyboardState {

    private val statuses = mutableStateMapOf<WordleKeyboardKey, WordleCellStatus>()

    init {
        for (key in WordleKeyboardKey.entries) {
            statuses[key] = WordleCellStatus.EmptyOrFilled
        }
    }

    operator fun set(key: WordleKeyboardKey, status: WordleCellStatus) {
        statuses[key] = status
    }

    operator fun get(key: WordleKeyboardKey): WordleCellStatus? {
        return statuses[key]
    }

    private fun rank(s: WordleCellStatus) = when (s) {
        WordleCellStatus.Correct -> 3
        WordleCellStatus.Present -> 2
        WordleCellStatus.Absent -> 1
        else -> 0
    }

    fun mergeStatus(
        old: WordleCellStatus,
        new: WordleCellStatus
    ): WordleCellStatus {
        return if (rank(new) > rank(old)) new else old
    }

    companion object {

        val SAVER = mapSaver(
            save = { st ->
                // Map<String, Int> (ordinal) → aman disimpan
                st.statuses.mapKeys { it.key.name }.mapValues { it.value.ordinal }
            },
            restore = { saved ->
                WordleKeyboardState().apply {
                    saved.forEach { (k, anyOrdinal) ->
                        val ord = (anyOrdinal as Number).toInt()
                        statuses[WordleKeyboardKey.valueOf(k)] = WordleCellStatus.entries[ord]
                    }
                }
            }
        )

    }

}

object WordleKeyboardDefaults {

    val KEY_MIN_WIDTH = 24.dp
    val KEY_MIN_HEIGHT = 48.dp

}

enum class WordleKeyboardKey {
    Q, W, E, R, T, Y, U, I, O, P,
    A, S, D, F, G, H, J, K, L,
    Z, X, C, V, B, N, M, Backspace;

    val char: Char
        get() = when (this) {
            Q -> 'Q'
            W -> 'W'
            E -> 'E'
            R -> 'R'
            T -> 'T'
            Y -> 'Y'
            U -> 'U'
            I -> 'I'
            O -> 'O'
            P -> 'P'
            A -> 'A'
            S -> 'S'
            D -> 'D'
            F -> 'F'
            G -> 'G'
            H -> 'H'
            J -> 'J'
            K -> 'K'
            L -> 'L'
            Z -> 'Z'
            X -> 'X'
            C -> 'C'
            V -> 'V'
            B -> 'B'
            N -> 'N'
            M -> 'M'
            Backspace -> '\b'
        }

    companion object {

        fun fromChar(char: Char): WordleKeyboardKey? {
            return entries.find { it.char == char }
        }

        val firstRow: List<WordleKeyboardKey> = listOf(
            Q, W, E, R, T, Y, U, I, O, P
        )

        val middleRow: List<WordleKeyboardKey> = listOf(
            A, S, D, F, G, H, J, K, L
        )

        val lastRow: List<WordleKeyboardKey> = listOf(
            Z, X, C, V, B, N, M
        )
    }
}

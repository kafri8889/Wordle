package com.anafthdev.wordle.core.wordle

import android.R.attr.rotationX
import android.R.attr.scaleX
import android.R.attr.scaleY
import android.os.Parcelable
import androidx.compose.animation.Animatable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.anafthdev.wordle.core.common.Haptics
import com.anafthdev.wordle.core.theme.WordleTheme
import kotlinx.coroutines.delay
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import timber.log.Timber
import kotlin.math.min

private class WordleCellStatusParameterProvider: PreviewParameterProvider<WordleCellStatus> {

    override val values: Sequence<WordleCellStatus>
        get() = WordleCellStatus.entries.asSequence()
    
}

@Composable
@Preview
private fun WordleCellPreview(@PreviewParameter(WordleCellStatusParameterProvider::class) status: WordleCellStatus) {

    WordleTheme {
        val (borderColorTarget, bgColorTarget) = targetColors(status)
        
        WordleCellCore(
            border = BorderStroke(1.dp, borderColorTarget),
            containerColor = bgColorTarget,
            data = WordleCellData(
                row = 0,
                column = 0,
                value = 'A',
                status = status,
            )
        )
    }
}

@Composable
@Preview
private fun WordleBoardPreview() {
    WordleTheme {
        val boardState = rememberWordleBoardState(rows = 6, columns = 5)

        LaunchedEffect(Unit) {
            for (i in 0 until boardState.board.size) {
                boardState.board[i] = WordleCellData(
                    row = i,
                    column = i * 10,
                    value = ('A'..'Z').random(),
                    status = WordleCellStatus.entries.random()
                )
            }
        }

        FlowRow(
            maxItemsInEachRow = boardState.columns,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        ) {
            for (cellData in boardState.board) {
                key("${cellData.row}_${cellData.column}") {
                    WordleCell(
                        data = cellData,
                    )
                }
            }
        }
    }
}

@Composable
fun WordleBoard(
    modifier: Modifier = Modifier,
    state: WordleBoardState = rememberWordleBoardState(),
    onCellReveal: (WordleCellData) -> Unit = {}
) {

    FlowRow(
        maxItemsInEachRow = state.columns,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        modifier = modifier
    ) {
        for (cellData in state.board) {
            key("${cellData.row}_${cellData.column}") {
                WordleCell(
                    data = cellData,
                    onReveal = { onCellReveal(cellData) },
                    onRevealFinished = { row, batchId ->
                        state.onCellRevealAnimationEnd(row, batchId)
                    }
                )
            }
        }
    }
}

@Composable
fun WordleCell(
    data: WordleCellData,
    modifier: Modifier = Modifier,
    onReveal: () -> Unit = {},
    onRevealFinished: (row: Int, batchId: Int) -> Unit = { _, _ -> }
) {

    // density buat camera distance
    val density = LocalDensity.current

    val rotationX = remember { Animatable(0f) }
    // flag untuk ganti warna di tengah flip
    var revealed by remember(data.submitBatchId) { mutableStateOf(false) }
    var reported by remember(data.submitBatchId) { mutableStateOf(false) }

    // timing
    val flipHalf = 256
    val flipBack = 256
    val staggerPerTileMs = 128L

    val (borderColorTarget, bgColorTarget) = targetColors(data.status)

    // Warna sebelum reveal (sisi depan)
    val borderColorFront = MaterialTheme.colorScheme.outline
    val bgColorFront = Color.Transparent

    // Animasi: trigger per batch (bukan per status) supaya sekali tiap submit
    LaunchedEffect(data.submitBatchId) {
        // hanya animasi kalau memang disubmit
        if (data.submitStatus == WordleCellSubmitStatus.Submitted) {
            // tunggu giliran sesuai urutan
            delay(data.revealOrder * staggerPerTileMs)

            onReveal()

            rotationX.animateTo(
                90f,
                animationSpec = tween(flipHalf, easing = FastOutSlowInEasing)
            )

            revealed = true

            rotationX.animateTo(
                0f,
                animationSpec = tween(flipBack, easing = FastOutSlowInEasing)
            )

            if (!reported) {
                reported = true
                onRevealFinished(data.row, data.submitBatchId)
            }
        }
    }

    // camera distance (px), makin besar makin flat
    val cameraDistancePx = with(density) { 8_000f }

    WordleCellCore(
        data = data,
        border = BorderStroke(1.dp, if (revealed) borderColorTarget else borderColorFront),
        containerColor = if (revealed) bgColorTarget else bgColorFront,
        modifier = modifier
            .graphicsLayer {
                this.rotationX = rotationX.value
                this.cameraDistance = cameraDistancePx
            }
    )
}

@Composable
private fun WordleCellCore(
    data: WordleCellData,
    modifier: Modifier = Modifier,
    border: BorderStroke = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    containerColor: Color = Color.Transparent
) {

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(CELL_WIDTH, CELL_HEIGHT) // fix square
            .then(modifier)
            .border(border)
            .background(containerColor)
    ) {
        Text(
            text = data.value?.toString() ?: "",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black
        )
    }
}

// Warna status target (ganti sesuai theme-mu ya, sayangku~)
@Composable
fun targetColors(status: WordleCellStatus): Pair<Color, Color> {
    val border = when (status) {
        WordleCellStatus.Correct -> WordleTheme.colorScheme.statusCorrect
        WordleCellStatus.Present -> WordleTheme.colorScheme.statusPresent
        WordleCellStatus.Absent  -> WordleTheme.colorScheme.statusAbsent
        else -> WordleTheme.colorScheme.statusAbsent
    }
    val bg = when (status) {
        WordleCellStatus.Correct -> WordleTheme.colorScheme.statusCorrect
        WordleCellStatus.Present -> WordleTheme.colorScheme.statusPresent
        WordleCellStatus.Absent  -> WordleTheme.colorScheme.statusAbsent
        else -> Color.Transparent
    }

    return border to bg
}

@Composable
fun rememberWordleBoardState(): WordleBoardState {
    return rememberSaveable(saver = WordleBoardState.Saver) {
        WordleBoardState()
    }
}

@Composable
fun rememberWordleBoardState(rows: Int, columns: Int): WordleBoardState {
    return rememberSaveable(rows, columns, saver = WordleBoardState.Saver) {
        WordleBoardState().apply {
            initialize(rows, columns)
        }
    }
}

typealias WordleBoard = Array<Array<WordleCellData>>

@Stable
class WordleBoardState {

    private var onCellChangedListener: OnCellChangedListener? = null
    private var rowRevealListener: OnRowRevealListener? = null

    val board = mutableStateListOf<WordleCellData>()

    var rows by mutableIntStateOf(0)
        private set

    var columns by mutableIntStateOf(0)
        private set

    var currentActiveCellRow by mutableIntStateOf(0)
        private set

    var currentActiveCellColumn by mutableIntStateOf(0)
        private set

    private var submitBatchCounter by mutableIntStateOf(0)

    // Hitung berapa cell yang sudah selesai animasi untuk (row, batch)
    private val revealCounters = mutableMapOf<RowBatch, Int>()

    /**
     * `true` if current active cell is the last cell in the current line,
     * meaning the current line is filled and user can submit the word.
     */
    val currentLineFilled: Boolean
        get() = currentActiveCellColumn == columns

    private fun getIndex(row: Int, column: Int): Int = row * columns + column

    fun initialize(rows: Int, columns: Int) {
        this.rows = rows
        this.columns = columns

        board.clear()

        for (row in 0 until rows) {
            for (column in 0 until columns) {
                val status = if (row == 0 && column == 0) WordleCellStatus.Active else WordleCellStatus.EmptyOrFilled

                board.add(WordleCellData(row, column, status = status))
            }
        }
    }

    fun moveToNextLine() {
        if (currentActiveCellRow >= rows - 1) return

        currentActiveCellRow++
        currentActiveCellColumn = 0
    }

    /**
     * Delete current active wordle cell and move to previous cell
     */
    fun delete() {
        if (currentActiveCellColumn <= 0) return

        val currentIndex = getIndex(currentActiveCellRow, currentActiveCellColumn).coerceIn(
            minimumValue = 0,
            maximumValue = board.lastIndex
        )

        board[currentIndex] = board[currentIndex].copy(
            value = null,
            status = WordleCellStatus.EmptyOrFilled
        )

        onCellChangedListener?.onCellChanged(currentActiveCellRow, currentActiveCellColumn)

        if (currentActiveCellColumn > 0) {
            currentActiveCellColumn--

            val prevIndex = getIndex(currentActiveCellRow, currentActiveCellColumn)

            board[prevIndex] = board[prevIndex].copy(
                value = null,
                status = WordleCellStatus.Active
            )
        }
    }

    /**
     * Append word to current active wordle cell and move to next cell
     */
    fun append(char: Char) {
        if (currentActiveCellColumn >= columns) return

        val currentIndex = getIndex(currentActiveCellRow, currentActiveCellColumn)

        board[currentIndex] = board[currentIndex].copy(
            value = char,
            status = WordleCellStatus.EmptyOrFilled
        )

        onCellChangedListener?.onCellChanged(currentActiveCellRow, currentActiveCellColumn)

        if (currentActiveCellColumn < columns) {
            currentActiveCellColumn++

            /**
             * Prevent active state pindah ke line berikutnya
             */
            if (currentActiveCellColumn == columns) return

            val nextIndex = getIndex(currentActiveCellRow, currentActiveCellColumn)

            board[nextIndex] = board[nextIndex].copy(
                status = WordleCellStatus.Active
            )
        }
    }

    fun updateCellStatus(line: Int, statuses: List<WordleCellStatus>) {
        if (line >= rows) return
        if (statuses.size < columns) {
            Timber.w("statuses size (${statuses.size}) is less than columns ($columns)")
            return
        }

        submitBatchCounter++

        // i = index global, c = index kolom dalam baris
        for (c in 0 until columns) {
            val i = line * columns + c
            board[i] = board[i].copy(
                status = statuses[c],
                submitStatus = WordleCellSubmitStatus.Submitted,
                revealOrder = c,
                submitBatchId = submitBatchCounter
            )
        }
    }

    /**
     * Dipanggil dari UI per-cell ketika animasi flip cell selesai.
     */
    fun onCellRevealAnimationEnd(row: Int, batchId: Int) {
        val key = RowBatch(row, batchId)
        val newCount = (revealCounters[key] ?: 0) + 1
        revealCounters[key] = newCount

        if (newCount >= columns) {
            revealCounters.remove(key)
            rowRevealListener?.onRowRevealCompleted(row, batchId)
        }
    }

    fun getWordInCurrentRow(): String {
        return getWord(currentActiveCellRow)
    }

    fun getWord(line: Int, skipNotComplete: Boolean = true): String {
        if (line >= rows) return ""
        if (skipNotComplete && currentActiveCellColumn < columns - 1) return ""

        return StringBuilder().apply {
            for (i in line * columns until (line + 1) * columns) append(board[i].value ?: "")
        }.toString()
    }

    fun setOnCellChangedListener(listener: OnCellChangedListener) {
        onCellChangedListener = listener
    }

    fun setOnRowRevealListener(listener: OnRowRevealListener) {
        rowRevealListener = listener
    }

    private data class RowBatch(val row: Int, val batchId: Int)

    /**
     * Listener when value on cell changed
     */
    fun interface OnCellChangedListener {
        fun onCellChanged(row: Int, column: Int)
    }

    fun interface OnRowRevealListener {
        fun onRowRevealCompleted(row: Int, batchId: Int)
    }

    companion object {
        // TODO: Save rows, columns, and active index too.
        val Saver: Saver<WordleBoardState, *> = Saver(
            save = { Json.encodeToString(it.board.toList()) },
            restore = { json ->
                WordleBoardState().apply {
                    val restoredList = Json.decodeFromString<List<WordleCellData>>(json)
                    board.addAll(restoredList)
                }
            }
        )
    }

}

@Deprecated("Unused")
class WordleBoardManager(
    columns: Int,
    rows: Int
) {

    private val board: WordleBoard = Array(rows) { row ->
        Array(columns) { column ->
            WordleCellData(row, column)
        }
    }

    operator fun get(row: Int, column: Int): WordleCellData {
        return board[row][column]
    }

    operator fun set(row: Int, column: Int, cell: WordleCellData) {
        board[row] = board[row].also {
            it[column] = cell
        }
    }

}

private val CELL_WIDTH = 40.dp
private val CELL_HEIGHT = 40.dp

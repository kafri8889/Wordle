package com.anafthdev.wordle.core.wordle

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * @property row Baris pada papan
 * @property column Kolom pada papan
 * @property value Nilai pada cell
 * @property revealOrder urutan animasi dalam 1 baris (0..columns-1)
 * @property submitBatchId id batch submit terbaru (naik setiap kali user menekan submit). Kenapa perlu submitBatchId? Supaya LaunchedEffect di cell hanya jalan sekali tiap submit, bukan setiap ada recompose lain.
 */
@Parcelize
@Serializable
data class WordleCellData(
    val row: Int,
    val column: Int,
    val value: Char? = null,
    val status: WordleCellStatus = WordleCellStatus.EmptyOrFilled,
    val submitStatus: WordleCellSubmitStatus = WordleCellSubmitStatus.NotSubmitted,
    val revealOrder: Int = 0,
    val submitBatchId: Int = 0
): Parcelable

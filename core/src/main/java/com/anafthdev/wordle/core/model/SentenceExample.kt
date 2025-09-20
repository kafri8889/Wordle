package com.anafthdev.wordle.core.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class SentenceExample(
    val sentence: String,
    val translation: String? = null
): Parcelable

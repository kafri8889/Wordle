package com.anafthdev.wordle.core.model

import android.os.Parcelable
import com.anafthdev.wordle.core.data.Language
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class WordData(
    val word: String,                // kata utama, ex: "makan"
    val language: Language,          // EN / ID
    val partOfSpeech: String?,       // kata kerja, noun, dll
    val phonetic: String? = null,    // cara baca, ex: "/ma-kan/" atau IPA
    val audioUrl: String? = null,    // link audio TTS/MP3 kalau ada
    val definitions: List<String>,   // bisa lebih dari 1 definisi
    val examples: List<SentenceExample>,     // contoh kalimat
    val synonyms: List<String> = emptyList(), // sinonim opsional
    val antonyms: List<String> = emptyList()  // antonim opsional
): Parcelable

package com.anafthdev.wordle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.LaunchedEffect
import androidx.core.view.WindowCompat
import com.anafthdev.wordle.core.theme.WordleTheme
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        actionBar?.hide()

        setContent {
            // ---- JANGAN HAPUS KODE INI, KALO DI HAPUS, SEMUA INSETS BAKAL 0 NILAINYA ----
            val insets = WindowInsets.systemBars.asPaddingValues()

            LaunchedEffect(Unit) {
                Timber.i("kon: $insets")
            }
            // ---- JANGAN HAPUS KODE INI, KALO DI HAPUS, SEMUA INSETS BAKAL 0 NILAINYA ----

            WordleTheme {
                WordleNavigation()
            }
        }
    }
}

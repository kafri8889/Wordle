package com.anafthdev.wordle.core.common

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object Haptics {

    @Suppress("DEPRECATION")
    private fun vibrator(context: Context): android.os.Vibrator? {
        return if (android.os.Build.VERSION.SDK_INT >= 31) {
            // Android 12L+: gunakan VibratorManager
            val vm = context.getSystemService(android.os.VibratorManager::class.java)
            vm?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator
        }
    }

    fun tick(context: Context) {
        val vib = vibrator(context) ?: return
        if (!vib.hasVibrator()) return

        if (android.os.Build.VERSION.SDK_INT >= 29) {
            // Efek predefined yang “halus” kayak segment/tick
            vib.vibrate(android.os.VibrationEffect.createPredefined(
                android.os.VibrationEffect.EFFECT_TICK
            ))
        } else {
            // Fallback tua (sangat singkat)
            vib.vibrate(10)
        }
    }

    fun heavyClick(context: Context) {
        val vib = vibrator(context) ?: return
        if (!vib.hasVibrator()) return

        if (android.os.Build.VERSION.SDK_INT >= 29) {
            vib.vibrate(android.os.VibrationEffect.createPredefined(
                android.os.VibrationEffect.EFFECT_HEAVY_CLICK
            ))
        } else {
            vib.vibrate(30)
        }
    }

    fun playRowWaveform(context: Context, count: Int, intervalMs: Long = 90L) {
        val vib = if (android.os.Build.VERSION.SDK_INT >= 31) {
            context.getSystemService(android.os.VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator
        } ?: return
        if (!vib.hasVibrator()) return

        val tickMs = 50L
        val timings = mutableListOf<Long>()
        val amplitudes = mutableListOf<Int>()

        repeat(count) { i ->
            // jeda antar tick
            timings += if (i == 0) 1L else intervalMs
            amplitudes += 0

            // durasi tick
            timings += tickMs
            amplitudes += 255
        }

        val effect = android.os.VibrationEffect.createWaveform(
            timings.toLongArray(),
            amplitudes.toIntArray(),
            -1
        )
        vib.vibrate(effect)
    }



}

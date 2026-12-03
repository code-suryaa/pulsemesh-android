package com.example.pulsemesh_android.hardware

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.pulsemesh_android.data.LocalStore
import com.example.pulsemesh_android.model.AlertCategory
import com.example.pulsemesh_android.model.AlertRingMode
import com.example.pulsemesh_android.model.MeshPacket
import com.example.pulsemesh_android.model.PacketMode

class AlertEngine(context: Context) {

    private val appContext = context.applicationContext
    private val store = LocalStore(appContext)

    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        manager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    private var toneGenerator: ToneGenerator? = null
    private var currentAlertId: String? = null
    private val handler = Handler(Looper.getMainLooper())
    private var toneRunnable: Runnable? = null

    fun trigger(packet: MeshPacket) {
        if (packet.mode != PacketMode.SOS) return
        if (store.isAlertMuted(packet.id)) return

        currentAlertId = packet.id
        val category = AlertCategory.fromCode(packet.cat)
        val mode = store.getRingMode()

        if (mode != AlertRingMode.RING_ONLY) {
            val pattern = patternFor(category)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, 0)
            }
        }

        if (mode != AlertRingMode.VIBRATE_ONLY) {
            playTone(category)
        }
    }

    fun triggerChatTick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(80)
        }
    }

    private fun playTone(category: AlertCategory) {
        stopTone()
        val tone = when (category) {
            AlertCategory.MEDICAL -> ToneGenerator.TONE_CDMA_ABBR_ALERT
            AlertCategory.FIRE -> ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
            AlertCategory.EARTHQUAKE -> ToneGenerator.TONE_SUP_BUSY
            AlertCategory.CUSTOM -> ToneGenerator.TONE_CDMA_ONE_MIN_BEEP
        }
        runCatching {
            toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            val runnable = object : Runnable {
                override fun run() {
                    if (currentAlertId == null) return
                    runCatching { toneGenerator?.startTone(tone, 2000) }
                    handler.postDelayed(this, 2500)
                }
            }
            toneRunnable = runnable
            runnable.run()
        }
    }

    fun muteCurrentAlert() {
        currentAlertId?.let { store.muteAlertId(it) }
        stop()
    }

    fun muteAlert(packetId: String) {
        store.muteAlertId(packetId)
        if (currentAlertId == packetId) stop()
    }

    fun stop() {
        stopTone()
        vibrator.cancel()
        currentAlertId = null
    }

    private fun stopTone() {
        toneRunnable?.let { handler.removeCallbacks(it) }
        toneRunnable = null
        runCatching {
            toneGenerator?.stopTone()
            toneGenerator?.release()
        }
        toneGenerator = null
    }

    private fun patternFor(category: AlertCategory): LongArray = when (category) {
        AlertCategory.MEDICAL -> longArrayOf(0, 180, 100, 180, 500)
        AlertCategory.FIRE -> longArrayOf(0, 800, 200, 800, 200)
        AlertCategory.EARTHQUAKE -> longArrayOf(0, 400, 200, 400, 200, 400, 500)
        AlertCategory.CUSTOM -> longArrayOf(0, 150, 100, 150, 100, 150, 250, 450, 250, 150, 100, 150, 100, 150, 500)
    }
}
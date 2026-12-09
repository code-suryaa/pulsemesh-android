package com.example.pulsemesh_android.hardware

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.pulsemesh_android.MainActivity
import com.example.pulsemesh_android.model.AlertCategory
import com.example.pulsemesh_android.model.MeshPacket

/**
 * WhatsApp-style system notifications for the mesh.
 *
 * Chat aaye ya SOS — phone lock ho ya app background mein,
 * notification shade mein dikhega. Tap karne par app khul jaata hai.
 */
class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "pulsemesh_alerts"
        private const val CHANNEL_NAME = "PulseMesh alerts"
        private const val SOS_NOTIFICATION_ID = 1002
    }

    private val manager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createChannel()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Chat messages and SOS alerts from the mesh"
            }
            manager.createNotificationChannel(channel)
        }
    }

    /** App kholne ka intent — notification par tap karne par chalta hai. */
    private fun openAppIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Chat aane par — har message ki apni notification (WhatsApp jaisi). */
    fun showChat(packet: MeshPacket) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentTitle("Message from ${packet.srcName}")
            .setContentText(packet.payload)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent())
            .build()
        manager.notify(packet.id.hashCode(), notification)
    }

    /** SOS aane par — sabse upar, alarm category, ek hi notification (latest SOS). */
    fun showSos(packet: MeshPacket) {
        val category = AlertCategory.fromCode(packet.cat)?.label ?: "SOS"
        val text = packet.payload.ifBlank { "Emergency! Tap to open PulseMesh." }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("$category SOS — ${packet.srcName}")
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent())
            .build()
        manager.notify(SOS_NOTIFICATION_ID, notification)
    }
}
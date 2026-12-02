package com.example.pulsemesh_android.hardware

import android.content.Context
import android.os.Build
import android.telephony.SmsManager
import android.telephony.TelephonyManager
import com.example.pulsemesh_android.model.AlertCategory
import com.example.pulsemesh_android.model.MeshPacket

class SmsHelper(context: Context) {

    private val appContext = context.applicationContext
    private val telephony =
        appContext.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

    fun hasCellularSignal(): Boolean {
        return try {
            telephony.simState == TelephonyManager.SIM_STATE_READY &&
                    !telephony.networkOperator.isNullOrEmpty()
        } catch (e: Exception) {
            false
        }
    }

    // Signal hai aur emergency number hai, tabhi SMS bhejega. Nahi to false.
    fun sendEdgeSms(packet: MeshPacket, emergencyNumber: String): Boolean {
        if (emergencyNumber.isBlank()) return false
        if (!hasCellularSignal()) return false

        val category = AlertCategory.fromCode(packet.cat).label
        val loc = if (packet.lat != null && packet.lng != null) {
            " Loc: https://maps.google.com/?q=${packet.lat},${packet.lng}"
        } else ""
        val text = "[PULSEMESH SOS] $category - ${packet.srcName}: ${packet.payload.take(80)}$loc"

        return try {
            val sms: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                appContext.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
            val parts = sms.divideMessage(text)
            if (parts.size == 1) {
                sms.sendTextMessage(emergencyNumber, null, text, null, null)
            } else {
                sms.sendMultipartTextMessage(emergencyNumber, null, parts, null, null)
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
package com.nammashasane.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nammashasane.model.PreservationAlert

class PreservationAlertRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("alerts", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveAlert(alert: PreservationAlert) {
        val alerts = getAllAlerts().toMutableList()
        alerts.add(alert)
        val json = gson.toJson(alerts)
        prefs.edit().putString("alerts_list", json).apply()
    }

    fun getAllAlerts(): List<PreservationAlert> {
        val json = prefs.getString("alerts_list", null) ?: return emptyList()
        val type = object : TypeToken<List<PreservationAlert>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun getAlertsForInscription(inscriptionId: String): List<PreservationAlert> {
        return getAllAlerts().filter { it.inscriptionId == inscriptionId }
    }

    fun clearAllAlerts() {
        prefs.edit().remove("alerts_list").apply()
    }
}

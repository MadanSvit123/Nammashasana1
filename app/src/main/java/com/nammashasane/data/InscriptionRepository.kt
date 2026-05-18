package com.nammashasane.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nammashasane.model.Inscription
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InscriptionRepository(private val context: Context) {

    private var inscriptions: List<Inscription> = emptyList()

    init {
        loadInscriptions()
    }

    private fun loadInscriptions() {
        try {
            val jsonString = context.assets.open("inscriptions.json").bufferedReader().use { it.readText() }
            val gson = Gson()
            val type = object : TypeToken<Map<String, List<Inscription>>>() {}.type
            val data: Map<String, List<Inscription>> = gson.fromJson(jsonString, type)
            inscriptions = data["inscriptions"] ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            inscriptions = getFallbackInscriptions()
        }
    }

    fun getAllInscriptions(): List<Inscription> = inscriptions

    fun getInscriptionById(id: String): Inscription? = inscriptions.find { it.id == id }

    fun getFoundInscriptions(): List<Inscription> = inscriptions.filter { it.isFound }

    fun getNearbyInscriptions(lat: Double, lng: Double, radiusKm: Double = 50.0): List<Inscription> {
        return inscriptions.filter { inscription ->
            val distance = calculateDistance(lat, lng, inscription.latitude, inscription.longitude)
            distance <= radiusKm
        }.sortedBy { inscription ->
            calculateDistance(lat, lng, inscription.latitude, inscription.longitude)
        }
    }

    fun searchInscriptions(query: String): List<Inscription> {
        return inscriptions.filter {
            it.title.contains(query, ignoreCase = true) ||
            it.location.contains(query, ignoreCase = true) ||
            it.dynasty.contains(query, ignoreCase = true) ||
            it.ruler.contains(query, ignoreCase = true)
        }
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371.0 // Earth's radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return R * c
    }

    private fun getFallbackInscriptions(): List<Inscription> {
        return listOf(
            Inscription(
                id = "shasana_001",
                title = "Halebidu Hoysaleswara Temple Inscription",
                titleKannada = "ಹಳೆಬೀಡು ಹೊಯ್ಸಳೇಶ್ವರ ದೇವಾಲಯ ಶಾಸನ",
                location = "Halebidu, Hassan District",
                latitude = 13.2133,
                longitude = 75.9922,
                dynasty = "Hoysala",
                ruler = "Vishnuvardhana",
                date = "1120 CE",
                type = "Temple Inscription",
                originalText = "ಶ್ರೀ ವಿಷ್ಣುವರ್ಧನ ದೇವರ ಕಟ್ಟಡದ ಶಾಸನ...",
                translationEnglish = "This stone records the construction of the Hoysaleswara temple by King Vishnuvardhana in 1120 CE.",
                translationKannada = "ಈ ಶಿಲೆಯು 1120 ಕ್ರಿ.ಶ.ಯಲ್ಲಿ ಅರಸ ವಿಷ್ಣುವರ್ಧನರಿಂದ ಹೊಯ್ಸಳೇಶ್ವರ ದೇವಾಲಯದ ನಿರ್ಮಾಣವನ್ನು ದಾಖಲಿಸುತ್ತದೆ.",
                historicalContext = "The Hoysala Empire ruled much of present-day Karnataka between the 10th and 14th centuries.",
                isFound = true
            )
        )
    }
}

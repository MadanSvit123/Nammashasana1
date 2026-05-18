package com.nammashasane.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Inscription(
    val id: String,
    val title: String,
    val titleKannada: String,
    val location: String,
    val latitude: Double,
    val longitude: Double,
    val dynasty: String,
    val ruler: String,
    val date: String,
    val type: String, // Land Grant, Hero Stone, Temple, etc.
    val originalText: String,
    val translationEnglish: String,
    val translationKannada: String,
    val historicalContext: String,
    val imageUrl: String? = null,
    val isFound: Boolean = false,
    val condition: String = "Good",
    val threatReported: Boolean = false
) : Parcelable

enum class InscriptionType {
    LAND_GRANT,
    HERO_STONE,
    TEMPLE_INSCRIPTION,
    COPPER_PLATE,
    MEMORIAL_STONE,
    ROCK_EDICT
}

enum class ThreatType {
    PHYSICAL_DAMAGE,
    PAINTED_OVER,
    DEMOLITION_THREAT,
    NEGLECT
}

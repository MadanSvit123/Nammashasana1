package com.nammashasane.model

import java.util.Date

data class PreservationAlert(
    val id: String,
    val inscriptionId: String?,
    val threatType: String,
    val description: String,
    val photoPath: String?,
    val latitude: Double?,
    val longitude: Double?,
    val reportedDate: Date = Date(),
    val status: String = "PENDING" // PENDING, VERIFIED, RESOLVED
)

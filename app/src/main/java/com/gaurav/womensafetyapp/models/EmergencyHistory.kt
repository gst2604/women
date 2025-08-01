package com.gaurav.womensafetyapp.models

data class EmergencyHistory(
    val id: Int = 0,
    val type: String, // "SOS", "CALL", "SMS", "LOCATION_SHARE"
    val message: String? = null,
    val location: String? = null,
    val timestamp: String? = null,
    val contactsNotified: String? = null // Comma-separated list of contact names
) 
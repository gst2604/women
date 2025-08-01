package com.gaurav.womensafetyapp.models

data class EmergencyContact(
    val id: Int = 0,
    val name: String,
    val phone: String,
    val relationship: String? = null,
    val isActive: Boolean = true
) 
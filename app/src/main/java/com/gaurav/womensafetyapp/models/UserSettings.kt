package com.gaurav.womensafetyapp.models

data class UserSettings(
    val autoSendSMS: Boolean = true,
    val autoShareLocation: Boolean = true,
    val recordAudio: Boolean = false,
    val fakeCallEnabled: Boolean = true,
    val sosCountdown: Int = 5,
    val emergencyMessage: String = "EMERGENCY: I need help! My location is being shared."
) 
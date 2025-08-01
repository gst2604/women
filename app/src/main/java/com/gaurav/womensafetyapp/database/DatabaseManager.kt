package com.gaurav.womensafetyapp.database

import android.content.Context
import com.gaurav.womensafetyapp.models.EmergencyContact
import com.gaurav.womensafetyapp.models.EmergencyHistory
import com.gaurav.womensafetyapp.models.UserSettings

class DatabaseManager private constructor(context: Context) {
    
    private val databaseHelper = DatabaseHelper(context)
    
    companion object {
        @Volatile
        private var INSTANCE: DatabaseManager? = null
        
        fun getInstance(context: Context): DatabaseManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DatabaseManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    // Emergency Contacts operations
    fun addEmergencyContact(contact: EmergencyContact): Long {
        return databaseHelper.addEmergencyContact(contact)
    }
    
    fun getAllEmergencyContacts(): List<EmergencyContact> {
        return databaseHelper.getAllEmergencyContacts()
    }
    
    fun updateEmergencyContact(contact: EmergencyContact): Int {
        return databaseHelper.updateEmergencyContact(contact)
    }
    
    fun deleteEmergencyContact(contactId: Int): Int {
        return databaseHelper.deleteEmergencyContact(contactId)
    }
    
    // Emergency History operations
    fun addEmergencyHistory(history: EmergencyHistory): Long {
        return databaseHelper.addEmergencyHistory(history)
    }
    
    fun getEmergencyHistory(limit: Int = 50): List<EmergencyHistory> {
        return databaseHelper.getEmergencyHistory(limit)
    }
    
    // User Settings operations
    fun getSetting(key: String): String? {
        return databaseHelper.getSetting(key)
    }
    
    fun updateSetting(key: String, value: String): Int {
        return databaseHelper.updateSetting(key, value)
    }
    
    fun getAllSettings(): Map<String, String> {
        return databaseHelper.getAllSettings()
    }
    
    // Convenience methods for settings
    fun getUserSettings(): UserSettings {
        val settings = getAllSettings()
        return UserSettings(
            autoSendSMS = settings["auto_send_sms"]?.toBoolean() ?: true,
            autoShareLocation = settings["auto_share_location"]?.toBoolean() ?: true,
            recordAudio = settings["record_audio"]?.toBoolean() ?: false,
            fakeCallEnabled = settings["fake_call_enabled"]?.toBoolean() ?: true,
            sosCountdown = settings["sos_countdown"]?.toInt() ?: 5,
            emergencyMessage = settings["emergency_message"] ?: "EMERGENCY: I need help! My location is being shared."
        )
    }
    
    fun updateUserSettings(settings: UserSettings) {
        updateSetting("auto_send_sms", settings.autoSendSMS.toString())
        updateSetting("auto_share_location", settings.autoShareLocation.toString())
        updateSetting("record_audio", settings.recordAudio.toString())
        updateSetting("fake_call_enabled", settings.fakeCallEnabled.toString())
        updateSetting("sos_countdown", settings.sosCountdown.toString())
        updateSetting("emergency_message", settings.emergencyMessage)
    }
    
    // Emergency operations with database logging
    fun logSOSTriggered(location: String? = null, contactsNotified: String? = null) {
        val history = EmergencyHistory(
            type = "SOS",
            message = "SOS button triggered",
            location = location,
            contactsNotified = contactsNotified
        )
        addEmergencyHistory(history)
    }
    
    fun logEmergencyCall(phoneNumber: String, location: String? = null) {
        val history = EmergencyHistory(
            type = "CALL",
            message = "Emergency call to $phoneNumber",
            location = location
        )
        addEmergencyHistory(history)
    }
    
    fun logSMSSent(contacts: String, message: String, location: String? = null) {
        val history = EmergencyHistory(
            type = "SMS",
            message = message,
            location = location,
            contactsNotified = contacts
        )
        addEmergencyHistory(history)
    }
    
    fun logLocationShared(contacts: String, location: String) {
        val history = EmergencyHistory(
            type = "LOCATION_SHARE",
            message = "Location shared with emergency contacts",
            location = location,
            contactsNotified = contacts
        )
        addEmergencyHistory(history)
    }
} 
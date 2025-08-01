package com.gaurav.womensafetyapp.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.gaurav.womensafetyapp.models.EmergencyContact
import com.gaurav.womensafetyapp.models.EmergencyHistory
import com.gaurav.womensafetyapp.models.UserSettings

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "WomenSafetyDB"
        private const val DATABASE_VERSION = 1

        // Emergency Contacts Table
        private const val TABLE_EMERGENCY_CONTACTS = "emergency_contacts"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_PHONE = "phone"
        private const val COLUMN_RELATIONSHIP = "relationship"
        private const val COLUMN_IS_ACTIVE = "is_active"
        private const val COLUMN_CREATED_AT = "created_at"

        // Emergency History Table
        private const val TABLE_EMERGENCY_HISTORY = "emergency_history"
        private const val COLUMN_HISTORY_ID = "id"
        private const val COLUMN_HISTORY_TYPE = "type"
        private const val COLUMN_HISTORY_MESSAGE = "message"
        private const val COLUMN_HISTORY_LOCATION = "location"
        private const val COLUMN_HISTORY_TIMESTAMP = "timestamp"
        private const val COLUMN_HISTORY_CONTACTS_NOTIFIED = "contacts_notified"

        // User Settings Table
        private const val TABLE_USER_SETTINGS = "user_settings"
        private const val COLUMN_SETTING_KEY = "setting_key"
        private const val COLUMN_SETTING_VALUE = "setting_value"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Create Emergency Contacts table
        val createEmergencyContactsTable = """
            CREATE TABLE $TABLE_EMERGENCY_CONTACTS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_PHONE TEXT NOT NULL,
                $COLUMN_RELATIONSHIP TEXT,
                $COLUMN_IS_ACTIVE INTEGER DEFAULT 1,
                $COLUMN_CREATED_AT DATETIME DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()

        // Create Emergency History table
        val createEmergencyHistoryTable = """
            CREATE TABLE $TABLE_EMERGENCY_HISTORY (
                $COLUMN_HISTORY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_HISTORY_TYPE TEXT NOT NULL,
                $COLUMN_HISTORY_MESSAGE TEXT,
                $COLUMN_HISTORY_LOCATION TEXT,
                $COLUMN_HISTORY_TIMESTAMP DATETIME DEFAULT CURRENT_TIMESTAMP,
                $COLUMN_HISTORY_CONTACTS_NOTIFIED TEXT
            )
        """.trimIndent()

        // Create User Settings table
        val createUserSettingsTable = """
            CREATE TABLE $TABLE_USER_SETTINGS (
                $COLUMN_SETTING_KEY TEXT PRIMARY KEY,
                $COLUMN_SETTING_VALUE TEXT
            )
        """.trimIndent()

        db.execSQL(createEmergencyContactsTable)
        db.execSQL(createEmergencyHistoryTable)
        db.execSQL(createUserSettingsTable)

        // Insert default settings
        insertDefaultSettings(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Drop tables and recreate for now (in production, you'd want proper migration)
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EMERGENCY_CONTACTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EMERGENCY_HISTORY")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USER_SETTINGS")
        onCreate(db)
    }

    private fun insertDefaultSettings(db: SQLiteDatabase) {
        val defaultSettings = mapOf(
            "auto_send_sms" to "true",
            "auto_share_location" to "true",
            "record_audio" to "false",
            "fake_call_enabled" to "true",
            "sos_countdown" to "5",
            "emergency_message" to "EMERGENCY: I need help! My location is being shared."
        )

        for ((key, value) in defaultSettings) {
            val contentValues = ContentValues().apply {
                put(COLUMN_SETTING_KEY, key)
                put(COLUMN_SETTING_VALUE, value)
            }
            db.insert(TABLE_USER_SETTINGS, null, contentValues)
        }
    }

    // Emergency Contacts CRUD operations
    fun addEmergencyContact(contact: EmergencyContact): Long {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_NAME, contact.name)
            put(COLUMN_PHONE, contact.phone)
            put(COLUMN_RELATIONSHIP, contact.relationship)
            put(COLUMN_IS_ACTIVE, if (contact.isActive) 1 else 0)
        }
        return db.insert(TABLE_EMERGENCY_CONTACTS, null, contentValues)
    }

    fun getAllEmergencyContacts(): List<EmergencyContact> {
        val contacts = mutableListOf<EmergencyContact>()
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_EMERGENCY_CONTACTS,
            null,
            "$COLUMN_IS_ACTIVE = 1",
            null,
            null,
            null,
            "$COLUMN_NAME ASC"
        )

        with(cursor) {
            while (moveToNext()) {
                val contact = EmergencyContact(
                    id = getInt(getColumnIndexOrThrow(COLUMN_ID)),
                    name = getString(getColumnIndexOrThrow(COLUMN_NAME)),
                    phone = getString(getColumnIndexOrThrow(COLUMN_PHONE)),
                    relationship = getString(getColumnIndexOrThrow(COLUMN_RELATIONSHIP)),
                    isActive = getInt(getColumnIndexOrThrow(COLUMN_IS_ACTIVE)) == 1
                )
                contacts.add(contact)
            }
        }
        cursor.close()
        return contacts
    }

    fun updateEmergencyContact(contact: EmergencyContact): Int {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_NAME, contact.name)
            put(COLUMN_PHONE, contact.phone)
            put(COLUMN_RELATIONSHIP, contact.relationship)
            put(COLUMN_IS_ACTIVE, if (contact.isActive) 1 else 0)
        }
        return db.update(
            TABLE_EMERGENCY_CONTACTS,
            contentValues,
            "$COLUMN_ID = ?",
            arrayOf(contact.id.toString())
        )
    }

    fun deleteEmergencyContact(contactId: Int): Int {
        val db = this.writableDatabase
        return db.delete(
            TABLE_EMERGENCY_CONTACTS,
            "$COLUMN_ID = ?",
            arrayOf(contactId.toString())
        )
    }

    // Emergency History operations
    fun addEmergencyHistory(history: EmergencyHistory): Long {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_HISTORY_TYPE, history.type)
            put(COLUMN_HISTORY_MESSAGE, history.message)
            put(COLUMN_HISTORY_LOCATION, history.location)
            put(COLUMN_HISTORY_CONTACTS_NOTIFIED, history.contactsNotified)
        }
        return db.insert(TABLE_EMERGENCY_HISTORY, null, contentValues)
    }

    fun getEmergencyHistory(limit: Int = 50): List<EmergencyHistory> {
        val history = mutableListOf<EmergencyHistory>()
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_EMERGENCY_HISTORY,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_HISTORY_TIMESTAMP DESC",
            limit.toString()
        )

        with(cursor) {
            while (moveToNext()) {
                val historyItem = EmergencyHistory(
                    id = getInt(getColumnIndexOrThrow(COLUMN_HISTORY_ID)),
                    type = getString(getColumnIndexOrThrow(COLUMN_HISTORY_TYPE)),
                    message = getString(getColumnIndexOrThrow(COLUMN_HISTORY_MESSAGE)),
                    location = getString(getColumnIndexOrThrow(COLUMN_HISTORY_LOCATION)),
                    timestamp = getString(getColumnIndexOrThrow(COLUMN_HISTORY_TIMESTAMP)),
                    contactsNotified = getString(getColumnIndexOrThrow(COLUMN_HISTORY_CONTACTS_NOTIFIED))
                )
                history.add(historyItem)
            }
        }
        cursor.close()
        return history
    }

    // User Settings operations
    fun getSetting(key: String): String? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_USER_SETTINGS,
            arrayOf(COLUMN_SETTING_VALUE),
            "$COLUMN_SETTING_KEY = ?",
            arrayOf(key),
            null,
            null,
            null
        )

        return if (cursor.moveToFirst()) {
            val value = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SETTING_VALUE))
            cursor.close()
            value
        } else {
            cursor.close()
            null
        }
    }

    fun updateSetting(key: String, value: String): Int {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_SETTING_VALUE, value)
        }
        return db.update(
            TABLE_USER_SETTINGS,
            contentValues,
            "$COLUMN_SETTING_KEY = ?",
            arrayOf(key)
        )
    }

    fun getAllSettings(): Map<String, String> {
        val settings = mutableMapOf<String, String>()
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_USER_SETTINGS,
            null,
            null,
            null,
            null,
            null,
            null
        )

        with(cursor) {
            while (moveToNext()) {
                val key = getString(getColumnIndexOrThrow(COLUMN_SETTING_KEY))
                val value = getString(getColumnIndexOrThrow(COLUMN_SETTING_VALUE))
                settings[key] = value
            }
        }
        cursor.close()
        return settings
    }
} 
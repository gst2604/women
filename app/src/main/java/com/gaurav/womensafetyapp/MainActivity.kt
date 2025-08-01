package com.gaurav.womensafetyapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView
import com.gaurav.womensafetyapp.database.DatabaseManager
import com.gaurav.womensafetyapp.models.EmergencyContact

class MainActivity : AppCompatActivity() {
    
    companion object {
        private const val PERMISSION_REQUEST_CODE = 123
    }
    
    private lateinit var databaseManager: DatabaseManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize database manager
        databaseManager = DatabaseManager.getInstance(this)

        // Request permissions on app start
        requestPermissions()

        // Set up SOS button
        val sosButton = findViewById<MaterialCardView>(R.id.btn_sos)
        sosButton.setOnClickListener {
            triggerSOS()
        }

        // Set up quick access cards
        setupQuickAccessCards()

        // Set up bottom navigation
        setupBottomNavigation()
        
        // Add some sample emergency contacts if database is empty
        addSampleContacts()
    }

    private fun requestPermissions() {
        val permissions = arrayOf(
            Manifest.permission.SEND_SMS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.READ_CONTACTS
        )

        val permissionsToRequest = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()

        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, permissionsToRequest, PERMISSION_REQUEST_CODE)
        }
    }

    private fun triggerSOS() {
        Toast.makeText(this, "SOS Triggered! Sending emergency alerts...", Toast.LENGTH_LONG).show()
        
        // Log SOS event to database
        databaseManager.logSOSTriggered()
        
        // Get user settings
        val settings = databaseManager.getUserSettings()
        
        // TODO: Implement actual SOS functionality based on settings
        // 1. Send SMS to emergency contacts (if autoSendSMS is true)
        // 2. Share location (if autoShareLocation is true)
        // 3. Make emergency call
        // 4. Record audio/video (if recordAudio is true)
        
        if (settings.autoSendSMS) {
            sendEmergencySMS(settings.emergencyMessage)
        }
        
        if (settings.autoShareLocation) {
            shareLocation()
        }
    }

    private fun setupQuickAccessCards() {
        // Police card
        findViewById<MaterialCardView>(R.id.card_police).setOnClickListener {
            makeEmergencyCall("100")
        }

        // Women helpline card
        findViewById<MaterialCardView>(R.id.card_women_helpline).setOnClickListener {
            makeEmergencyCall("1091")
        }

        // Nearby help card
        findViewById<MaterialCardView>(R.id.card_nearby_help).setOnClickListener {
            // TODO: Open map with nearby police stations, hospitals, etc.
            Toast.makeText(this, "Finding nearby help...", Toast.LENGTH_SHORT).show()
        }

        // Alert friends card
        findViewById<MaterialCardView>(R.id.card_alert_friends).setOnClickListener {
            sendAlertToContacts()
        }
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    // Already on home
                    true
                }
                R.id.nav_location -> {
                    // TODO: Open location tracking
                    Toast.makeText(this, "Location tracking", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_chat -> {
                    // TODO: Open chat/help
                    Toast.makeText(this, "Chat with help", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_safety -> {
                    // TODO: Open safety tips
                    Toast.makeText(this, "Safety tips", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_profile -> {
                    // TODO: Open profile/settings
                    Toast.makeText(this, "Profile & Settings", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }

    private fun makeEmergencyCall(phoneNumber: String) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            val intent = Intent(Intent.ACTION_CALL)
            intent.data = Uri.parse("tel:$phoneNumber")
            startActivity(intent)
            
            // Log emergency call to database
            databaseManager.logEmergencyCall(phoneNumber)
        } else {
            Toast.makeText(this, "Permission needed to make calls", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(this, "All permissions granted!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Some permissions are required for safety features", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    // Database helper methods
    private fun addSampleContacts() {
        val contacts = databaseManager.getAllEmergencyContacts()
        if (contacts.isEmpty()) {
            // Add sample emergency contacts
            val sampleContacts = listOf(
                EmergencyContact(name = "Mom", phone = "+91XXXXXXXXXX", relationship = "Mother"),
                EmergencyContact(name = "Dad", phone = "+91XXXXXXXXXX", relationship = "Father"),
                EmergencyContact(name = "Sister", phone = "+91XXXXXXXXXX", relationship = "Sister"),
                EmergencyContact(name = "Best Friend", phone = "+91XXXXXXXXXX", relationship = "Friend")
            )
            
            for (contact in sampleContacts) {
                databaseManager.addEmergencyContact(contact)
            }
            
            Toast.makeText(this, "Sample emergency contacts added", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun sendEmergencySMS(message: String) {
        val contacts = databaseManager.getAllEmergencyContacts()
        if (contacts.isNotEmpty()) {
            // TODO: Implement actual SMS sending
            Toast.makeText(this, "Sending SMS to ${contacts.size} emergency contacts", Toast.LENGTH_SHORT).show()
            
            // Log SMS event
            val contactNames = contacts.joinToString(", ") { it.name }
            databaseManager.logSMSSent(contactNames, message)
        } else {
            Toast.makeText(this, "No emergency contacts found", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun shareLocation() {
        // TODO: Implement location sharing
        Toast.makeText(this, "Sharing location with emergency contacts", Toast.LENGTH_SHORT).show()
        
        // Log location share event
        val contacts = databaseManager.getAllEmergencyContacts()
        val contactNames = contacts.joinToString(", ") { it.name }
        databaseManager.logLocationShared(contactNames, "Current Location")
    }
    
    private fun sendAlertToContacts() {
        val contacts = databaseManager.getAllEmergencyContacts()
        if (contacts.isNotEmpty()) {
            Toast.makeText(this, "Alerting ${contacts.size} emergency contacts", Toast.LENGTH_SHORT).show()
            
            // Log alert event
            val contactNames = contacts.joinToString(", ") { it.name }
            databaseManager.logSMSSent(contactNames, "ALERT: I need immediate assistance!")
        } else {
            Toast.makeText(this, "No emergency contacts found. Please add contacts in settings.", Toast.LENGTH_LONG).show()
        }
    }
} 
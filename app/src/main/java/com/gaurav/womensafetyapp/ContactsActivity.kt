package com.gaurav.womensafetyapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.gaurav.womensafetyapp.database.DatabaseManager
import com.gaurav.womensafetyapp.models.EmergencyContact

class ContactsActivity : AppCompatActivity() {
    
    private lateinit var databaseManager: DatabaseManager
    private lateinit var contactsAdapter: ContactsAdapter
    private lateinit var recyclerView: RecyclerView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacts)
        
        databaseManager = DatabaseManager.getInstance(this)
        
        setupRecyclerView()
        setupFloatingActionButton()
        loadContacts()
    }
    
    private fun setupRecyclerView() {
        recyclerView = findViewById(R.id.recycler_contacts)
        contactsAdapter = ContactsAdapter(
            onContactClick = { contact -> editContact(contact) },
            onContactDelete = { contact -> deleteContact(contact) }
        )
        
        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@ContactsActivity)
            adapter = contactsAdapter
        }
    }
    
    private fun setupFloatingActionButton() {
        findViewById<FloatingActionButton>(R.id.fab_add_contact).setOnClickListener {
            showAddContactDialog()
        }
    }
    
    private fun loadContacts() {
        val contacts = databaseManager.getAllEmergencyContacts()
        contactsAdapter.updateContacts(contacts)
    }
    
    private fun showAddContactDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_contact, null)
        
        AlertDialog.Builder(this)
            .setTitle("Add Emergency Contact")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                // TODO: Get input from dialog and add contact
                val name = "New Contact" // Get from EditText
                val phone = "+91XXXXXXXXXX" // Get from EditText
                val relationship = "Friend" // Get from EditText
                
                val contact = EmergencyContact(
                    name = name,
                    phone = phone,
                    relationship = relationship
                )
                
                databaseManager.addEmergencyContact(contact)
                loadContacts()
                Toast.makeText(this, "Contact added successfully", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun editContact(contact: EmergencyContact) {
        // TODO: Show edit dialog
        Toast.makeText(this, "Edit contact: ${contact.name}", Toast.LENGTH_SHORT).show()
    }
    
    private fun deleteContact(contact: EmergencyContact) {
        AlertDialog.Builder(this)
            .setTitle("Delete Contact")
            .setMessage("Are you sure you want to delete ${contact.name}?")
            .setPositiveButton("Delete") { _, _ ->
                databaseManager.deleteEmergencyContact(contact.id)
                loadContacts()
                Toast.makeText(this, "Contact deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
} 
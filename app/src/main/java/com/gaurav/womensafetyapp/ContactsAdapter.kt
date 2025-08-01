package com.gaurav.womensafetyapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gaurav.womensafetyapp.models.EmergencyContact

class ContactsAdapter(
    private val onContactClick: (EmergencyContact) -> Unit,
    private val onContactDelete: (EmergencyContact) -> Unit
) : RecyclerView.Adapter<ContactsAdapter.ContactViewHolder>() {

    private var contacts = listOf<EmergencyContact>()

    fun updateContacts(newContacts: List<EmergencyContact>) {
        contacts = newContacts
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contact, parent, false)
        return ContactViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        holder.bind(contacts[position])
    }

    override fun getItemCount(): Int = contacts.size

    inner class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tv_contact_name)
        private val tvPhone: TextView = itemView.findViewById(R.id.tv_contact_phone)
        private val tvRelationship: TextView = itemView.findViewById(R.id.tv_contact_relationship)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete_contact)

        fun bind(contact: EmergencyContact) {
            tvName.text = contact.name
            tvPhone.text = contact.phone
            tvRelationship.text = contact.relationship ?: "Emergency Contact"

            itemView.setOnClickListener {
                onContactClick(contact)
            }

            btnDelete.setOnClickListener {
                onContactDelete(contact)
            }
        }
    }
} 
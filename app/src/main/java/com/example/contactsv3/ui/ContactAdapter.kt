package com.example.contactsv3.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.contactsv3.databinding.ItemContactBinding
import com.example.contactsv3.model.Contact
import com.example.contactsv3.util.ImageUtils

/**
 * Adapter : transforme chaque Contact en ligne. Le clic renvoie l'ID du contact
 * (et non la position) : sûr même quand la liste est filtrée.
 */
class ContactAdapter(
    private val onClick: (Contact) -> Unit
) : ListAdapter<Contact, ContactAdapter.ContactViewHolder>(Diff) {

    /** ViewHolder : mémorise les vues d'une ligne pour les réutiliser au défilement. */
    class ContactViewHolder(val binding: ItemContactBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val b = ItemContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ContactViewHolder(b)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = getItem(position)
        holder.binding.tvNomComplet.text = "${contact.nom} ${contact.prenom}"
        holder.binding.tvTelephone.text = contact.telephone
        ImageUtils.load(holder.binding.ivPhoto, contact.photoPath, 160)
        holder.binding.root.setOnClickListener { onClick(contact) }
    }

    private object Diff : DiffUtil.ItemCallback<Contact>() {
        override fun areItemsTheSame(a: Contact, b: Contact) = a.id == b.id
        override fun areContentsTheSame(a: Contact, b: Contact) = a == b
    }
}

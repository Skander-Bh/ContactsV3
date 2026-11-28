package com.example.contactsv3.util

import com.example.contactsv3.model.Contact
import java.text.Normalizer

/** Logique de filtrage pure (testable sans Android). */
object ContactFilter {

    /** Minuscules + suppression des accents : « Hélène » correspond à « helene ». */
    fun normalize(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase()
            .trim()

    private fun digits(s: String) = s.filter { !it.isWhitespace() && it != '-' && it != '.' }

    fun matches(contact: Contact, query: String): Boolean {
        val q = normalize(query)
        if (q.isEmpty()) return true
        val qPhone = digits(q)
        return normalize(contact.nom).contains(q) ||
            normalize(contact.prenom).contains(q) ||
            normalize(contact.nomComplet).contains(q) ||
            normalize(contact.email).contains(q) ||
            (qPhone.isNotEmpty() && digits(contact.telephone).contains(qPhone))
    }

    fun filter(contacts: List<Contact>, query: String): List<Contact> =
        contacts.filter { matches(it, query) }
}

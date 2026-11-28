package com.example.contactsv3.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.contactsv3.model.Contact
import com.example.contactsv3.model.DemoData
import com.example.contactsv3.util.ContactFilter

/**
 * ViewModel PARTAGÉ (scope Activity) : source unique de vérité en mémoire.
 * Il survit à la rotation et notifie la liste dès qu'un contact est modifié.
 */
class ContactsViewModel : ViewModel() {

    private val _contacts = MutableLiveData(DemoData.contacts())
    val contacts: LiveData<List<Contact>> = _contacts

    /** Texte de recherche conservé (rotation, retour depuis le détail). */
    private val _query = MutableLiveData("")
    val query: LiveData<String> = _query

    /** Liste filtrée recalculée à chaque changement de données OU de requête. */
    val filteredContacts = MediatorLiveData<List<Contact>>().apply {
        fun refresh() {
            value = ContactFilter.filter(_contacts.value.orEmpty(), _query.value.orEmpty())
        }
        addSource(_contacts) { refresh() }
        addSource(_query) { refresh() }
    }

    fun setQuery(q: String) {
        if (_query.value != q) _query.value = q
    }

    /** Recherche par IDENTIFIANT (jamais par position de ligne). */
    fun getContact(id: Int): Contact? = _contacts.value?.firstOrNull { it.id == id }

    fun update(updated: Contact) {
        _contacts.value = _contacts.value.orEmpty().map { if (it.id == updated.id) updated else it }
    }
}

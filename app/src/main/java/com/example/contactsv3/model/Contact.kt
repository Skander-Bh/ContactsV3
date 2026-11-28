package com.example.contactsv3.model

/** Modèle d'un contact. La position GPS est optionnelle (null = non définie). */
data class Contact(
    val id: Int,
    val nom: String,
    val prenom: String,
    val telephone: String,
    val email: String = "",
    /** Chemin absolu d'un fichier image local ; null = photo par défaut. */
    val photoPath: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
) {
    val nomComplet: String get() = "$prenom $nom".trim()
    val aUnePosition: Boolean get() = latitude != null && longitude != null
}

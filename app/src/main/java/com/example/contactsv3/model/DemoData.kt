package com.example.contactsv3.model

/** Contacts de démonstration : coordonnées valides, ou aucune position (null). */
object DemoData {
    fun contacts(): List<Contact> = listOf(
        Contact(1, "Ben Haddada", "Skander", "+216 20 123 456", "skander@example.com", null, 33.8076, 10.8451), // Djerba
        Contact(2, "Trabelsi", "Amira", "+216 98 765 432", "amira.trabelsi@example.com", null, 36.8065, 10.1815), // Tunis
        Contact(3, "Gharbi", "Mohamed", "+216 22 334 455", "m.gharbi@example.com", null, 34.7406, 10.7603), // Sfax
        Contact(4, "Jlassi", "Sarra", "+216 55 667 788", "sarra.jlassi@example.com", null, 35.8256, 10.6084), // Sousse
        Contact(5, "Hamrouni", "Olfa", "+216 29 112 233", "olfa.h@example.com", null, null, null), // pas de position
        Contact(6, "Mansour", "Yassine", "+216 50 445 566", "yassine.m@example.com", null, 33.5731, 11.0950), // Houmt Souk région
        Contact(7, "Dupont", "Claire", "+33 6 12 34 56 78", "claire.dupont@example.com", null, 48.8566, 2.3522), // Paris
        Contact(8, "Khelifi", "Nour", "+216 24 998 877", "nour.k@example.com", null, null, null)
    )
}

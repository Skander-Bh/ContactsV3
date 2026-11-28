package com.example.contactsv3.util

import com.example.contactsv3.model.Contact
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactFilterTest {
    private val list = listOf(
        Contact(1, "Trabelsi", "Amira", "+216 98 765 432", "a@x.com"),
        Contact(2, "Gharbi", "Hélène", "+216 22 334 455", "h@x.com"),
        Contact(3, "Dupont", "Claire", "+33 6 12 34 56 78", "c@x.com")
    )

    @Test fun parNom() = assertEquals(listOf(1), ContactFilter.filter(list, "trab").map { it.id })
    @Test fun parPrenomSansCasse() = assertEquals(listOf(3), ContactFilter.filter(list, "CLAIRE").map { it.id })
    @Test fun parAccent() = assertEquals(listOf(2), ContactFilter.filter(list, "helene").map { it.id })
    @Test fun parTelephoneAvecEspaces() = assertEquals(listOf(2), ContactFilter.filter(list, "22 33").map { it.id })
    @Test fun aucunResultat() = assertTrue(ContactFilter.filter(list, "zzz").isEmpty())
    @Test fun requeteVideRetourneTout() = assertEquals(3, ContactFilter.filter(list, "  ").size)
    @Test fun lIdReste() = assertEquals(3, ContactFilter.filter(list, "dupont").first().id)
}

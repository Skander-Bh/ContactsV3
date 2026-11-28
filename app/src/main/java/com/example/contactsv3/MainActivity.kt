package com.example.contactsv3

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.contactsv3.ui.CarteContactFragment
import com.example.contactsv3.ui.DetailContactFragment
import com.example.contactsv3.ui.ListeContactsFragment

/** Unique activité : héberge les fragments dans le FragmentContainerView. */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Seulement au premier lancement : après rotation, le FragmentManager
        // restaure lui-même les fragments (sinon on les empilerait en double).
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragment_container, ListeContactsFragment())
            }
        }
    }

    /** Liste -> Détail (passage de l'identifiant par Bundle). */
    fun ouvrirDetail(contactId: Int) {
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.fragment_container, DetailContactFragment.newInstance(contactId))
            addToBackStack("detail")
        }
    }

    /** Détail -> Carte. Les coordonnées sont facultatives (null = aucune position). */
    fun ouvrirCarte(contactId: Int, latitude: Double?, longitude: Double?) {
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(
                R.id.fragment_container,
                CarteContactFragment.newInstance(contactId, latitude, longitude)
            )
            addToBackStack("carte")
        }
    }
}

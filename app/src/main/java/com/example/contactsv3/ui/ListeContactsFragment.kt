package com.example.contactsv3.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.contactsv3.MainActivity
import com.example.contactsv3.R
import com.example.contactsv3.databinding.FragmentListeContactsBinding
import com.example.contactsv3.viewmodel.ContactsViewModel

class ListeContactsFragment : Fragment() {

    private var _binding: FragmentListeContactsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ContactsViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentListeContactsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = ContactAdapter { contact ->
            (requireActivity() as MainActivity).ouvrirDetail(contact.id)
        }
        binding.recyclerContacts.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerContacts.adapter = adapter

        // Restaure le texte de recherche AVANT d'installer l'écouteur.
        binding.etRecherche.setText(viewModel.query.value.orEmpty())
        // Filtrage en direct, à chaque caractère, sans bouton de validation.
        binding.etRecherche.doAfterTextChanged { viewModel.setQuery(it?.toString().orEmpty()) }

        viewModel.filteredContacts.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.tvVide.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            binding.recyclerContacts.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.titre_liste)
    }

    override fun onDestroyView() {
        binding.recyclerContacts.adapter = null
        _binding = null
        super.onDestroyView()
    }
}

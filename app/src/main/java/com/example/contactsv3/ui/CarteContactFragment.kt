package com.example.contactsv3.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.contactsv3.R
import com.example.contactsv3.databinding.FragmentCarteContactBinding
import com.example.contactsv3.util.CoordinateValidator
import com.example.contactsv3.viewmodel.ContactsViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class CarteContactFragment : Fragment() {

    private var _binding: FragmentCarteContactBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ContactsViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentCarteContactBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = requireArguments()
        val contact = viewModel.getContact(args.getInt(ARG_ID, -1))
        val lat = if (args.containsKey(ARG_LAT)) args.getDouble(ARG_LAT) else null
        val lon = if (args.containsKey(ARG_LON)) args.getDouble(ARG_LON) else null

        when {
            lat == null || lon == null -> afficherMessage(R.string.msg_carte_sans_coord)
            !CoordinateValidator.isValid(lat, lon) -> afficherMessage(R.string.msg_carte_invalide)
            else -> {
                val position = LatLng(lat, lon)
                val titre = contact?.nomComplet ?: getString(R.string.titre_carte)
                val mapFragment = childFragmentManager.findFragmentById(R.id.map) as? SupportMapFragment
                mapFragment?.getMapAsync { map ->
                    map.uiSettings.isZoomControlsEnabled = true
                    map.addMarker(MarkerOptions().position(position).title(titre))?.showInfoWindow()
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 14f))
                }
            }
        }
    }

    private fun afficherMessage(res: Int) {
        binding.map.visibility = View.GONE
        binding.tvMessage.setText(res)
        binding.tvMessage.visibility = View.VISIBLE
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.titre_carte)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_ID = "contact_id"
        private const val ARG_LAT = "latitude"
        private const val ARG_LON = "longitude"

        fun newInstance(contactId: Int, latitude: Double?, longitude: Double?) =
            CarteContactFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_ID, contactId)
                    if (latitude != null) putDouble(ARG_LAT, latitude)
                    if (longitude != null) putDouble(ARG_LON, longitude)
                }
            }
    }
}

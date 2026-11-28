package com.example.contactsv3.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.contactsv3.MainActivity
import com.example.contactsv3.R
import com.example.contactsv3.databinding.FragmentDetailContactBinding
import com.example.contactsv3.model.Contact
import com.example.contactsv3.util.CoordinateValidator
import com.example.contactsv3.util.ImageUtils
import com.example.contactsv3.viewmodel.ContactsViewModel
import java.io.File

class DetailContactFragment : Fragment() {

    private var _binding: FragmentDetailContactBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ContactsViewModel by activityViewModels()

    private var contactId: Int = -1
    private var contact: Contact? = null

    /** Nouvelle photo choisie mais pas encore enregistrée (annulable). */
    private var pendingPhotoPath: String? = null
    /** Fichier cible de l'appareil photo en cours. */
    private var cameraFilePath: String? = null

    // ---- Résultats d'activités (enregistrés avant STARTED, survivent à la rotation) ----
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri == null) {
                toast(R.string.msg_galerie_annulee)
            } else {
                val file = ImageUtils.importFromUri(requireContext(), uri)
                if (file == null) toast(R.string.msg_photo_erreur) else setPendingPhoto(file.absolutePath)
            }
        }

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
            val path = cameraFilePath
            cameraFilePath = null
            if (success && path != null && ImageUtils.shrinkInPlace(File(path), 1024)) {
                setPendingPhoto(path)
            } else {
                path?.let { File(it).delete() }
                toast(R.string.msg_camera_annulee)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        contactId = requireArguments().getInt(ARG_ID, -1)
        pendingPhotoPath = savedInstanceState?.getString(STATE_PENDING)
        cameraFilePath = savedInstanceState?.getString(STATE_CAMERA)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentDetailContactBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val c = viewModel.getContact(contactId)
        if (c == null) {
            toast(R.string.msg_contact_introuvable)
            parentFragmentManager.popBackStack()
            return
        }
        contact = c

        // L'affichage dépend du modèle ; après rotation Android restaure ensuite
        // le texte déjà saisi par l'utilisateur (champs avec id).
        with(binding) {
            etNom.setText(c.nom)
            etPrenom.setText(c.prenom)
            etTelephone.setText(c.telephone)
            etEmail.setText(c.email)
            etLatitude.setText(c.latitude?.toString().orEmpty())
            etLongitude.setText(c.longitude?.toString().orEmpty())
        }
        ImageUtils.load(binding.ivPhoto, pendingPhotoPath ?: c.photoPath, 400)

        binding.btnAppeler.setOnClickListener { appeler() }
        binding.btnEmail.setOnClickListener { envoyerEmail() }
        binding.btnGalerie.setOnClickListener { ouvrirGalerie() }
        binding.btnCamera.setOnClickListener { prendrePhoto() }
        binding.btnCarte.setOnClickListener { voirSurCarte() }
        binding.btnEnregistrer.setOnClickListener { enregistrer() }
        binding.btnAnnuler.setOnClickListener { annuler() }
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.titre_detail)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_PENDING, pendingPhotoPath)
        outState.putString(STATE_CAMERA, cameraFilePath)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    // ---------------- Actions ----------------

    private fun appeler() {
        val tel = binding.etTelephone.text.toString().trim()
        if (tel.isEmpty()) { toast(R.string.msg_numero_absent); return }
        // ACTION_DIAL ouvre le composeur sans demander la permission CALL_PHONE.
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(tel)))
        lancer(intent, R.string.msg_pas_composeur)
    }

    private fun envoyerEmail() {
        val mail = binding.etEmail.text.toString().trim()
        if (mail.isEmpty()) { toast(R.string.msg_email_absent); return }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(mail))
        }
        lancer(intent, R.string.msg_pas_messagerie)
    }

    private fun ouvrirGalerie() {
        try {
            galleryLauncher.launch("image/*")
        } catch (e: ActivityNotFoundException) {
            toast(R.string.msg_pas_galerie)
        }
    }

    private fun prendrePhoto() {
        val file = ImageUtils.newPhotoFile(requireContext(), "cam")
        val uri = FileProvider.getUriForFile(
            requireContext(), "${requireContext().packageName}.fileprovider", file
        )
        cameraFilePath = file.absolutePath
        try {
            cameraLauncher.launch(uri)
        } catch (e: ActivityNotFoundException) {
            cameraFilePath = null
            toast(R.string.msg_pas_camera)
        } catch (e: SecurityException) {
            cameraFilePath = null
            toast(R.string.msg_pas_camera)
        }
    }

    private fun voirSurCarte() {
        val r = validerCoordonnees() ?: return
        (requireActivity() as MainActivity).ouvrirCarte(contactId, r.latitude, r.longitude)
    }

    private fun enregistrer() {
        val c = contact ?: return
        clearErrors()

        val nom = binding.etNom.text.toString().trim()
        val prenom = binding.etPrenom.text.toString().trim()
        val tel = binding.etTelephone.text.toString().trim()
        val mail = binding.etEmail.text.toString().trim()
        var ok = true

        if (nom.isEmpty()) { binding.tilNom.error = getString(R.string.err_obligatoire); ok = false }
        if (prenom.isEmpty()) { binding.tilPrenom.error = getString(R.string.err_obligatoire); ok = false }
        if (tel.isEmpty()) { binding.tilTelephone.error = getString(R.string.err_obligatoire); ok = false }
        if (mail.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(mail).matches()) {
            binding.tilEmail.error = getString(R.string.err_email); ok = false
        }
        val coords = validerCoordonnees()
        if (!ok || coords == null) return

        viewModel.update(
            c.copy(
                nom = nom, prenom = prenom, telephone = tel, email = mail,
                photoPath = pendingPhotoPath ?: c.photoPath,
                latitude = coords.latitude, longitude = coords.longitude
            )
        )
        toast(R.string.msg_enregistre)
        // La liste (observant le ViewModel partagé) est déjà à jour au retour.
        parentFragmentManager.popBackStack()
    }

    private fun annuler() {
        // Rien n'est écrit dans le ViewModel : les anciennes valeurs sont conservées.
        pendingPhotoPath?.let { File(it).delete() }
        pendingPhotoPath = null
        parentFragmentManager.popBackStack()
    }

    // ---------------- Outils ----------------

    /** Retourne le résultat si valide, sinon affiche les erreurs et retourne null. */
    private fun validerCoordonnees(): CoordinateValidator.Result? {
        binding.tilLatitude.error = null
        binding.tilLongitude.error = null
        val r = CoordinateValidator.validate(
            binding.etLatitude.text.toString(), binding.etLongitude.text.toString()
        )
        when (r.error) {
            CoordinateValidator.Error.NONE -> return r
            CoordinateValidator.Error.LAT_NOT_NUMBER -> binding.tilLatitude.error = getString(R.string.err_lat_nombre)
            CoordinateValidator.Error.LON_NOT_NUMBER -> binding.tilLongitude.error = getString(R.string.err_lon_nombre)
            CoordinateValidator.Error.LAT_RANGE -> binding.tilLatitude.error = getString(R.string.err_lat_plage)
            CoordinateValidator.Error.LON_RANGE -> binding.tilLongitude.error = getString(R.string.err_lon_plage)
            CoordinateValidator.Error.INCOMPLETE -> {
                binding.tilLatitude.error = getString(R.string.err_coord_incompletes)
                binding.tilLongitude.error = getString(R.string.err_coord_incompletes)
            }
        }
        return null
    }

    private fun clearErrors() = with(binding) {
        tilNom.error = null; tilPrenom.error = null; tilTelephone.error = null; tilEmail.error = null
    }

    private fun setPendingPhoto(path: String) {
        if (pendingPhotoPath != null && pendingPhotoPath != path) File(pendingPhotoPath!!).delete()
        pendingPhotoPath = path
        _binding?.let { ImageUtils.load(it.ivPhoto, path, 400) }
    }

    private fun lancer(intent: Intent, messageIndisponible: Int) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            toast(messageIndisponible)
        }
    }

    private fun toast(res: Int) {
        context?.let { Toast.makeText(it, res, Toast.LENGTH_SHORT).show() }
    }

    companion object {
        private const val ARG_ID = "contact_id"
        private const val STATE_PENDING = "pending_photo"
        private const val STATE_CAMERA = "camera_file"

        fun newInstance(contactId: Int) = DetailContactFragment().apply {
            arguments = Bundle().apply { putInt(ARG_ID, contactId) }
        }
    }
}

package com.example.iffitness.publicProfile

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.example.iffitness.R
import com.example.iffitness.SportManager
import com.example.iffitness.UserManager
import kotlin.text.get

class PublicProfilePersonalInfo : Fragment() {
    private var utente1: UserManager.User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val username = arguments?.getString("username") ?: "admin"
        utente1 = UserManager.getUser(username)
    }
    private lateinit var weightTextView: TextView
    private lateinit var heightTextView: TextView
    private lateinit var ageTextView: TextView
    private lateinit var calorieGiornaliereTextView: TextView
    private lateinit var genderTextView: TextView
    private lateinit var attivitaContainer: LinearLayout
    private lateinit var ultimaAttivitaImageView: ImageView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.public_profile_fragment_personal_info, container, false)
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inizializza Views
        weightTextView = view.findViewById(R.id.tv_peso)
        heightTextView = view.findViewById(R.id.tv_altezza)
        ageTextView = view.findViewById(R.id.tv_eta)
        calorieGiornaliereTextView = view.findViewById(R.id.tv_calorie)
        genderTextView = view.findViewById(R.id.tv_genere_public_profile)
        ultimaAttivitaImageView = view.findViewById(R.id.last_activity_image_public_profile)


        // Mostra dati utente
        weightTextView.text = "${utente1?.peso ?: 0f} KG"
        heightTextView.text = "${utente1?.altezza ?: 0f} CM"
        ageTextView.text = "${utente1?.eta ?: 0} ANNI"
        calorieGiornaliereTextView.text = "${utente1?.calorieGiornaliere ?: 0} KCAL"
        attivitaContainer = view.findViewById(R.id.leMieAttivita)

        // Setto l'icona dell'ultima attività
        val lastPost = utente1?.postList?.lastOrNull()
        if (lastPost != null) {
            // Use the post title as the sport key
            val sportIconResId = SportManager.sports[lastPost.getActivity()?.sport]?.imageIconResId ?: R.drawable.ic_attivita
            ultimaAttivitaImageView.setImageResource(sportIconResId)
        }

        // Implementazione privacy struttura fisica
        val invisibleInfoTextView = view.findViewById<TextView>(R.id.tv_invisible_info)
        val physicalSection = view.findViewById<LinearLayout>(R.id.sezione_struttura_fisica_public_profile)

        // Check privacy
        val isPrivate = utente1?.isPrivateProfile == true

        if (isPrivate) {
            physicalSection.visibility = View.GONE
            invisibleInfoTextView.visibility = View.VISIBLE
        } else {
            physicalSection.visibility = View.VISIBLE
            invisibleInfoTextView.visibility = View.GONE
        }

        setupAttivitaViews()

        // Imposta la UI iniziale basata sul genere attuale
        utente1?.genere?.let { displayGender(it) }
    }



    // Mostra bordo attorno al genere selezionato
    private fun displayGender(genere: String) {

        when (genere) {
            "Uomo" -> genderTextView.text = "Uomo"
            "Donna" -> genderTextView.text = "Donna"
            "Altro" -> genderTextView.text = "Non specificato"
            else -> genderTextView.text = "Non specificato"
        }
    }



    private fun setupAttivitaViews() {
        // Pulisci il container se necessario
        attivitaContainer.removeAllViews()

        // Ottieni la lista delle attività dall'utente (esempio)
        val listaAttivita = utente1?.favoriteActivities

        // Aggiungi una ImageView per ogni attività
        listaAttivita?.forEachIndexed { index, attivita ->
            val imageView = ImageView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    resources.getDimensionPixelSize(R.dimen.attivita_image_size),
                    resources.getDimensionPixelSize(R.dimen.attivita_image_size)
                ).apply {
                    marginEnd = if (index < listaAttivita.size - 1) {
                        resources.getDimensionPixelSize(R.dimen.attivita_image_margin) // 8dp
                    } else {
                        0
                    }
                }

                // Imposta l'immagine in base al tipo di attività
                val drawableId = SportManager.sports[attivita]?.imageIconResId ?: R.drawable.ic_attivita

                setImageResource(drawableId)
                contentDescription = attivita
                scaleType = ImageView.ScaleType.CENTER_CROP
            }

            attivitaContainer.addView(imageView)
        }
    }
}
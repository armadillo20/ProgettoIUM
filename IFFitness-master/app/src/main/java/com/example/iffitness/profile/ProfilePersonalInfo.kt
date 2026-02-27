package com.example.iffitness.profile

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.lifecycle.ViewModelProvider
import com.example.iffitness.R
import com.example.iffitness.UserManager
import com.example.iffitness.SportManager
import kotlin.toString

class ProfilePersonalInfo : Fragment() {
    private lateinit var weightTextView: TextView
    private lateinit var heightTextView: TextView
    private lateinit var ageTextView: TextView
    private lateinit var calorieGiornaliereTextView: TextView
    private lateinit var usernameTextView: TextView
    private lateinit var emailTextView: TextView
    private lateinit var genderTextView: TextView
    private lateinit var showBtn : ImageView
    private lateinit var passwordTextView: TextView
    private lateinit var attivitaContainer: LinearLayout
    private lateinit var modifyStructBtn: ImageView
    private lateinit var modifyAccountData: ImageView
    private lateinit var sharedUserViewModel: SharedUserViewModel
    private lateinit var privateProfileSwitch : SwitchCompat
    private lateinit var addActivityBtn: ImageView
    private lateinit var ultimaAttivitaImageView: ImageView

    private var utente1 = UserManager.getUser(UserManager.currentUser?.username ?: "admin") // Ottieni l'utente corrente, se non esiste usa "admin"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.profile_fragment_personal_info, container, false)
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //Inizializza Views
        weightTextView = view.findViewById(R.id.tv_peso)
        heightTextView = view.findViewById(R.id.tv_altezza)
        ageTextView = view.findViewById(R.id.tv_eta)
        usernameTextView = view.findViewById(R.id.tv_username)
        emailTextView = view.findViewById(R.id.tv_email)
        passwordTextView = view.findViewById(R.id.tv_password)
        calorieGiornaliereTextView = view.findViewById(R.id.tv_calorie)
        genderTextView = view.findViewById(R.id.tv_genere)
        showBtn = view.findViewById(R.id.show_btn)
        modifyStructBtn = view.findViewById(R.id.btn_modifica1)
        modifyAccountData = view.findViewById(R.id.btn_modifica2)
        privateProfileSwitch = view.findViewById(R.id.switch_private)
        attivitaContainer = view.findViewById(R.id.leMieAttivita)
        addActivityBtn = view.findViewById(R.id.btn_add_activity)
        ultimaAttivitaImageView = view.findViewById(R.id.last_activity_image_personal_profile)

        // Mostra dati utente
        updateUserData()

        sharedUserViewModel = ViewModelProvider(requireActivity())[SharedUserViewModel::class.java]
        sharedUserViewModel.utente.value = utente1

        setupAttivitaViews()

        privateProfileSwitch.setOnCheckedChangeListener { _, isChecked ->
            utente1?.isPrivateProfile = isChecked
        }

        showBtn.setOnClickListener {
            showPassword()
        }
        addActivityBtn.setOnClickListener {
            showAddActivityDialog()
        }

        // Modifica dati struttura fisica
        modifyStructBtn.setOnClickListener {
            showPhysicalDataDialog()
        }

        // Modifica dati account
        modifyAccountData.setOnClickListener {
            showAccountDataDialog()
        }

        // Imposta la UI iniziale basata sul genere attuale
        utente1?.genere?.let { displayGender(it) }

        // Click listener per i bottoni del genere

        // Setto l'icona dell'ultima attività
        val lastPost = utente1?.postList?.lastOrNull()
        if (lastPost != null) {
            // Use the post title as the sport key
            val sportIconResId = SportManager.sports[lastPost.getActivity()?.sport]?.imageIconResId ?: R.drawable.ic_attivita
            ultimaAttivitaImageView.setImageResource(sportIconResId)
        }
    }


    private fun setupAttivitaViews() {
        // Pulisci il container se necessario
        attivitaContainer.removeAllViews()

        // Ottieni la lista delle attività dall'utente
        val listaAttivita = utente1?.favoriteActivities ?: listOf()

        if (listaAttivita.isEmpty()) {
            // Se non ci sono attività, mostra un messaggio o lascia vuoto
            return
        }

        // Aggiungi una ImageView per ogni attività
        listaAttivita.forEachIndexed { index, attivita ->
            val imageView = ImageView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    resources.getDimensionPixelSize(R.dimen.attivita_image_size),
                    resources.getDimensionPixelSize(R.dimen.attivita_image_size)
                ).apply {
                    marginEnd = if (index < listaAttivita.size - 1) {
                        resources.getDimensionPixelSize(R.dimen.attivita_image_margin)
                    } else {
                        0
                    }
                }

                // Cerca l'immagine corrispondente nel SportManager
                val drawableId = SportManager.sports[attivita]?.imageIconResId ?: R.drawable.ic_attivita

                setImageResource(drawableId)
                contentDescription = attivita
                scaleType = ImageView.ScaleType.CENTER_CROP

                // Aggiungi un click listener per rimuovere l'attività (opzionale)
                setOnLongClickListener {
                    showRemoveActivityDialog(attivita)
                    true
                }
            }

            attivitaContainer.addView(imageView)
        }
    }

    private fun showAddActivityDialog() {
        val allSports = SportManager.sports.keys.toList()
        val currentActivities = utente1?.favoriteActivities ?: listOf()
        val sportsArray = allSports.toTypedArray()
        val checkedItems = BooleanArray(sportsArray.size) { i ->
            currentActivities.any { it.equals(sportsArray[i], ignoreCase = true) }
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Seleziona Sport Preferiti")
            .setMultiChoiceItems(sportsArray, checkedItems) { _, which, isChecked ->
                checkedItems[which] = isChecked
            }
            .setPositiveButton("Salva") { _, _ ->
                val selectedSports = mutableListOf<String>()
                for (i in checkedItems.indices) {
                    if (checkedItems[i]) {
                        selectedSports.add(sportsArray[i])
                    }
                }
                utente1?.favoriteActivities = selectedSports
                setupAttivitaViews()
                android.widget.Toast.makeText(
                    requireContext(),
                    "Attività preferite aggiornate!",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    // Modifica il metodo setupAttivitaViews per gestire meglio le nuove attività


    // Metodo opzionale per rimuovere un'attività con long press
    private fun showRemoveActivityDialog(attivita: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Rimuovi Attività")
            .setMessage("Vuoi rimuovere '$attivita' dalle tue attività preferite?")
            .setPositiveButton("Rimuovi") { _, _ ->
                utente1?.let { user ->
                    val updatedActivities = (user.favoriteActivities ?: listOf()).toMutableList()
                    updatedActivities.remove(attivita)
                    user.favoriteActivities = updatedActivities
                }

                // Aggiorna la UI
                setupAttivitaViews()

                android.widget.Toast.makeText(
                    requireContext(),
                    "Attività '$attivita' rimossa!",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    @SuppressLint("SetTextI18n")
    private fun updateUserData() {
        weightTextView.text = "${utente1?.peso ?: 0f} KG"
        heightTextView.text = "${utente1?.altezza ?: 0f} CM"
        ageTextView.text = "${utente1?.eta ?: 0} ANNI"
        calorieGiornaliereTextView.text = "${utente1?.calorieGiornaliere ?: 0} KCAL"
        usernameTextView.text = "${utente1?.username ?: ""}"
        emailTextView.text = "${utente1?.email ?: ""}"
        passwordTextView.text = "*".repeat(utente1?.password?.length ?: 0)
    }

    private fun showPhysicalDataDialog() {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10)
        }

        // Etichetta e campo peso
        val weightLabel = TextView(requireContext()).apply {
            text = "Peso (kg)"
            textSize = 16f
            setTextColor(resources.getColor(android.R.color.black, null))
            setPadding(0, 0, 0, 8)
        }
        layout.addView(weightLabel)

        val weightEditText = EditText(requireContext()).apply {
            setText(utente1?.peso?.toString() ?: "")
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        layout.addView(weightEditText)

        // Etichetta e campo altezza
        val heightLabel = TextView(requireContext()).apply {
            text = "Altezza (cm)"
            textSize = 16f
            setTextColor(resources.getColor(android.R.color.black, null))
            setPadding(0, 16, 0, 8)
        }
        layout.addView(heightLabel)

        val heightEditText = EditText(requireContext()).apply {
            setText(utente1?.altezza?.toString() ?: "")
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        layout.addView(heightEditText)

        // Etichetta e campo età
        val ageLabel = TextView(requireContext()).apply {
            text = "Età"
            textSize = 16f
            setTextColor(resources.getColor(android.R.color.black, null))
            setPadding(0, 16, 0, 8)
        }
        layout.addView(ageLabel)

        val ageEditText = EditText(requireContext()).apply {
            setText(utente1?.eta?.toString() ?: "")
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        layout.addView(ageEditText)

        // Etichetta e campo calorie
        val calorieLabel = TextView(requireContext()).apply {
            text = "Calorie giornaliere"
            textSize = 16f
            setTextColor(resources.getColor(android.R.color.black, null))
            setPadding(0, 16, 0, 8)
        }
        layout.addView(calorieLabel)

        val calorieEditText = EditText(requireContext()).apply {
            setText(utente1?.calorieGiornaliere?.toString() ?: "")
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        layout.addView(calorieEditText)

        AlertDialog.Builder(requireContext())
            .setTitle("Modifica Dati Fisici")
            .setView(layout)
            .setPositiveButton("Salva") { _, _ ->
                // Salva i dati modificati
                try {
                    val newWeight = weightEditText.text.toString().toFloatOrNull()
                    val newHeight = heightEditText.text.toString().toFloatOrNull()
                    val newAge = ageEditText.text.toString().toIntOrNull()
                    val newCalories = calorieEditText.text.toString().toIntOrNull()

                    utente1?.let { user ->
                        newWeight?.let { user.peso = it }
                        newHeight?.let { user.altezza = it }
                        newAge?.let { user.eta = it }
                        newCalories?.let { user.calorieGiornaliere = it }
                    }

                    // Aggiorna la UI
                    updateUserData()

                } catch (e: Exception) {
                    // Gestisci errori di conversione
                    android.widget.Toast.makeText(requireContext(), "Errore nei dati inseriti", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun showAccountDataDialog() {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10)
        }

        // Etichetta e campo username
        val usernameLabel = TextView(requireContext()).apply {
            text = "Username"
            textSize = 16f
            setTextColor(resources.getColor(android.R.color.black, null))
            setPadding(0, 0, 0, 8)
        }
        layout.addView(usernameLabel)

        val usernameEditText = EditText(requireContext()).apply {
            setText(utente1?.username ?: "")
        }
        layout.addView(usernameEditText)

        // Etichetta e campo email
        val emailLabel = TextView(requireContext()).apply {
            text = "Email"
            textSize = 16f
            setTextColor(resources.getColor(android.R.color.black, null))
            setPadding(0, 16, 0, 8)
        }
        layout.addView(emailLabel)

        val emailEditText = EditText(requireContext()).apply {
            setText(utente1?.email ?: "")
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        }
        layout.addView(emailEditText)

        // Etichetta e campo password
        val passwordLabel = TextView(requireContext()).apply {
            text = "Nuova Password"
            textSize = 16f
            setTextColor(resources.getColor(android.R.color.black, null))
            setPadding(0, 16, 0, 8)
        }
        layout.addView(passwordLabel)

        val passwordEditText = EditText(requireContext()).apply {
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        layout.addView(passwordEditText)

        val confirmPasswordLabel = TextView(requireContext()).apply {
            text = "Conferma Password"
            textSize = 16f
            setTextColor(resources.getColor(android.R.color.black, null))
            setPadding(0, 16, 0, 8)
        }
        layout.addView(confirmPasswordLabel)

        val confirmPasswordEditText = EditText(requireContext()).apply {
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        layout.addView(confirmPasswordEditText)


        AlertDialog.Builder(requireContext())
            .setTitle("Modifica Dati Account")
            .setView(layout)
            .setPositiveButton("Salva") { _, _ ->
                val newUsername = usernameEditText.text.toString().trim()
                val newEmail = emailEditText.text.toString().trim()
                val newPassword = passwordEditText.text.toString().trim()
                val confirmPassword = confirmPasswordEditText.text.toString().trim()

                if (newPassword.isNotEmpty() && newPassword != confirmPassword) {
                    android.widget.Toast.makeText(
                        requireContext(),
                        "Le password non coincidono",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                utente1?.let { user ->
                    if (newUsername.isNotEmpty()) user.username = newUsername
                    if (newEmail.isNotEmpty()) user.email = newEmail
                    if (newPassword.isNotEmpty()) user.password = newPassword
                }

                // Aggiorna la UI
                updateUserData()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    // Mostra bordo attorno al genere selezionato
    private fun displayGender(genere: String) {

        when (genere) {
            "Uomo" -> genderTextView.text = "Uomo"
            "Donna" -> genderTextView.text = "Donna"
            "Altro" -> genderTextView.text = "Non specificato"
        }
    }

    private fun showPassword(){
        if (passwordTextView.text == "*".repeat(utente1?.password?.length ?: 0)) {
            passwordTextView.text = utente1?.password
            showBtn.setImageResource(R.drawable.ic_mostra)
        } else {
            passwordTextView.text = "*".repeat(utente1?.password?.length ?: 0)
            showBtn.setImageResource(R.drawable.ic_nascondi)
        }
    }


}
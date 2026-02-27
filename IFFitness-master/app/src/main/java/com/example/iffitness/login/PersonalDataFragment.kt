package com.example.iffitness.login

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.iffitness.R
import java.util.Calendar

class PersonalDataFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.login_fragment_personal_data, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        var selectedGender: String? = null
        val etHeight = view.findViewById<EditText>(R.id.etAltezza)
        val etWeight = view.findViewById<EditText>(R.id.etPeso)
        val datePickerLayout = view.findViewById<LinearLayout>(R.id.datePicker)
        val dateTextView = view.findViewById<TextView>(R.id.tvDatePicker)
        val btnCancel = view.findViewById<Button>(R.id.btnAnnulla)
        val btnConfirm = view.findViewById<Button>(R.id.btnConferma)

        val decHeight = view.findViewById<ImageView>(R.id.decAltezza)
        val incHeight = view.findViewById<ImageView>(R.id.incAltezza)
        val decWeight = view.findViewById<ImageView>(R.id.decPeso)
        val incWeight = view.findViewById<ImageView>(R.id.incPeso)

        decHeight.setOnClickListener {
            val currentHeight = etHeight.text.toString().toFloatOrNull() ?: 0f

            if(currentHeight > 0) {
                etHeight.setText((currentHeight - 1).toString())
            }
        }
        incHeight.setOnClickListener {
            val currentHeight = etHeight.text.toString().toFloatOrNull() ?: 0f
            etHeight.setText((currentHeight + 1).toString())
        }
        decWeight.setOnClickListener {
            val currentWeight = etWeight.text.toString().toFloatOrNull() ?: 0f

            if(currentWeight > 0) {
                etWeight.setText((currentWeight - 1).toString())
            }
        }
        incWeight.setOnClickListener {
            val currentWeight = etWeight.text.toString().toFloatOrNull() ?: 0f
            etWeight.setText((currentWeight + 1).toString())
        }

        datePickerLayout.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                requireContext(),
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedDate = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear)
                    dateTextView.text = selectedDate
                },
                year,
                month,
                day
            )
            datePickerDialog.show()
        }

        val activityButtons = listOf(
            view.findViewById<ImageView>(R.id.uomo) to "Uomo",
            view.findViewById<ImageView>(R.id.donna) to "Donna",
            view.findViewById<ImageView>(R.id.altro) to "Altro"
        )

        activityButtons.forEach { (button, gender) ->
            button.setOnClickListener {
                selectedGender = gender
                activityButtons.forEach { (otherButton, _) ->
                    otherButton.setBackgroundResource(R.drawable.bg_disciplina_non_selezionata)
                }
                button.setBackgroundResource(R.drawable.bg_disciplina_selezionata)
            }
        }

        btnConfirm.setOnClickListener {
            val height = etHeight.text.toString().toFloatOrNull()
            val weight = etWeight.text.toString().toFloatOrNull()
            val dataNascita = dateTextView.text.toString()

            if (selectedGender != null && height != null && weight != null && dataNascita != null) {
                (requireActivity() as RegisterActivity).user
                    ?.setPersonalData(selectedGender!!, height, weight, dataNascita)

                (requireActivity() as RegisterActivity)
                    .replaceFragment(FavoriteActivitiesFragment())
            } else {
                Toast.makeText(requireContext(), "Compila tutti i campi",
                    Toast.LENGTH_SHORT).show()
            }
        }

        btnCancel.setOnClickListener {
            (requireActivity() as RegisterActivity)
                .replaceFragment(RegisterFragment())
        }
    }
}
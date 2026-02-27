package com.example.iffitness.discipline

import android.content.Context
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.SportManager
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.FragmentActivity
import com.example.iffitness.newPost.PhotoUpload
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import kotlin.collections.remove
import android.widget.AdapterView
import kotlin.collections.get
import kotlin.text.get

class ActivitiesAdapter(
    private val context: Context,
    private var activities: List<Activity>,
    private val sport: String
) : RecyclerView.Adapter<ActivitiesAdapter.ActivityViewHolder>() {

    class ActivityViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val activityTitle: TextView = view.findViewById(R.id.activityTitle)
        val activityDate: TextView = view.findViewById(R.id.activityDate)
        val activityType: TextView = view.findViewById(R.id.activityType)
        val metricsContainer: LinearLayout = view.findViewById(R.id.metricsContainer)
        val percorso: ImageView = view.findViewById(R.id.percorso)
        val routeDescription: TextView = view.findViewById(R.id.routeDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActivityViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.discipline_item_activity, parent, false)
        return ActivityViewHolder(view)
    }


    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
        val activity = activities[position]

        holder.activityTitle.text = activity.title
        holder.activityDate.text = activity.date
        holder.activityType.text = activity.activity


        if(activity.routeDescription?.isEmpty() == true || activity.routeDescription == null) {
            holder.routeDescription.visibility = View.GONE
        } else {
            holder.routeDescription.visibility = View.VISIBLE
            holder.routeDescription.text = activity.routeDescription
        }

        holder.metricsContainer.removeAllViews()
        for ((metricName, metricValue) in activity.metrics) {
            val metricView = LayoutInflater.from(context)
                .inflate(R.layout.discipline_item_metrica, holder.metricsContainer, false)
            val metricNameTextView = metricView.findViewById<TextView>(R.id.metric)
            metricNameTextView.text = "${metricValue} ${metricName}"
            holder.metricsContainer.addView(metricView)
        }

        holder.itemView.setOnClickListener {
            showActionDialog(activity)
        }

        if (activity.percorso != null) {
            val scaledBitmap = Bitmap.createScaledBitmap(activity.percorso!!, 120, 120, true)
            holder.percorso.setImageBitmap(scaledBitmap)

            // Listener per il clic sull'immagine
            holder.percorso.setOnClickListener {
                val dialogView = FrameLayout(context)
                val displayMetrics = context.resources.displayMetrics
                val dialogWidth = (displayMetrics.widthPixels * 0.9).toInt()
                val reouteWidth = (displayMetrics.widthPixels * 0.85).toInt()

                val dialogImage = ImageView(context).apply {
                    setImageBitmap(activity.percorso) // Usa la bitmap originale
                    layoutParams = FrameLayout.LayoutParams(reouteWidth, reouteWidth).apply {
                        gravity = Gravity.CENTER
                    }
                }

                // Rimuovi il genitore precedente se esiste
                dialogView.parent?.let { (it as ViewGroup).removeView(dialogView) }

                dialogView.layoutParams = FrameLayout.LayoutParams(dialogWidth, dialogWidth)
                dialogView.addView(dialogImage)

                AlertDialog.Builder(context)
                    .setView(dialogView)
                    .create()
                    .show()
            }
        } else {
            holder.percorso.setImageDrawable(null)
        }
    }
    override fun getItemCount(): Int = activities.size

    fun updateData(newActivities: List<Activity>) {
        activities = newActivities
        notifyDataSetChanged()
    }

    private fun showActionDialog(activity: Activity) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.discipline_dialog_actions, null)

        val editOption = dialogView.findViewById<LinearLayout>(R.id.edit)
        val shareOption = dialogView.findViewById<LinearLayout>(R.id.share)
        val deleteOption = dialogView.findViewById<LinearLayout>(R.id.delete)

        val alertDialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()

        editOption.setOnClickListener {
            alertDialog.dismiss()

            val dialogView = LayoutInflater.from(context).inflate(R.layout.discipline_dialog_add_activity, null)

            val titleInput = dialogView.findViewById<EditText>(R.id.TitleInput)
            val activitySpinner = dialogView.findViewById<Spinner>(R.id.ActivitySpinner)
            val dateText = dialogView.findViewById<TextView>(R.id.dateText)
            val routePicker = dialogView.findViewById<LinearLayout>(R.id.routePicker)
            val routeDescription = dialogView.findViewById<TextView>(R.id.routeDescription)
            val metricsContainer = dialogView.findViewById<LinearLayout>(R.id.metricsContainer)
            val routePickerTitle = dialogView.findViewById<TextView>(R.id.routePickerTitle)

            // Precompila i campi con i valori attuali
            titleInput.setText(activity.title)
            routeDescription.text = activity.routeDescription
            dateText.text = activity.date

            // Popola lo spinner delle attività
            val activities = SportManager.sports[activity.sport]?.activities ?: emptyList()
            val activityAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, activities)
            activityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            activitySpinner.adapter = activityAdapter
            activitySpinner.setSelection(activities.indexOf(activity.activity))

            // Gestisci la visibilità del routePicker
            activitySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                    val selectedActivity = activitySpinner.selectedItem as? String
                    val canHaveRoute = SportManager.sports[activity.sport]?.route?.get(selectedActivity) ?: false
                    routePicker.visibility = if (canHaveRoute) View.VISIBLE else View.GONE
                    routePickerTitle.visibility = if (canHaveRoute) View.VISIBLE else View.GONE
                    metricsContainer.removeAllViews()
                    val metrics = SportManager.sports[sport]?.metrics?.get(selectedActivity) ?: emptyList()
                    for (metric in metrics) {
                        val metricLayout = LayoutInflater.from(context)
                            .inflate(R.layout.discipline_item_input_metrica, metricsContainer, false)
                        val metricName = metricLayout.findViewById<TextView>(R.id.metricName)
                        metricName.text = metric
                        metricsContainer.addView(metricLayout)
                    }
                }


                override fun onNothingSelected(parent: AdapterView<*>) {}
            }

            // Popola le metriche
            metricsContainer.removeAllViews()
            for ((metricName, metricValue) in activity.metrics) {
                val metricView = LayoutInflater.from(context)
                    .inflate(R.layout.discipline_item_metrica, metricsContainer, false)
                val metricNameTextView = metricView.findViewById<TextView>(R.id.metric)
                metricNameTextView.text = "${metricValue} ${metricName}"
                metricsContainer.addView(metricView)
            }

            // Mostra il dialog
            AlertDialog.Builder(context)
                .setView(dialogView)
                .setPositiveButton("Salva") { _, _ ->
                    // Aggiorna i valori dell'attività
                    activity.title = titleInput.text.toString()
                    activity.activity = activitySpinner.selectedItem as String
                    activity.routeDescription = routeDescription.text.toString()

                    // Aggiorna le metriche (se necessario)
                    // Logica per aggiornare le metriche

                    // Notifica l'aggiornamento
                    notifyDataSetChanged()
                    Toast.makeText(context, "Attività aggiornata!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Annulla", null)
                .create()
                .show()
        }

        deleteOption.setOnClickListener {
            alertDialog.dismiss()
            showDeleteConfirmationDialog(activity)
        }

        shareOption.setOnClickListener {
            alertDialog.dismiss()
            shareActivity(activity) // Condividi
        }

        alertDialog.show()
    }

    private fun showDeleteConfirmationDialog(activity: Activity) {
        AlertDialog.Builder(context)
            .setTitle("Vuoi davvero eliminare?")
            .setMessage("Questa azione non può essere annullata.")
            .setPositiveButton("Conferma") { _, _ ->
                deleteActivity(activity)
            }
            .setNegativeButton("Annulla", null)
            .create()
            .show()
    }

    private fun deleteActivity(activity: Activity) {
        try {
            val updatedActivities = activities.toMutableList()
            updatedActivities.remove(activity)
            updateData(updatedActivities)
            Toast.makeText(context, "Attività eliminata!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e("ActivitiesAdapter", "Errore durante l'eliminazione dell'attività", e)
            Toast.makeText(context, "Errore durante l'eliminazione", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareActivity(activity: Activity) {
        try {
            // Crea un Bundle con tutti i dati dell'attività
            val bundle = Bundle().apply {
                putString("title", activity.title)
                putString("sport", activity.sport)
                putString("activity", activity.activity)
                putString("date", activity.date)

                // Converti la mappa di metriche in stringa serializzata
                val metricsString = activity.metrics.entries.joinToString(";") { entry ->
                    "${entry.key}:${entry.value}"
                }
                putString("activity_metrics", metricsString)

                // Aggiungi i nomi di partenza e arrivo
                activity.startLocationName?.let {
                    putString("startLocationName", it)
                }
                activity.endLocationName?.let {
                    putString("endLocationName", it)
                }

                // Aggiungi le coordinate se disponibili
                activity.startCoordinates?.let {
                    putDouble("startLat", it.first)
                    putDouble("startLon", it.second)
                }
                activity.endCoordinates?.let {
                    putDouble("endLat", it.first)
                    putDouble("endLon", it.second)
                }

                // Aggiungi la descrizione del percorso se presente
                activity.routeDescription?.let {
                    putString("routeDescription", it)
                }
            }

            // Crea il fragment PhotoUpload con il bundle e la bitmap
            val fragment = PhotoUpload.newInstance(
                activity = activity,
                startLocationName = activity.startLocationName,
                endLocationName = activity.endLocationName,
                routeBitmap = activity.percorso
            )

            val transaction = (context as? FragmentActivity)?.supportFragmentManager?.beginTransaction()
            transaction?.replace(R.id.fragment_container, fragment)
            transaction?.addToBackStack(null)
            transaction?.commit()
        } catch (e: Exception) {
            Log.e("ActivitiesAdapter", "Error sharing activity", e)
            Toast.makeText(context, "Errore nel condividere l'attività", Toast.LENGTH_SHORT).show()
        }
    }

}
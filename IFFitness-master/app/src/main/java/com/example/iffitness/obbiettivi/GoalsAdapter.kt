package com.example.iffitness.obbiettivi

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.SportManager
import com.example.iffitness.UserManager
import com.example.iffitness.discipline.Chart

class GoalsAdapter(
    private val context: Context,
    private var goals: MutableList<Goal>
) : RecyclerView.Adapter<GoalsAdapter.GoalViewHolder>() {

    class GoalViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.goalTitle)
        val activity: TextView = view.findViewById(R.id.goalActivity) // Nuovo campo
        val timeframe: TextView = view.findViewById(R.id.goalTimeframe)
        val progress: TextView = view.findViewById(R.id.goalProgress)
        val percentageProgress: TextView = view.findViewById(R.id.goalProgressPercentage)
        val circularProgress: ProgressBar = view.findViewById(R.id.circularProgressBar) // Campo per la progressione circolare
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.goals_item_goal, parent, false)
        return GoalViewHolder(view)
    }

    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        val goal = goals[position]
        holder.title.text = goal.title
        holder.activity.text = goal.activity // Imposta l'attività
        holder.timeframe.text = "${goal.timeStart} - ${goal.timeLimit}"
        holder.progress.text = "${goal.progress}/${goal.goal} ${goal.metrica}"
        holder.percentageProgress.text = "${goal.progressPercentage().toInt()}%"
        holder.circularProgress.progress = goal.progressPercentage().toInt() // Imposta la progressione circolare

        holder.itemView.setOnClickListener {
            showActionDialog(goal)
        }
    }

    private fun showActionDialog(goal: Goal) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.goals_dialog_actions, null)

        val editOption = dialogView.findViewById<LinearLayout>(R.id.edit)
        val deleteOption = dialogView.findViewById<LinearLayout>(R.id.delete)

        val alertDialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()

        editOption.setOnClickListener {
            alertDialog.dismiss()
            showEditDialog(goal)
        }

        deleteOption.setOnClickListener {
            alertDialog.dismiss()
            showDeleteConfirmationDialog(goal)
        }

        alertDialog.show()
    }

    private fun showEditDialog(goal: Goal) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.goals_dialog_add_goal, null)

        val titleInput = dialogView.findViewById<EditText>(R.id.goalTitleInput)
        val sportSpinner = dialogView.findViewById<Spinner>(R.id.goalSportSpinner)
        val sportTitle = dialogView.findViewById<TextView>(R.id.goalSportTitle)
        val activitySpinner = dialogView.findViewById<Spinner>(R.id.goalActivitySpinner)
        val targetInput = dialogView.findViewById<EditText>(R.id.goalTargetInput)
        val metricSpinner = dialogView.findViewById<Spinner>(R.id.goalMetricSpinner)

        sportSpinner.visibility = View.GONE
        sportTitle.visibility = View.GONE

        // Precompila i campi con i dati dell'obiettivo
        titleInput.setText(goal.title)
        targetInput.setText(goal.goal.toString())

        // Configura gli spinner
        val activities = SportManager.sports[goal.sport]?.activities ?: emptyList()
        val activityAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, activities)
        activityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activitySpinner.adapter = activityAdapter
        activitySpinner.setSelection(activities.indexOf(goal.activity))
        activitySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedActivity = activitySpinner.selectedItem as String
                val metrics = SportManager.sports[goal.sport]?.metrics?.get(selectedActivity) ?: emptyList()
                val metricAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, metrics)
                metricAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                metricSpinner.adapter = metricAdapter
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        val metrics = SportManager.sports[goal.sport]?.metrics?.get(goal.activity) ?: emptyList()
        val metricAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, metrics)
        metricAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        metricSpinner.adapter = metricAdapter
        metricSpinner.setSelection(metrics.indexOf(goal.metrica))

        // Mostra il dialogo
        AlertDialog.Builder(context)
            .setTitle("Modifica Obiettivo")
            .setView(dialogView)
            .setPositiveButton("Salva") { _, _ ->
                val updatedTitle = titleInput.text.toString()
                val updatedSport = sportSpinner.selectedItem as String
                val updatedActivity = activitySpinner.selectedItem as String
                val updatedTarget = targetInput.text.toString().toFloatOrNull() ?: 0f
                val updatedMetric = metricSpinner.selectedItem as String

                if (updatedTitle.isNotEmpty() && updatedTarget > 0) {
                    goal.title = updatedTitle
                    goal.sport = updatedSport
                    goal.activity = updatedActivity
                    goal.goal = updatedTarget
                    goal.metrica = updatedMetric

                    notifyDataSetChanged()
                    Toast.makeText(context, "Obiettivo modificato con successo!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Compila tutti i campi correttamente!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annulla", null)
            .create()
            .show()
    }

    private fun showDeleteConfirmationDialog(goal: Goal) {
        AlertDialog.Builder(context)
            .setTitle("Conferma Eliminazione")
            .setMessage("Sei sicuro di voler eliminare l'obiettivo \"${goal.title}\"?")
            .setPositiveButton("Elimina") { _, _ ->
                goals.remove(goal)
                UserManager.currentUser?.goals?.remove(goal)
                notifyDataSetChanged()
                Toast.makeText(context, "Obiettivo eliminato con successo!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Annulla", null)
            .create()
            .show()
    }

    override fun getItemCount(): Int = goals.size

    fun updateData(newGoals: MutableList<Goal>) {
        goals = newGoals
        notifyDataSetChanged()
    }
}
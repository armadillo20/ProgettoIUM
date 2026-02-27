package com.example.iffitness.obbiettivi

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.SportManager
import com.example.iffitness.UserManager

class GoalsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.goals_fragment_goals, container, false)

        val recyclerViewSports = view.findViewById<RecyclerView>(R.id.recyclerViewSports)
        val addGoalButton = view.findViewById<View>(R.id.AddGoal)

        val currentUser = UserManager.currentUser
        val goalsBySport = currentUser?.goals?.groupBy { it.sport } ?: emptyMap()
        val sports = goalsBySport.keys.toList()

        val adapter = SportsAdapter(requireContext(), goalsBySport.toMutableMap(), sports.toMutableList())
        recyclerViewSports.adapter = adapter
        recyclerViewSports.layoutManager = LinearLayoutManager(requireContext())

        addGoalButton.setOnClickListener {
            showAddGoalDialog(adapter, currentUser)
        }

        return view
    }

    private fun populateSpinners(
        sportSpinner: Spinner,
        activitySpinner: Spinner,
        metricSpinner: Spinner,
        sports: List<String>
    ) {
        val sportAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, sports)
        sportAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        sportSpinner.adapter = sportAdapter

        sportSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedSport = sports[position]
                val activities = SportManager.sports[selectedSport]?.activities ?: emptyList()
                val activityAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, activities)
                activityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                activitySpinner.adapter = activityAdapter
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        activitySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedSport = sportSpinner.selectedItem as? String
                val selectedActivity = activitySpinner.selectedItem as? String
                val metrics = SportManager.sports[selectedSport]?.metrics?.get(selectedActivity) ?: emptyList()
                val metricAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, metrics)
                metricAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                metricSpinner.adapter = metricAdapter
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun showAddGoalDialog(adapter: SportsAdapter, currentUser: UserManager.User?) {
        val dialogView =
            LayoutInflater.from(requireContext()).inflate(R.layout.goals_dialog_add_goal, null)

        val titleInput = dialogView.findViewById<EditText>(R.id.goalTitleInput)
        val targetInput = dialogView.findViewById<EditText>(R.id.goalTargetInput)
        val sportSpinner = dialogView.findViewById<Spinner>(R.id.goalSportSpinner)
        val activitySpinner = dialogView.findViewById<Spinner>(R.id.goalActivitySpinner)
        val metricSpinner = dialogView.findViewById<Spinner>(R.id.goalMetricSpinner)

        populateSpinners(sportSpinner, activitySpinner, metricSpinner, SportManager.sports.keys.toList())

        AlertDialog.Builder(requireContext())
            .setTitle("Aggiungi un obbiettivo")
            .setView(dialogView)
            .setPositiveButton("Aggiungi") { _, _ ->
                val title = titleInput.text.toString()
                val target = targetInput.text.toString().toFloatOrNull()
                val selectedSport = sportSpinner.selectedItem as? String
                val selectedActivity = activitySpinner.selectedItem as? String
                val selectedMetric = metricSpinner.selectedItem as? String

                if (title.isNotEmpty() && target != null && selectedSport != null && selectedActivity != null && selectedMetric != null) {
                    val newGoal = Goal(title, target, selectedSport, selectedActivity, selectedMetric)
                    currentUser?.goals?.add(newGoal)

                    val updatedGoalsBySport = currentUser?.goals?.groupBy { it.sport } ?: emptyMap()
                    val updatedSports = updatedGoalsBySport.keys.toList()

                    adapter.updateData(updatedGoalsBySport.toMutableMap(), updatedSports.toMutableList())
                    adapter.notifyDataSetChanged()

                    Toast.makeText(requireContext(), "Obiettivo aggiunto!", Toast.LENGTH_SHORT)
                        .show()
                } else {
                    Toast.makeText(requireContext(), "Compila tutti i campi!", Toast.LENGTH_SHORT)
                        .show()
                }
            }
            .setNegativeButton("Annulla", null)
            .create()
            .show()
    }
}
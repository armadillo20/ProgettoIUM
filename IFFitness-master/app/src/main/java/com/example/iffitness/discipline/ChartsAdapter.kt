package com.example.iffitness.discipline

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import kotlin.collections.get
import androidx.appcompat.app.AlertDialog
import com.example.iffitness.SportManager
import com.example.iffitness.UserManager

class ChartsAdapter(
    private val context: Context,
    private var charts: List<Chart>
) : RecyclerView.Adapter<ChartsAdapter.ChartViewHolder>() {

    class ChartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val chartTitle: TextView = view.findViewById(R.id.chartTitle)
        val chartActivity: TextView = view.findViewById(R.id.chartActivity)
        val chartMetric: TextView = view.findViewById(R.id.chartMetric)
        val chartType: TextView = view.findViewById(R.id.chartType)
        val chartImage: ImageView = view.findViewById(R.id.chart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChartViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.discipline_item_chart, parent, false)
        return ChartViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChartViewHolder, position: Int) {
        val chart = charts[position]

        holder.chartTitle.text = chart.title
        holder.chartActivity.text = chart.activity
        holder.chartMetric.text = chart.metrica
        holder.chartType.text = "${chart.type} chart"

        chart.chart?.let { mpChart ->
            mpChart.layout(0, 0, 500, 500)
            val bitmap = Bitmap.createBitmap(500, 500, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            mpChart.draw(canvas)
            holder.chartImage.setImageBitmap(bitmap)

            holder.itemView.setOnClickListener {
                showActionDialog(chart)
            }
        } ?: run {
            holder.chartImage.setImageResource(R.drawable.ic_attivita)
        }
    }

    private fun showActionDialog(chart: Chart) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.goals_dialog_actions, null)

        val editOption = dialogView.findViewById<LinearLayout>(R.id.edit)
        val deleteOption = dialogView.findViewById<LinearLayout>(R.id.delete)

        val alertDialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()

        editOption.setOnClickListener {
            alertDialog.dismiss()
            showEditDialog(chart)
        }

        deleteOption.setOnClickListener {
            alertDialog.dismiss()
            showDeleteConfirmationDialog(chart)
        }

        alertDialog.show()
    }

    private fun showEditDialog(chart: Chart) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.discipline_dialog_add_chart, null)

        val titleInput = dialogView.findViewById<EditText>(R.id.TitleInput)
        val typeSpinner = dialogView.findViewById<Spinner>(R.id.TypeSpinner)
        val activitySpinner = dialogView.findViewById<Spinner>(R.id.ActivitySpinner)
        val metricSpinner = dialogView.findViewById<Spinner>(R.id.MetricSpinner)

        titleInput.setText(chart.title)

        val types = listOf("line", "bar", "pie") // Tipi di grafico
        val typeAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, types)
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        typeSpinner.adapter = typeAdapter
        typeSpinner.setSelection(types.indexOf(chart.type))

        val activities = SportManager.sports[chart.sport]?.activities ?: emptyList()
        val activityAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, activities)
        activityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activitySpinner.adapter = activityAdapter
        activitySpinner.setSelection(activities.indexOf(chart.activity))
        activitySpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedActivity = activitySpinner.selectedItem as String
                val metrics = SportManager.sports[chart.sport]?.metrics?.get(selectedActivity) ?: emptyList()
                val metricAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, metrics)
                metricAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                metricSpinner.adapter = metricAdapter
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>) {}
        }

        val metrics = SportManager.sports[chart.sport]?.metrics?.get(chart.activity) ?: emptyList()
        val metricAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, metrics)
        metricAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        metricSpinner.adapter = metricAdapter
        metricSpinner.setSelection(metrics.indexOf(chart.metrica))

        AlertDialog.Builder(context)
            .setView(dialogView)
            .setPositiveButton("Salva") { _, _ ->
                val newType = typeSpinner.selectedItem as String
                val newActivity = activitySpinner.selectedItem as String
                val newMetric = metricSpinner.selectedItem as String

                // Controlla se il tipo, l'attività o la metrica sono cambiati
                if (chart.type != newType || chart.activity != newActivity || chart.metrica != newMetric) {
                    chart.type = newType
                    chart.activity = newActivity
                    chart.metrica = newMetric

                    // Rigenera il grafico usando la logica esistente
                    val activities = UserManager.currentUser?.activities ?: emptyList()
                    SportDetailsFragment().generateChart(context, chart, activities)
                }

                chart.title = titleInput.text.toString()
                notifyDataSetChanged()
                Toast.makeText(context, "Grafico aggiornato!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Annulla", null)
            .create()
            .show()
    }

    private fun showDeleteConfirmationDialog(chart: Chart) {
        AlertDialog.Builder(context)
            .setTitle("Vuoi davvero eliminare?")
            .setMessage("Questa azione non può essere annullata.")
            .setPositiveButton("Conferma") { _, _ ->
                deleteChart(chart)
            }
            .setNegativeButton("Annulla", null)
            .create()
            .show()
    }

    private fun deleteChart(chart: Chart) {
        try {
            val updatedCharts = charts.toMutableList()
            updatedCharts.remove(chart)
            UserManager.currentUser?.charts?.remove(chart)
            updateData(updatedCharts)
            Toast.makeText(context, "Grafico eliminato!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e("ChartsAdapter", "Errore durante l'eliminazione del grafico", e)
            Toast.makeText(context, "Errore durante l'eliminazione", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount(): Int = charts.size

    fun updateData(newCharts: List<Chart>) {
        charts = newCharts
        notifyDataSetChanged()
    }
}
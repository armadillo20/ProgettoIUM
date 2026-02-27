package com.example.iffitness.discipline

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Context
import android.widget.*
import com.example.iffitness.SportManager
import com.example.iffitness.UserManager
import com.example.iffitness.newPost.RouteSelectionFragment
import java.util.Calendar
import android.graphics.Bitmap

import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.utils.ColorTemplate
import android.graphics.BitmapFactory
import com.example.iffitness.social.LocationTracker
import com.example.iffitness.social.Post
import com.example.iffitness.social.RoutePoint
import kotlin.text.get

class SportDetailsFragment : Fragment() {

    private lateinit var activitiesContainer: View
    private lateinit var chartsContainer: View
    private lateinit var recyclerViewActivities: RecyclerView
    private lateinit var recyclerViewCharts: RecyclerView
    private lateinit var activitiesAdapter: ActivitiesAdapter
    private lateinit var chartsAdapter: ChartsAdapter
    private lateinit var addActivityButton: View
    private lateinit var addChartButton: View
    private var post: Post? = null
    private var locationTracker: LocationTracker? = null
    private var currentLocationPoint: RoutePoint? = null

    private var sport: String = ""
    private var activities: List<Activity> = emptyList()
    private var charts: List<Chart> = emptyList()
    private var selectedRouteBitmap: Bitmap? = null
    private var startingPoint: String? = null
    private var endingPoint: String? = null
    private var routeDescription: String? = ""


    private val routePoints = mutableListOf<RoutePoint>()

    companion object {
        fun newInstance(
            sport: String,
            activities: List<Activity>,
            charts: List<Chart>
        ): SportDetailsFragment {
            val fragment = SportDetailsFragment()
            fragment.sport = sport
            fragment.activities = activities
            fragment.charts = charts
            return fragment
        }
    }

    private fun showAddActivityDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.discipline_dialog_add_activity, null)

        val titleInput = dialogView.findViewById<EditText>(R.id.TitleInput)
        val activitySpinner = dialogView.findViewById<Spinner>(R.id.ActivitySpinner)
        val datePickerLayout = dialogView.findViewById<LinearLayout>(R.id.datePicker)
        val routePicker = dialogView.findViewById<LinearLayout>(R.id.routePicker)
        val dateTextView = datePickerLayout.getChildAt(0) as TextView
        val metricsContainer = dialogView.findViewById<LinearLayout>(R.id.metricsContainer)
        val routePickerTitle = dialogView.findViewById<TextView>(R.id.routePickerTitle)

        populateActivitySpinner(activitySpinner, metricsContainer)

        activitySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedActivity = activitySpinner.selectedItem as? String
                val canHaveRoute = SportManager.sports[sport]?.route?.get(selectedActivity) ?: false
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

        var dialog: AlertDialog? = null

        routePicker.setOnClickListener {
            dialog?.dismiss()
            val routeSelectionFragment = RouteSelectionFragment()
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, routeSelectionFragment)
                .addToBackStack(null)
                .commit()

            parentFragmentManager.setFragmentResultListener("routeBitmapResult", this) { _, result ->
                val byteArray = result.getByteArray("routeBitmap")
                routeDescription = result.getString("routeDescription")
                startingPoint = result.getString("startPoint")
                endingPoint = result.getString("endPoint")

                if (byteArray != null) {
                    selectedRouteBitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
                    val routeTextView = dialogView.findViewById<TextView>(R.id.routeDescription)
                    routeTextView.text = routeDescription
                    Toast.makeText(requireContext(), "Percorso salvato correttamente!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Errore nel salvataggio del percorso", Toast.LENGTH_SHORT).show()
                }
                dialog?.show()
            }
        }

        dialog = AlertDialog.Builder(requireContext())
            .setTitle("Aggiungi un'attività")
            .setView(dialogView)
            .setPositiveButton("Aggiungi") { _, _ ->
                val title = titleInput.text.toString()
                val selectedActivity = activitySpinner.selectedItem as? String
                val selectedDate = dateTextView.text.toString()

                val metrics = mutableMapOf<String, Float>()
                for (i in 0 until metricsContainer.childCount) {
                    val metricView = metricsContainer.getChildAt(i) as LinearLayout
                    val metricName = metricView.findViewById<TextView>(R.id.metricName).text.toString()
                    val metricValue = metricView.findViewById<EditText>(R.id.metricValue).text.toString().toFloatOrNull() ?: 0f
                    metrics[metricName] = metricValue
                }

                if (title.isNotEmpty() && selectedActivity != null && selectedDate.isNotEmpty()) {
                    val newActivity = Activity(
                        title = title,
                        sport = sport,
                        activity = selectedActivity,
                        metrics = metrics,
                        date = selectedDate,
                        percorso = selectedRouteBitmap,
                        routeDescription = routeDescription,
                        startLocationName = startingPoint,
                        endLocationName = endingPoint
                    )
                    UserManager.currentUser?.activities?.add(newActivity)
                    activitiesAdapter.updateData(UserManager.currentUser?.activities?.filter { it.sport == sport } ?: emptyList())
                    Toast.makeText(requireContext(), "Attività aggiunta con successo!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Compila tutti i campi!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annulla", null)
            .create()

        dialog.show()
    }

    private fun populateActivitySpinner(activitySpinner: Spinner, metricsContainer: LinearLayout) {
        val activities = SportManager.sports[sport]?.activities ?: emptyList()
        val activityAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, activities)
        activityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activitySpinner.adapter = activityAdapter

        activitySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedActivity = activitySpinner.selectedItem as? String
                metricsContainer.removeAllViews()
                val metrics = SportManager.sports[sport]?.metrics?.get(selectedActivity) ?: emptyList()
                for (metric in metrics) {
                    val metricLayout = LayoutInflater.from(requireContext())
                        .inflate(R.layout.discipline_item_input_metrica, metricsContainer, false)
                    val metricName = metricLayout.findViewById<TextView>(R.id.metricName)
                    metricName.text = metric
                    metricsContainer.addView(metricLayout)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun showAddChartDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.discipline_dialog_add_chart, null)

        val titleInput = dialogView.findViewById<EditText>(R.id.TitleInput)
        val typeSpinner = dialogView.findViewById<Spinner>(R.id.TypeSpinner)
        val activitySpinner = dialogView.findViewById<Spinner>(R.id.ActivitySpinner)
        val metricSpinner = dialogView.findViewById<Spinner>(R.id.MetricSpinner)

        populateSpinners(activitySpinner, metricSpinner)

        val chartTypes = listOf("line", "bar", "pie")
        val typeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, chartTypes)
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        typeSpinner.adapter = typeAdapter

        AlertDialog.Builder(requireContext())
            .setTitle("Aggiungi un grafico")
            .setView(dialogView)
            .setPositiveButton("Aggiungi") { _, _ ->
                val title = titleInput.text.toString()
                val selectedType = typeSpinner.selectedItem as? String
                val selectedActivity = activitySpinner.selectedItem as? String
                val selectedMetric = metricSpinner.selectedItem as? String

                if (title.isNotEmpty() && selectedType != null && selectedActivity != null && selectedMetric != null) {
                    val newChart = Chart(title, sport, selectedActivity, selectedMetric, selectedType)
                    generateChart(requireContext(), newChart, UserManager.currentUser?.activities ?: emptyList())
                    UserManager.currentUser?.charts?.add(newChart)

                    val updatedCharts = UserManager.currentUser?.charts?.filter { it.sport == sport } ?: emptyList()
                    chartsAdapter.updateData(updatedCharts)
                    Toast.makeText(requireContext(), "Grafico aggiunto!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Compila tutti i campi!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annulla", null)
            .create()
            .show()
    }

    private fun populateSpinners(activitySpinner: Spinner, metricSpinner: Spinner) {
        val activities = SportManager.sports[sport]?.activities ?: emptyList()
        val activityAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, activities)
        activityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        activitySpinner.adapter = activityAdapter

        activitySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedActivity = activitySpinner.selectedItem as? String
                val metrics = SportManager.sports[sport]?.metrics?.get(selectedActivity) ?: emptyList()
                val metricAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, metrics)
                metricAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                metricSpinner.adapter = metricAdapter
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    fun generateChart(context: Context, chart: Chart, activities: List<Activity>) {
        val filteredActivities = activities.filter { it.activity == chart.activity }
        val data = filteredActivities.mapNotNull { it.metrics[chart.metrica] }

        when (chart.type) {
            "line" -> {
                val lineChart = LineChart(context)
                val sortedActivities = filteredActivities.sortedBy { it.date } // Ordina per data
                val entries = sortedActivities.mapIndexed { index, activity ->
                    Entry(index.toFloat(), activity.metrics[chart.metrica] ?: 0f)
                }
                val dataSet = LineDataSet(entries, chart.title)
                dataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()
                lineChart.data = LineData(dataSet)
                chart.chart = lineChart
            }
            "bar" -> {
                val barChart = BarChart(context)
                val sortedActivities = filteredActivities.sortedBy { it.date } // Ordina per data
                val entries = sortedActivities.mapIndexed { index, activity ->
                    BarEntry(index.toFloat(), activity.metrics[chart.metrica] ?: 0f)
                }
                val dataSet = BarDataSet(entries, chart.title)
                dataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()
                barChart.data = BarData(dataSet)
                chart.chart = barChart
            }
            "pie" -> {
                val pieChart = PieChart(context)
                val sortedActivities = filteredActivities.sortedBy { it.date } // Ordina per data
                val entries = sortedActivities.map { activity ->
                    PieEntry(activity.metrics[chart.metrica] ?: 0f, activity.title)
                }
                val dataSet = PieDataSet(entries, chart.title)
                dataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()
                pieChart.data = PieData(dataSet)
                chart.chart = pieChart
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.discipline_fragment_sport_details, container, false)

        val sportTitleTextView = view.findViewById<TextView>(R.id.SportTitle)
        val attivitaTextView = view.findViewById<TextView>(R.id.Attivita)
        val graficiTextView = view.findViewById<TextView>(R.id.Grafici)

        addActivityButton = view.findViewById(R.id.AddActivity)
        addActivityButton.setOnClickListener {
            showAddActivityDialog()
        }

        addChartButton = view.findViewById(R.id.AddChart)
        addChartButton.setOnClickListener {
            showAddChartDialog()
        }

        // Imposta il titolo dello sport
        sportTitleTextView.text = sport

        activitiesContainer = view.findViewById(R.id.ActivitiesContainer)
        chartsContainer = view.findViewById(R.id.ChartsContainer)

        recyclerViewActivities = view.findViewById(R.id.recyclerViewActivities)
        recyclerViewCharts = view.findViewById(R.id.recyclerViewCharts)

        // Configura gli adapter
        activitiesAdapter = ActivitiesAdapter(requireContext(), activities, sport)
        chartsAdapter = ChartsAdapter(requireContext(), charts)

        charts.forEach {
                chart ->
            generateChart(requireContext(), chart, activities) // Rigenera i grafici
        }

        recyclerViewActivities.adapter = activitiesAdapter
        recyclerViewActivities.layoutManager = LinearLayoutManager(requireContext())

        recyclerViewCharts.adapter = chartsAdapter
        recyclerViewCharts.layoutManager = LinearLayoutManager(requireContext())

        // Listener per il clic sulle TextView
        attivitaTextView.setOnClickListener {
            activitiesContainer.visibility = View.VISIBLE
            chartsContainer.visibility = View.GONE
            attivitaTextView.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_navbar_selected_view)
            graficiTextView.background = null
        }

        graficiTextView.setOnClickListener {
            activitiesContainer.visibility = View.GONE
            chartsContainer.visibility = View.VISIBLE
            graficiTextView.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_navbar_selected_view)
            attivitaTextView.background = null
        }
        return view
    }
}
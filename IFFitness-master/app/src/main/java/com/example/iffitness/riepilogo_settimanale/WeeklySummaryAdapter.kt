package com.example.iffitness.sfide

import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager
import com.example.iffitness.discipline.ChartsAdapter
import com.example.iffitness.obbiettivi.Goal
import com.example.iffitness.discipline.Chart
import kotlin.math.abs
import android.graphics.Canvas

class WeeklySummaryAdapter(
    private val sports: List<String>,
    private val goalsBySport: Map<String, List<Goal>>,
    private val disciplineCharts: List<Chart>
) : RecyclerView.Adapter<WeeklySummaryAdapter.SportViewHolder>() {

    class SportViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val sportName: TextView = view.findViewById(R.id.sportName)
        val goalsRecyclerView: RecyclerView = view.findViewById(R.id.goalsRecyclerView)
        val chartsRecyclerView: RecyclerView = view.findViewById(R.id.chartsRecyclerView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SportViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_weekly_summary, parent, false)
        return SportViewHolder(view)
    }

    override fun onBindViewHolder(holder: SportViewHolder, position: Int) {
        val sport = sports[position]
        holder.sportName.text = sport

        // GOALS
        val goals = goalsBySport[sport] ?: emptyList()
        holder.goalsRecyclerView.layoutManager = LinearLayoutManager(
            holder.itemView.context,
            LinearLayoutManager.HORIZONTAL,
            false
        )
        holder.goalsRecyclerView.adapter = object : RecyclerView.Adapter<GoalViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.weeekly_item_gols, parent, false)
                return GoalViewHolder(view)
            }
            override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
                val goal = goals[position]
                holder.title.text = goal.title
                holder.progressBar.progress = goal.progressPercentage().toInt()
                holder.percentage.text = "${goal.progressPercentage().toInt()}%"
                holder.statusIcon.setImageResource(
                    if (goal.progressPercentage() >= 100f)
                        R.drawable.check_green
                    else
                        R.drawable.red_cross
                )
            }
            override fun getItemCount(): Int = goals.size
        }

        val arrowLeft = holder.itemView.findViewById<ImageView>(R.id.arrowLeft)
        val arrowRight = holder.itemView.findViewById<ImageView>(R.id.arrowRight)

        fun updateGoalArrows() {
            val layoutManager = holder.goalsRecyclerView.layoutManager as LinearLayoutManager
            val first = layoutManager.findFirstVisibleItemPosition()
            val last = layoutManager.findLastVisibleItemPosition()
            val visibleCount = last - first + 1
            val total = goals.size
            if (visibleCount >= total) {
                arrowLeft?.visibility = View.INVISIBLE
                arrowRight?.visibility = View.INVISIBLE
            } else {
                arrowLeft?.visibility = if (first > 0) View.VISIBLE else View.INVISIBLE
                arrowRight?.visibility = if (last < total - 1) View.VISIBLE else View.INVISIBLE
            }
        }

        holder.goalsRecyclerView.isNestedScrollingEnabled = false
        var startX = 0f
        holder.goalsRecyclerView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.x
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val endX = event.x
                    val deltaX = endX - startX
                    val layoutManager = holder.goalsRecyclerView.layoutManager as LinearLayoutManager
                    val current = layoutManager.findFirstVisibleItemPosition()
                    if (abs(deltaX) > 80) {
                        if (deltaX > 0 && current > 0) {
                            holder.goalsRecyclerView.smoothScrollToPosition(current - 1)
                        } else if (deltaX < 0 && current < goals.size - 1) {
                            holder.goalsRecyclerView.smoothScrollToPosition(current + 1)
                        }
                    }
                    true
                }
                else -> false
            }
        }

        arrowLeft?.setOnClickListener {
            val layoutManager = holder.goalsRecyclerView.layoutManager as LinearLayoutManager
            val first = layoutManager.findFirstVisibleItemPosition()
            if (first > 0) {
                holder.goalsRecyclerView.smoothScrollToPosition(first - 1)
            }
        }
        arrowRight?.setOnClickListener {
            val layoutManager = holder.goalsRecyclerView.layoutManager as LinearLayoutManager
            val last = layoutManager.findLastVisibleItemPosition()
            if (last < goals.size - 1) {
                holder.goalsRecyclerView.smoothScrollToPosition(last + 1)
            }
        }

        holder.goalsRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                updateGoalArrows()
            }
        })
        holder.goalsRecyclerView.post { updateGoalArrows() }
        holder.goalsRecyclerView.viewTreeObserver.addOnGlobalLayoutListener {
            updateGoalArrows()
        }

        // CHARTS: unisci da UserManager e discipline, rimuovi duplicati con chiave testuale
        val userCharts = UserManager.currentUser?.charts?.filter { it.sport == sport } ?: emptyList()
        val disciplineChartsForSport = disciplineCharts.filter { it.sport == sport }
        val charts = (userCharts + disciplineChartsForSport)
            .distinctBy { "${it.title}_${it.sport}_${it.activity}_${it.metrica}_${it.type}" }

        val arrowChartsLeft = holder.itemView.findViewById<ImageView>(R.id.arrowChartsLeft)
        val arrowCharts = holder.itemView.findViewById<ImageView>(R.id.arrowCharts)

        holder.chartsRecyclerView.layoutManager = LinearLayoutManager(
            holder.itemView.context,
            LinearLayoutManager.HORIZONTAL,
            false
        )

        holder.chartsRecyclerView.adapter = object : RecyclerView.Adapter<WeeklyChartViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WeeklyChartViewHolder {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.weekly_item_chart, parent, false)
                return WeeklyChartViewHolder(view)
            }

            override fun onBindViewHolder(holder: WeeklyChartViewHolder, position: Int) {
                val chart = charts[position]
                holder.chartTitle.text = chart.title

                chart.chart?.let { mpChart ->
                    mpChart.layout(0, 0, 500, 500)
                    val bitmap = Bitmap.createBitmap(500, 500, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmap)
                    mpChart.draw(canvas) // Disegna il grafico sul canvas
                    holder.chartImage.setImageBitmap(bitmap) // Imposta il bitmap nell'ImageView
                }
            }

            override fun getItemCount(): Int = charts.size
        }

        fun updateChartsArrows() {
            val layoutManager = holder.chartsRecyclerView.layoutManager as LinearLayoutManager
            val first = layoutManager.findFirstVisibleItemPosition()
            val last = layoutManager.findLastVisibleItemPosition()
            val visibleCount = last - first + 1
            val total = charts.size
            if (visibleCount >= total) {
                arrowChartsLeft?.visibility = View.INVISIBLE
                arrowCharts?.visibility = View.INVISIBLE
            } else {
                arrowChartsLeft?.visibility = if (first > 0) View.VISIBLE else View.INVISIBLE
                arrowCharts?.visibility = if (last < total - 1) View.VISIBLE else View.INVISIBLE
            }
        }

        holder.chartsRecyclerView.isNestedScrollingEnabled = false
        var startXCharts = 0f
        holder.chartsRecyclerView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startXCharts = event.x
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val endX = event.x
                    val deltaX = endX - startXCharts
                    val layoutManager = holder.chartsRecyclerView.layoutManager as LinearLayoutManager
                    val current = layoutManager.findFirstVisibleItemPosition()
                    if (abs(deltaX) > 80) {
                        if (deltaX > 0 && current > 0) {
                            holder.chartsRecyclerView.smoothScrollToPosition(current - 1)
                        } else if (deltaX < 0 && current < charts.size - 1) {
                            holder.chartsRecyclerView.smoothScrollToPosition(current + 1)
                        }
                    }
                    true
                }
                else -> false
            }
        }

        arrowChartsLeft?.setOnClickListener {
            val layoutManager = holder.chartsRecyclerView.layoutManager as LinearLayoutManager
            val first = layoutManager.findFirstVisibleItemPosition()
            if (first > 0) {
                holder.chartsRecyclerView.smoothScrollToPosition(first - 1)
            }
        }
        arrowCharts?.setOnClickListener {
            val layoutManager = holder.chartsRecyclerView.layoutManager as LinearLayoutManager
            val last = layoutManager.findLastVisibleItemPosition()
            if (last < charts.size - 1) {
                holder.chartsRecyclerView.smoothScrollToPosition(last + 1)
            }
        }

        holder.chartsRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                updateChartsArrows()
            }
        })
        holder.chartsRecyclerView.post { updateChartsArrows() }
        holder.chartsRecyclerView.viewTreeObserver.addOnGlobalLayoutListener {
            updateChartsArrows()
        }
    }

    override fun getItemCount(): Int = sports.size

    class GoalViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val statusIcon: ImageView = view.findViewById(R.id.completionStatusIcon)
        val title: TextView = view.findViewById(R.id.goalTitle)
        val progressBar: ProgressBar = view.findViewById(R.id.goalProgressBar)
        val percentage: TextView = view.findViewById(R.id.goalPercentage)


    }

    class WeeklyChartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val chartTitle: TextView = view.findViewById(R.id.chartTitle)
        val chartImage: ImageView = view.findViewById(R.id.chart)
    }
}
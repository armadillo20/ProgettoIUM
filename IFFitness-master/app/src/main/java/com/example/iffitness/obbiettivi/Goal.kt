package com.example.iffitness.obbiettivi

import com.example.iffitness.UserManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.text.compareTo
import kotlin.text.format
import kotlin.text.get

class Goal {
    var title: String = ""
    var progress: Float = 0f
    var goal: Float = 0f
    var timeStart: String = ""
    var timeLimit: String = ""
    var sport: String = ""
    var activity: String = "" // Nuova proprietà
    var metrica: String = ""

    constructor(title: String, goal: Float, sport: String, activity: String, metrica: String) {
        this.title = title
        this.goal = goal
        this.sport = sport
        this.activity = activity
        this.metrica = metrica

        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        val startOfWeek = dateFormat.parse(dateFormat.format(calendar.time))

        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        val endOfWeek = dateFormat.parse(dateFormat.format(calendar.time))

        this.progress = UserManager.currentUser?.activities
            ?.filter { it.activity == activity && dateFormat.parse(it.date)?.let { date -> date >= startOfWeek && date <= endOfWeek } == true }
            ?.map { it.metrics[metrica] ?: 0f }
            ?.sum() ?: 0f

        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        this.timeStart = dateFormat.format(calendar.time) // Assegna l'inizio della settimana corrente
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        this.timeLimit = dateFormat.format(calendar.time)
    }

    fun progressPercentage(): Float {
        return if (goal > 0) {
            if (progress > goal) {
                100f // Se il progresso supera l'obiettivo, restituisce 100%
            } else {
                (progress / goal) * 100
            }
        } else {
            0f
        }
    }

    override fun toString(): String {
        return "Goal(title='$title', progress=$progress, goal=$goal, sport='$sport', metrica='$metrica')"
    }
}
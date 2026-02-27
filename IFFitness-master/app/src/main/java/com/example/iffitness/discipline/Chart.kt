package com.example.iffitness.discipline

import com.github.mikephil.charting.charts.Chart as MPChart



class Chart {
    var title: String = ""
    var sport: String = ""
    var activity: String = ""
    var metrica: String = ""
    var type: String = "line" // Default type is "line"
    var chart: MPChart<*>? = null // Grafico generato

    constructor(title: String, sport: String, activity: String, metrica: String, type: String) {
        this.title = title
        this.sport = sport
        this.activity = activity
        this.metrica = metrica
        this.type = type
    }
}
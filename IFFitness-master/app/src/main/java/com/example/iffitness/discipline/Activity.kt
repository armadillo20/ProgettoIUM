package com.example.iffitness.discipline
import java.io.Serializable
import android.graphics.Bitmap

class Activity: Serializable {
    var title: String = ""
    var sport: String = ""
    var activity: String = ""
    var metrics: Map<String, Float> = emptyMap()
    var date: String = ""
    var percorso: Bitmap? = null
    var routeDescription: String? = ""
    var startLocationName: String? = null
    var endLocationName: String? = null
    var startCoordinates: Pair<Double, Double>? = null
    var endCoordinates: Pair<Double, Double>? = null

    // COSTRUTTORE CORRETTO con tutti i parametri
    constructor(
        title: String,
        sport: String,
        activity: String,
        metrics: Map<String, Float>,
        date: String,
        percorso: Bitmap? = null,
        routeDescription: String? = "",
        startLocationName: String? = null,
        endLocationName: String? = null,
        startCoordinates: Pair<Double, Double>? = null,  // AGGIUNTO
        endCoordinates: Pair<Double, Double>? = null     // AGGIUNTO
    ) {
        this.title = title
        this.sport = sport
        this.activity = activity
        this.metrics = metrics
        this.date = date
        this.percorso = percorso
        this.routeDescription = routeDescription
        this.startLocationName = startLocationName
        this.endLocationName = endLocationName
        this.startCoordinates = startCoordinates  // AGGIUNTO
        this.endCoordinates = endCoordinates      // AGGIUNTO
    }
}
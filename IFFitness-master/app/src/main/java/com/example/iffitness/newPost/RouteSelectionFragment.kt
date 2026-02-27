package com.example.iffitness.newPost

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.bonuspack.routing.OSRMRoadManager
import org.osmdroid.bonuspack.routing.Road
import org.osmdroid.bonuspack.routing.RoadManager
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import com.example.iffitness.R
import com.example.iffitness.social.RoutePoint
import com.example.iffitness.social.RoutePointType
import java.io.File
import java.io.FileOutputStream
import java.util.*
import org.osmdroid.util.BoundingBox
import java.io.IOException

class RouteSelectionFragment : Fragment() {

    private lateinit var mapView: MapView
    private var startPoint: GeoPoint? = null
    private var endPoint: GeoPoint? = null
    private var startMarker: Marker? = null
    private var endMarker: Marker? = null
    private var routeLine: Polyline? = null
    private var roadManager: RoadManager? = null
    private var currentRoad: Road? = null
    private var selectionState = SelectionState.WAITING_FOR_START

    private var startAddress: String? = null
    private var endAddress: String? = null

    // Geocoder per ottenere i nomi delle strade
    private var geocoder: Geocoder? = null

    // Geolocalizzazione
    private var myLocationOverlay: MyLocationNewOverlay? = null
    private var locationManager: LocationManager? = null
    private var currentLocation: GeoPoint? = null

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
    }

    private enum class SelectionState {
        WAITING_FOR_START,      // Aspetta selezione partenza
        WAITING_FOR_END,        // Aspetta selezione arrivo
        ROUTE_CALCULATED        // Percorso calcolato, prossimo tocco resetta
    }

    // UI Elements
    private lateinit var btnConfirmRoute: Button
    private lateinit var btnClearRoute: Button

    // Callback per quando il percorso è confermato
    private var onRouteConfirmed: ((List<RoutePoint>) -> Unit)? = null

    fun setOnRouteConfirmedListener(callback: (List<RoutePoint>) -> Unit) {
        onRouteConfirmed = callback
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_new_selection, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configura osmdroid
        Configuration.getInstance().load(
            requireContext(),
            requireContext().getSharedPreferences("osmdroid", 0)
        )

        // Inizializza il Geocoder
        geocoder = Geocoder(requireContext(), Locale.getDefault())

        mapView = view.findViewById(R.id.mapView)
        setupMap()
        setupRoadManager()

        // Richiedi permessi di localizzazione
        requestLocationPermissions()

        // Bottoni di controllo
        btnConfirmRoute = view.findViewById<Button>(R.id.btn_confirm_route)
        btnClearRoute = view.findViewById<Button>(R.id.btn_clear_route)

        btnConfirmRoute.setOnClickListener {
            confirmRoute()
        }

        btnClearRoute.setOnClickListener {
            clearRoute()
        }

        // Inizialmente i bottoni sono disabilitati
        btnConfirmRoute.isEnabled = false

        showInstructions()
    }

    private fun setupMap() {
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        // Centra la mappa su Roma (default)
        val mapController = mapView.controller
        mapController.setZoom(15.0) // Zoom più alto per migliore visibilità
        val romeCenter = GeoPoint(41.9028, 12.4964)
        mapController.setCenter(romeCenter)

        // Gestisci i tap sulla mappa
        mapView.overlays.add(object : org.osmdroid.views.overlay.Overlay() {
            override fun onSingleTapUp(e: android.view.MotionEvent?, mapView: MapView?): Boolean {
                if (mapView != null) {
                    val projection = mapView.projection
                    val geoPoint = projection.fromPixels(e!!.x.toInt(), e.y.toInt()) as GeoPoint
                    onMapTapped(geoPoint)
                    return true
                }
                return false
            }
        })
    }

    private fun requestLocationPermissions() {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        val missingPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(requireContext(), it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                missingPermissions.toTypedArray(),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            enableMyLocation()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            LOCATION_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                    enableMyLocation()
                } else {
                    Toast.makeText(context, "Permessi di localizzazione negati. Centrato su Roma.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun enableMyLocation() {
        try {
            // Overlay per la posizione corrente
            myLocationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(requireContext()), mapView)
            myLocationOverlay?.enableMyLocation()
            myLocationOverlay?.enableFollowLocation()

            // Aggiungi l'overlay alla mappa
            mapView.overlays.add(myLocationOverlay)

            // Ottieni la posizione corrente e centra la mappa
            getCurrentLocation()

        } catch (e: SecurityException) {
            Log.e("RouteSelection", "Errore permessi localizzazione", e)
            Toast.makeText(context, "Impossibile accedere alla posizione", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getCurrentLocation() {
        try {
            locationManager = requireContext().getSystemService(android.content.Context.LOCATION_SERVICE) as LocationManager

            // Verifica i permessi
            if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                return
            }

            val locationListener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    currentLocation = GeoPoint(location.latitude, location.longitude)

                    // Centra la mappa sulla posizione corrente
                    val mapController = mapView.controller
                    mapController.animateTo(currentLocation)
                    mapController.setZoom(16.0)

                    Toast.makeText(context, "📍 Posizione trovata!", Toast.LENGTH_SHORT).show()

                    // Rimuovi il listener dopo aver ottenuto la prima posizione
                    locationManager?.removeUpdates(this)
                }

                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {
                    Toast.makeText(context, "GPS disabilitato", Toast.LENGTH_SHORT).show()
                }
            }

            // Prova prima con GPS, poi con NETWORK
            when {
                locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true -> {
                    locationManager?.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0L, 0f, locationListener)
                }
                locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true -> {
                    locationManager?.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0L, 0f, locationListener)
                }
                else -> {
                    Toast.makeText(context, "Nessun provider di localizzazione disponibile", Toast.LENGTH_LONG).show()
                }
            }

            // Fallback: prova a ottenere l'ultima posizione conosciuta
            val lastKnownGPS = locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val lastKnownNetwork = locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

            val lastKnownLocation = when {
                lastKnownGPS != null -> lastKnownGPS
                lastKnownNetwork != null -> lastKnownNetwork
                else -> null
            }

            lastKnownLocation?.let { location ->
                currentLocation = GeoPoint(location.latitude, location.longitude)
                val mapController = mapView.controller
                mapController.animateTo(currentLocation)
                mapController.setZoom(16.0)
                Toast.makeText(context, "📍 Ultima posizione conosciuta", Toast.LENGTH_SHORT).show()
            }

        } catch (e: SecurityException) {
            Log.e("RouteSelection", "Errore ottenimento posizione", e)
        }
    }

    private fun setupRoadManager() {
        // Inizializza il road manager con OSRM (Open Source Routing Machine)
        roadManager = OSRMRoadManager(requireContext(), "MyApp")
    }

    private fun showInstructions() {
        when (selectionState) {
            SelectionState.WAITING_FOR_START -> {
                Toast.makeText(context, "Tocca la mappa per selezionare il punto di PARTENZA", Toast.LENGTH_LONG).show()
            }
            SelectionState.WAITING_FOR_END -> {
                Toast.makeText(context, "Tocca la mappa per selezionare il punto di ARRIVO", Toast.LENGTH_LONG).show()
            }
            SelectionState.ROUTE_CALCULATED -> {
                Toast.makeText(context, "Percorso calcolato! Tocca di nuovo per RESETTARE o usa i pulsanti", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun onMapTapped(geoPoint: GeoPoint) {
        when (selectionState) {
            SelectionState.WAITING_FOR_START -> {
                setStartPoint(geoPoint)
                selectionState = SelectionState.WAITING_FOR_END
                showInstructions()
            }
            SelectionState.WAITING_FOR_END -> {
                setEndPoint(geoPoint)
                selectionState = SelectionState.ROUTE_CALCULATED
            }
            SelectionState.ROUTE_CALCULATED -> {
                resetSelection()
                showInstructions()
            }
        }

        // Evita che la mappa si centri automaticamente sul punto cliccato
        mapView.controller.stopPanning()
    }

    /**
     * Ottiene il nome della strada dal GeoPoint usando il Geocoder
     */
    private fun getAddressFromLocation(geoPoint: GeoPoint): String {
        return try {
            if (geocoder != null && Geocoder.isPresent()) {
                val addresses: List<Address>? = geocoder?.getFromLocation(
                    geoPoint.latitude,
                    geoPoint.longitude,
                    1
                )

                if (!addresses.isNullOrEmpty()) {
                    val address = addresses[0]

                    // Prova a ottenere il nome della strada
                    val streetName = address.thoroughfare
                    val streetNumber = address.subThoroughfare
                    val locality = address.locality ?: address.subLocality

                    when {
                        !streetName.isNullOrEmpty() && !streetNumber.isNullOrEmpty() ->
                            "$streetName $streetNumber"
                        !streetName.isNullOrEmpty() ->
                            streetName
                        !locality.isNullOrEmpty() ->
                            locality
                        else ->
                            address.getAddressLine(0) ?: "Posizione sconosciuta"
                    }
                } else {
                    "Indirizzo non trovato"
                }
            } else {
                "Geocoder non disponibile"
            }
        } catch (e: IOException) {
            Log.e("RouteSelection", "Errore geocoding", e)
            "Errore nell'ottenere l'indirizzo"
        } catch (e: Exception) {
            Log.e("RouteSelection", "Errore generico geocoding", e)
            "Indirizzo non disponibile"
        }
    }

    private fun setStartPoint(point: GeoPoint) {
        startPoint = point

        // Rimuovi il marker precedente se esiste
        startMarker?.let { mapView.overlays.remove(it) }

        lifecycleScope.launch {
            val address = withContext(Dispatchers.IO) {
                getAddressFromLocation(point)
            }

            // Salva l'indirizzo
            startAddress = address

            startMarker = Marker(mapView).apply {
                position = point
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                title = "Partenza"
                snippet = address
                icon = resources.getDrawable(R.drawable.ic_blue_dot, null)
            }

            mapView.overlays.add(startMarker)
            mapView.invalidate()
        }

        Toast.makeText(context, "✓ Punto di partenza impostato", Toast.LENGTH_SHORT).show()
    }

    private fun setEndPoint(point: GeoPoint) {
        if (startPoint == null) {
            Toast.makeText(context, "Prima seleziona il punto di partenza!", Toast.LENGTH_SHORT).show()
            return
        }

        endPoint = point

        // Rimuovi il marker precedente se esiste
        endMarker?.let { mapView.overlays.remove(it) }

        // Ottieni l'indirizzo in modo asincrono
        lifecycleScope.launch {
            val address = withContext(Dispatchers.IO) {
                getAddressFromLocation(point)
            }
            endAddress = address
            // Crea nuovo marker per l'arrivo
            endMarker = Marker(mapView).apply {
                position = point
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                title = "Arrivo"
                snippet = address
                icon = resources.getDrawable(R.drawable.ic_map_dot, null)
            }

            mapView.overlays.add(endMarker)
            mapView.invalidate()
        }

        Toast.makeText(context, "✓ Punto di arrivo impostato. Calcolo del percorso...", Toast.LENGTH_SHORT).show()

        // Calcola il percorso
        calculateRoute()
    }

    private fun calculateRoute() {
        if (startPoint == null || endPoint == null || roadManager == null) return

        // Mostra loading
        Toast.makeText(context, "Calcolo percorso in corso...", Toast.LENGTH_SHORT).show()

        lifecycleScope.launch {
            try {
                val road = withContext(Dispatchers.IO) {
                    val waypoints = arrayListOf(startPoint!!, endPoint!!)
                    roadManager!!.getRoad(waypoints)
                }

                // Torna al thread principale per aggiornare la UI
                withContext(Dispatchers.Main) {
                    if (road.mStatus == Road.STATUS_OK) {
                        displayRoute(road)
                        currentRoad = road
                        selectionState = SelectionState.ROUTE_CALCULATED
                        btnConfirmRoute.isEnabled = true

                        // MODIFICA: Centra la camera sull'intero percorso
                        centerCameraOnRoute(road)

                        val distance = String.format("%.2f", road.mLength)
                        val duration = String.format("%.0f", road.mDuration / 60) // in minuti
                        Toast.makeText(context,
                            "✓ Percorso calcolato! Distanza: ${distance}km, Tempo: ${duration}min",
                            Toast.LENGTH_LONG).show()
                        showInstructions() // Mostra le istruzioni per il terzo tocco
                    } else {
                        Toast.makeText(context, "Errore nel calcolo del percorso", Toast.LENGTH_LONG).show()
                        Log.e("RouteSelection", "Road status: ${road.mStatus}")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Errore di connessione per il calcolo del percorso", Toast.LENGTH_LONG).show()
                    Log.e("RouteSelection", "Error calculating route", e)
                }
            }
        }
    }

    /**
     * Centra la camera sull'intero percorso invece che solo sui punti di partenza e arrivo
     */
    private fun centerCameraOnRoute(road: Road) {
        try {
            // Ottieni tutti i punti del percorso ad alta risoluzione
            val routePoints = road.mRouteHigh

            if (routePoints.isNotEmpty()) {
                // Converti i punti in GeoPoint
                val geoPoints = routePoints.map { GeoPoint(it.latitude, it.longitude) }

                // Calcola il BoundingBox che include tutti i punti del percorso
                val boundingBox = BoundingBox.fromGeoPoints(geoPoints)

                // Aggiungi un po' di padding al bounding box per una migliore visualizzazione
                val latSpan = boundingBox.latNorth - boundingBox.latSouth
                val lonSpan = boundingBox.lonEast - boundingBox.lonWest
                val padding = 0.1 // 10% di padding

                val paddedBoundingBox = BoundingBox(
                    boundingBox.latNorth + (latSpan * padding),
                    boundingBox.lonEast + (lonSpan * padding),
                    boundingBox.latSouth - (latSpan * padding),
                    boundingBox.lonWest - (lonSpan * padding)
                )

                // Centra la mappa sul bounding box con padding
                mapView.zoomToBoundingBox(paddedBoundingBox, true, 50) // 50px di padding sui lati

                Log.d("RouteSelection", "Camera centrata sull'intero percorso")
            } else {
                // Fallback: usa solo i punti di partenza e arrivo
                val boundingBox = BoundingBox.fromGeoPoints(listOf(startPoint!!, endPoint!!))
                mapView.zoomToBoundingBox(boundingBox, true)
                Log.d("RouteSelection", "Fallback: camera centrata su partenza e arrivo")
            }
        } catch (e: Exception) {
            Log.e("RouteSelection", "Errore nel centrare la camera sul percorso", e)
            // Fallback: usa il metodo originale
            val boundingBox = BoundingBox.fromGeoPoints(listOf(startPoint!!, endPoint!!))
            mapView.zoomToBoundingBox(boundingBox, true)
        }
    }

    private fun displayRoute(road: Road) {
        // Rimuovi il percorso precedente se esiste
        routeLine?.let { mapView.overlays.remove(it) }

        // Crea la polyline del percorso
        routeLine = RoadManager.buildRoadOverlay(road).apply {
            color = Color.BLUE
            width = 12f
        }

        mapView.overlays.add(routeLine)
        mapView.invalidate()
    }

    private fun getMapWithRouteBitmap(): Bitmap? {
        return try {
            if (startPoint != null && endPoint != null && currentRoad != null) {
                // MODIFICA: Assicurati che la camera sia centrata sull'intero percorso prima di generare la bitmap
                centerCameraOnRoute(currentRoad!!)

                // Aspetta un po' per permettere alla mappa di aggiornarsi
                Thread.sleep(500)

                // Forza il ridisegno della mappa
                mapView.invalidate()

                // Dimensione quadrata
                val size = minOf(mapView.width, mapView.height)
                val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)

                // Centra la mappa nel canvas quadrato
                val offsetX = (mapView.width - size) / 2
                val offsetY = (mapView.height - size) / 2
                canvas.translate(-offsetX.toFloat(), -offsetY.toFloat())

                mapView.draw(canvas)
                Log.d("RouteSelectionFragment", "Bitmap generata correttamente")
                bitmap
            } else {
                Log.e("RouteSelectionFragment", "Start, end point, o road è null")
                null
            }
        } catch (e: Exception) {
            Log.e("RouteSelectionFragment", "Errore durante la generazione della bitmap", e)
            null
        }
    }

    private fun confirmRoute() {
        if (startPoint == null || endPoint == null || currentRoad == null) {
            Toast.makeText(context, "Seleziona un percorso valido!", Toast.LENGTH_SHORT).show()
            return
        }

        val routeBitmap = getMapWithRouteBitmap()
        val startAddr = startAddress ?: "Indirizzo sconosciuto"
        val endAddr = endAddress ?: "Indirizzo sconosciuto"
        val routeDescription = "Partenza: $startAddr - Arrivo: $endAddr"

        if (routeBitmap != null) {
            val byteArrayOutputStream = java.io.ByteArrayOutputStream()
            routeBitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
            val byteArray = byteArrayOutputStream.toByteArray()

            val result = Bundle().apply {
                putByteArray("routeBitmap", byteArray)
                putString("routeDescription", routeDescription)
                putString("startPoint", startAddr)
                putString("endPoint", endAddr)
                // Potresti anche aggiungere le coordinate
                putDouble("startLat", startPoint!!.latitude)
                putDouble("startLon", startPoint!!.longitude)
                putDouble("endLat", endPoint!!.latitude)
                putDouble("endLon", endPoint!!.longitude)
            }
            parentFragmentManager.setFragmentResult("routeBitmapResult", result)
        }

        parentFragmentManager.popBackStack()
        Toast.makeText(context, "✅ Percorso confermato!", Toast.LENGTH_SHORT).show()
    }

    private fun saveMapWithRoute(): String? {
        return try {
            val bitmap = Bitmap.createBitmap(mapView.width, mapView.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            mapView.draw(canvas)

            val timestamp = System.currentTimeMillis()
            val fileName = "route_${timestamp}.png"
            val file = File(requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES), fileName)

            FileOutputStream(file).use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 90, outputStream)
            }

            Log.d("RouteSelection", "Immagine salvata: ${file.absolutePath}")
            file.absolutePath

        } catch (e: Exception) {
            Log.e("RouteSelection", "Errore salvataggio mappa", e)
            null
        }
    }

    private fun resetSelection() {
        // Rimuovi tutti i marker e la linea
        startMarker?.let { mapView.overlays.remove(it) }
        endMarker?.let { mapView.overlays.remove(it) }
        routeLine?.let { mapView.overlays.remove(it) }
        startAddress = null
        endAddress = null
        startPoint = null
        endPoint = null
        startMarker = null
        endMarker = null
        routeLine = null
        currentRoad = null
        selectionState = SelectionState.WAITING_FOR_START

        btnConfirmRoute.isEnabled = false
        mapView.invalidate()

        Toast.makeText(context, "🔄 Selezione resettata", Toast.LENGTH_SHORT).show()
    }

    private fun clearRoute() {
        resetSelection()
        showInstructions()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
        myLocationOverlay?.enableMyLocation()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
        myLocationOverlay?.disableMyLocation()
    }

    override fun onDestroy() {
        super.onDestroy()
        mapView.onDetach()
        // Rimuovi l'overlay invece di chiamare onDestroy
        myLocationOverlay?.let {
            mapView.overlays.remove(it)
            it.disableMyLocation()
        }
        locationManager = null
    }
}
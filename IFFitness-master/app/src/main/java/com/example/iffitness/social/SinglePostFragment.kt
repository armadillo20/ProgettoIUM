package com.example.iffitness.social

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.iffitness.R
import com.example.iffitness.publicProfile.PublicProfileFragment
import com.google.android.material.bottomsheet.BottomSheetDialog
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import androidx.core.app.ActivityCompat

data class RoutePoint(
    val name: String,
    val type: RoutePointType,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isCurrentLocation: Boolean = false
)

enum class RoutePointType {
    START,      // Punto di partenza
    END,        // Punto di arrivo
    WAYPOINT    // Punti intermedi del percorso
}

// Classe per gestire la localizzazione in tempo reale
class LocationTracker(
    private val context: Context,
    private val onLocationUpdate: (latitude: Double, longitude: Double) -> Unit
) : LocationListener {

    private var locationManager: LocationManager? = null
    private var isTracking = false

    fun startTracking() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            // Richiedi i permessi se non sono stati concessi
            return
        }

        locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

        // Prova prima GPS, poi NETWORK
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)

        providers.forEach { provider ->
            if (locationManager?.isProviderEnabled(provider) == true) {
                locationManager?.requestLocationUpdates(
                    provider,
                    5000, // 5 secondi
                    10f,  // 10 metri
                    this
                )
                isTracking = true
            }
        }
    }

    fun stopTracking() {
        locationManager?.removeUpdates(this)
        isTracking = false
    }

    override fun onLocationChanged(location: Location) {
        onLocationUpdate(location.latitude, location.longitude)
    }

    override fun onProviderEnabled(provider: String) {}
    override fun onProviderDisabled(provider: String) {}
    @Deprecated("Deprecated in API level 29")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
}

class SinglePostFragment : Fragment(R.layout.social_fragment_single_post) {

    private var post: Post? = null
    private var locationTracker: LocationTracker? = null


    // Lista mutabile dei punti del percorso
    private val routePoints = mutableListOf<RoutePoint>()
    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001

        // Funzione per creare una nuova istanza del fragment con un Post
        fun newInstance(post: Post): SinglePostFragment {
            val fragment = SinglePostFragment()
            val bundle = Bundle()
            bundle.putSerializable("post", post)
            fragment.arguments = bundle
            return fragment
        }
    }

    @SuppressLint("DefaultLocale")
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        // Richiedi i permessi di localizzazione
        requestLocationPermissions()

        populateRoutePointsFromPost()

        // Estrai il Post dal Bundle passato come argomento
        @Suppress("DEPRECATION")
        post = arguments?.getSerializable("post") as? Post

        val expandableSection = view.findViewById<LinearLayout>(R.id.expandable_section)
        val optionsButton = view.findViewById<ImageView>(R.id.optionsButton2)
        val btnExpand = view.findViewById<ImageButton>(R.id.btn_expand)
        val bottomDivider = view.findViewById<View>(R.id.bottom_divider)

        var isExpanded = false

        // Setup della sezione espandibile
        btnExpand.setOnClickListener {
            isExpanded = !isExpanded
            expandableSection.visibility = if (isExpanded) View.VISIBLE else View.GONE
            bottomDivider.visibility = if (isExpanded) View.VISIBLE else View.GONE
            btnExpand.setImageResource(
                if (isExpanded) R.drawable.ic_expand_less else R.drawable.ic_expand_more
            )

            // Popola la lista dei punti del percorso quando viene espansa
            if (isExpanded) {
                populateRoutePoints(view)
            }
        }

        val viewPager = view.findViewById<ViewPager2>(R.id.viewPager)
        val adapter = ImagePagerAdapter(
            post?.getImages() ?: emptyList() // Passa direttamente la lista di Uri
        )
        viewPager.adapter = adapter

        val userNameTextView = view.findViewById<TextView>(R.id.userNameSinglePost)
        userNameTextView.text = post?.getUserName() ?: ""

        val activityTextView = view.findViewById<TextView>(R.id.activity)
        activityTextView.text = post?.getActivity()?.activity ?: ""

        //Imposta i giorni fa del post
        val daysAgoTextView = view.findViewById<TextView>(R.id.daysAgoSinglePost)
        daysAgoTextView.text = String.format("%d giorni fa", post?.getDaysAgo())

        //Importa il titolo del post
        val activityTitle = view.findViewById<TextView>(R.id.activityTitle)
        activityTitle.text = post?.getTitle()

        // Imposta la descrizione del post
        val descriptionText = view.findViewById<TextView>(R.id.postDescription)
        descriptionText.text = post?.getDescription()

        val startingPointText  = view.findViewById<TextView>(R.id.startingPointText)
        startingPointText.text = post?.getStartPoint() ?: "Punto di partenza non specificato"


        val endingPointText = view.findViewById<TextView>(R.id.endingPointText)
        endingPointText.text = post?.getEndPoint() ?: "Punto di arrivo non specificato"

        // Gestione dei mi piace e dei commenti
        val numLikesTextView = view.findViewById<TextView>(R.id.numLike)
        val numCommentiTextView = view.findViewById<TextView>(R.id.numCommenti)
        numLikesTextView.text = post?.getNumlikes().toString()
        numCommentiTextView.text = post?.getComments()?.size.toString()

        // Gestione del bottone "Mi piace"
        val likeButton = view.findViewById<ImageButton>(R.id.btn_like)
        likeButton.setImageResource(
            if (post?.isLiked() == true) R.drawable.ic_heart_filled else R.drawable.ic_heart
        )
        likeButton.setOnClickListener {
            post?.let {
                val liked = it.isLiked()
                it.setLiked(!liked)

                // Update like count and icon
                if (!liked) {
                    it.setNumlikes(it.getNumlikes() + 1)
                    likeButton.setImageResource(R.drawable.ic_heart_filled)
                } else {
                    it.setNumlikes(it.getNumlikes() - 1)
                    likeButton.setImageResource(R.drawable.ic_heart)
                }

                // Animation
                likeButton.animate()
                    .scaleX(1.2f)
                    .scaleY(1.2f)
                    .setDuration(150)
                    .withEndAction {
                        likeButton.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start()
                    }
                    .start()

                // Update text
                numLikesTextView.text = it.getNumlikes().toString()
            }
        }

        // Gestione del bottone per i commenti
        val commentButton = view.findViewById<ImageButton>(R.id.btn_comment)
        commentButton.setOnClickListener {
            post?.let {
                val fragment = CommentsFragment(it.getComments()) {
                    // Update the comment count when a new comment is added
                    numCommentiTextView.text = it.getComments().size.toString()
                }
                fragment.show(parentFragmentManager, "commenti")
            }
        }

        // Imposta l'icona del profilo dell'utente
        val pfpButton = view.findViewById<ImageView>(R.id.profilePic)

        pfpButton.setOnClickListener {
            val profileFragment = PublicProfileFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, profileFragment)
                .addToBackStack(null)
                .commit()
        }

        pfpButton.setImageURI(null)
        pfpButton.setImageURI(post?.getUserIcon())

        // Gestione del pulsante delle opzioni
        optionsButton.setOnClickListener {
            val context = requireContext()
            val dialog = BottomSheetDialog(context)
            val sheetView = LayoutInflater.from(context).inflate(R.layout.social_item_post_options_sheet, null)
            dialog.setContentView(sheetView)

            sheetView.findViewById<TextView>(R.id.reportPostOption).setOnClickListener {
                // Handle report post
                dialog.dismiss()
            }
            dialog.show()
        }

        // Nascondo la sezione sport se lo sport non ne ha bisogno
        val activity = post?.getActivity()
        val sport = activity?.sport

        val percorsoTitle = view.findViewById<TextView>(R.id.percorsoTitle)
        val showRouteSection = sport == "Ciclismo" || sport == "Corsa" || sport == "Camminata"

        percorsoTitle.visibility = if (showRouteSection) View.VISIBLE else View.GONE
        btnExpand.visibility = if (showRouteSection) View.VISIBLE else View.GONE
        expandableSection.visibility = View.GONE
        bottomDivider.visibility = View.GONE

        // Popolamento metriche
        populateMetrics(view)
    }


    private fun populateRoutePointsFromPost() {
        routePoints.clear()

        post?.getActivity()?.let { activity ->
            if (activity.routeDescription?.isNotEmpty() == true) {
                val routeParts = activity.routeDescription?.split(" - ")

                routeParts?.size?.let {
                    if (it >= 2) {
                        // Aggiungi punto di partenza
                        routePoints.add(RoutePoint(
                            name = routeParts[0].trim(),
                            type = RoutePointType.START
                        ))

                        // Se ci sono punti intermedi (più di 2 parti)
                        if (routeParts.size > 2) {
                            for (i in 1 until routeParts.size - 1) {
                                routePoints.add(RoutePoint(
                                    name = routeParts[i].trim(),
                                    type = RoutePointType.WAYPOINT
                                ))
                            }
                        }

                        // Aggiungi punto di arrivo
                        routePoints.add(RoutePoint(
                            name = routeParts.last().trim(),
                            type = RoutePointType.END
                        ))
                    } else {
                        // Fallback se il formato non è quello atteso
                        routePoints.add(RoutePoint(
                            name = activity.routeDescription.toString(),
                            type = RoutePointType.START
                        ))
                    }
                }
            } else {
                // Default se non c'è descrizione del percorso
                routePoints.add(RoutePoint(
                    name = "Punto di partenza",
                    type = RoutePointType.START
                ))
                routePoints.add(RoutePoint(
                    name = "Punto di arrivo",
                    type = RoutePointType.END
                ))
            }
        }
    }









    private fun requestLocationPermissions() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            startLocationTracking()
        }
    }

    private fun startLocationTracking() {
        locationTracker?.startTracking()
    }

    private fun populateRoutePoints(view: View) {
        val container = view.findViewById<LinearLayout>(R.id.route_points_container)
        container.removeAllViews() // Pulisce eventuali view precedenti

        routePoints.forEachIndexed { index, point ->
            val pointView = createRoutePointView(point, index == routePoints.size - 1)
            container.addView(pointView)
        }
    }

    private fun createRoutePointView(point: RoutePoint, isLast: Boolean): View {
        val context = requireContext()

        // LinearLayout principale per il punto
        val mainLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 16
            }
            gravity = android.view.Gravity.CENTER_VERTICAL
        }

        // Container per il pallino e la linea verticale
        val iconContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = android.view.Gravity.CENTER_HORIZONTAL
        }



        // Linea verticale (solo se non è l'ultimo punto)
        if (!isLast) {
            val line = View(context).apply {
                layoutParams = LinearLayout.LayoutParams(2, 60).apply {
                    topMargin = 8
                }
                setBackgroundColor(ContextCompat.getColor(context, android.R.color.darker_gray))
            }
            iconContainer.addView(line)
        }

        // TextView per il nome del punto
        val nameText = TextView(context).apply {
            val displayText = if (point.latitude != null && point.longitude != null) {
                "${point.name}\n(${String.format("%.4f", point.latitude)}, ${String.format("%.4f", point.longitude)})"
            } else {
                point.name
            }
            text = displayText
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                marginStart = 16
            }
            maxLines = 2
            setTextColor(ContextCompat.getColor(context, android.R.color.black))
        }

        // Menu button (tre puntini)
        val menuButton = TextView(context).apply {
            text = "⋮"
            textSize = 20f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = 8
            }
            setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray))
            gravity = android.view.Gravity.CENTER
            setPadding(16, 0, 16, 0)

            // Aggiungi click listener per future funzionalità
            setOnClickListener {
                // Qui puoi aggiungere il menu contestuale per ogni punto
                // Ad esempio, aprire Google Maps con le coordinate del punto
            }
        }

        mainLayout.addView(iconContainer)
        mainLayout.addView(nameText)
        mainLayout.addView(menuButton)

        return mainLayout
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startLocationTracking()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        locationTracker?.stopTracking()
    }

    private fun populateMetrics(view: View) {
        val metricsContainer = view.findViewById<LinearLayout>(R.id.metrics_container)
        metricsContainer.removeAllViews()

        metricsContainer.addView(
            TextView(requireContext()).apply {
                text = "Prestazioni dell'attività"
                textSize = 18f
                setTypeface(android.graphics.Typeface.DEFAULT_BOLD)
                setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
                setPadding(0, 16, 16, 8)

            }
        )

        val activity = post?.getActivity() ?: return

        // Always show all metrics in the activity's map
        for ((metric, value) in activity.metrics) {
            val metricView = TextView(requireContext()).apply {
                text = "$metric: $value"
                textSize = 16f
                setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
            }
            metricsContainer.addView(metricView)
        }
    }
}
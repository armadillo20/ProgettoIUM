package com.example.iffitness.newPost

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iffitness.R
import com.example.iffitness.UserManager
import com.example.iffitness.social.Post
import com.example.iffitness.discipline.Activity as CustomActivity
import com.example.iffitness.social.SinglePostFragment
import java.text.SimpleDateFormat
import java.util.*

class PhotoUpload : Fragment() {

    private var utente1 = UserManager.getUser(UserManager.currentUser?.username ?: "admin")

    // UI Components
    private lateinit var recyclerViewPhotos: RecyclerView
    private lateinit var btnAddPhoto: ImageButton
    private lateinit var btnPublishPost: Button
    private lateinit var editTextTitle: EditText
    private lateinit var editTextDescription: EditText
    private var currentRouteBitmap: Bitmap? = null

    // Data
    private val selectedPhotos = mutableListOf<Uri>()
    private val selectedPhotoNames = mutableListOf<String>()
    private var photosAdapter: PhotosAdapter? = null
    private var passedActivity: CustomActivity? = null

    // Solo Gallery - RIMOSSA TUTTA LA LOGICA FOTOCAMERA
    private lateinit var galleryLauncher: ActivityResultLauncher<Intent>
    private lateinit var permissionLauncher: ActivityResultLauncher<Array<String>>

    // Permission tracking
    private var isRequestingPermissions = false

    // Percorso
    private var startLocationName: String? = null
    private var endLocationName: String? = null
    private var routeBitmap: Bitmap? = null

    companion object {
        private const val TAG = "PhotoUploadFragment"
        private const val MAX_PHOTOS = 10
        private const val ARG_ACTIVITY_TITLE = "activity_title"
        private const val ARG_ACTIVITY_SPORT = "activity_sport"
        private const val ARG_ACTIVITY_TYPE = "activity_type"
        private const val ARG_ACTIVITY_DATE = "activity_date"
        private const val ARG_ACTIVITY_METRICS = "activity_metrics"
        private const val ARG_ROUTE_DESCRIPTION = "route_description"
        private const val ARG_START_LOCATION = "start_location"
        private const val ARG_END_LOCATION = "end_location"
        private const val ARG_START_LAT = "start_lat"
        private const val ARG_START_LON = "start_lon"
        private const val ARG_END_LAT = "end_lat"
        private const val ARG_END_LON = "end_lon"

        fun newInstance(
            activity: CustomActivity? = null,
            startLocationName: String? = null,
            endLocationName: String? = null,
            routeBitmap: Bitmap? = null
        ): PhotoUpload {
            val fragment = PhotoUpload()
            val bundle = Bundle()

            activity?.let {
                bundle.putString(ARG_ACTIVITY_TITLE, it.title)
                bundle.putString(ARG_ACTIVITY_SPORT, it.sport)
                bundle.putString(ARG_ACTIVITY_TYPE, it.activity)
                bundle.putString(ARG_ACTIVITY_DATE, it.date)
                bundle.putString(ARG_ROUTE_DESCRIPTION, it.routeDescription)

                val metricsString = it.metrics.entries.joinToString(";") { entry ->
                    "${entry.key}:${entry.value}"
                }
                bundle.putString(ARG_ACTIVITY_METRICS, metricsString)

                it.startCoordinates?.let { coords ->
                    bundle.putDouble(ARG_START_LAT, coords.first)
                    bundle.putDouble(ARG_START_LON, coords.second)
                }
                it.endCoordinates?.let { coords ->
                    bundle.putDouble(ARG_END_LAT, coords.first)
                    bundle.putDouble(ARG_END_LON, coords.second)
                }
            }

            startLocationName?.let { bundle.putString(ARG_START_LOCATION, it) }
            endLocationName?.let { bundle.putString(ARG_END_LOCATION, it) }

            tempRouteBitmap = routeBitmap
            fragment.arguments = bundle
            return fragment
        }

        private var tempRouteBitmap: Bitmap? = null
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        arguments?.let { bundle ->
            startLocationName = bundle.getString(ARG_START_LOCATION)
            endLocationName = bundle.getString(ARG_END_LOCATION)
            currentRouteBitmap = tempRouteBitmap
            tempRouteBitmap = null

            Log.d("PhotoUpload", "Received start location: $startLocationName")
            Log.d("PhotoUpload", "Received end location: $endLocationName")
            Log.d("PhotoUpload", "Route bitmap present: ${currentRouteBitmap != null}")
        }

        return inflater.inflate(R.layout.item_photo_upload, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        reconstructActivityFromArguments()
        initViews(view)
        setupRecyclerView()
        setupActivityResultLaunchers()
        setupClickListeners()
        populateFromActivity()
        updatePublishButtonState()

        btnPublishPost.setOnClickListener {
            Log.d(TAG, "Publish button CLICKED")
            publishPost()
        }
    }

    private fun reconstructActivityFromArguments() {
        arguments?.let { args ->
            val title = args.getString(ARG_ACTIVITY_TITLE)
            val sport = args.getString(ARG_ACTIVITY_SPORT)
            val activityType = args.getString(ARG_ACTIVITY_TYPE)
            val date = args.getString(ARG_ACTIVITY_DATE)
            val routeDescription = args.getString(ARG_ROUTE_DESCRIPTION, "")
            val metricsString = args.getString(ARG_ACTIVITY_METRICS, "")

            startLocationName = args.getString(ARG_START_LOCATION)
            endLocationName = args.getString(ARG_END_LOCATION)

            val startCoordinates = if (args.containsKey(ARG_START_LAT) && args.containsKey(ARG_START_LON)) {
                Pair(args.getDouble(ARG_START_LAT), args.getDouble(ARG_START_LON))
            } else null

            val endCoordinates = if (args.containsKey(ARG_END_LAT) && args.containsKey(ARG_END_LON)) {
                Pair(args.getDouble(ARG_END_LAT), args.getDouble(ARG_END_LON))
            } else null

            currentRouteBitmap = tempRouteBitmap
            tempRouteBitmap = null

            if (title != null && sport != null && activityType != null && date != null) {
                val metrics = mutableMapOf<String, Float>()
                if (metricsString.isNotEmpty()) {
                    metricsString.split(";").forEach { pair ->
                        val parts = pair.split(":")
                        if (parts.size == 2) {
                            try {
                                metrics[parts[0]] = parts[1].toFloat()
                            } catch (e: NumberFormatException) {
                                Log.w(TAG, "Invalid metric value: ${parts[1]}")
                            }
                        }
                    }
                }

                passedActivity = CustomActivity(
                    title = title,
                    sport = sport,
                    activity = activityType,
                    metrics = metrics,
                    date = date,
                    percorso = currentRouteBitmap,
                    routeDescription = routeDescription,
                    startLocationName = startLocationName,
                    endLocationName = endLocationName,
                    startCoordinates = startCoordinates,
                    endCoordinates = endCoordinates
                )

                Log.d(TAG, "Activity reconstructed successfully:")
                Log.d(TAG, "- Title: $title")
                Log.d(TAG, "- Sport: $sport")
                Log.d(TAG, "- Start location: $startLocationName")
                Log.d(TAG, "- End location: $endLocationName")
                Log.d(TAG, "- Start coordinates: $startCoordinates")
                Log.d(TAG, "- End coordinates: $endCoordinates")
                Log.d(TAG, "- Route bitmap: ${currentRouteBitmap != null}")
            } else {
                Log.w(TAG, "Missing required activity data in arguments")
            }
        }
    }

    private fun initViews(view: View) {
        recyclerViewPhotos = view.findViewById(R.id.recyclerViewPhotos)
        btnAddPhoto = view.findViewById(R.id.btnAddPhoto)
        btnPublishPost = view.findViewById(R.id.btnPublishPost)
        editTextTitle = view.findViewById(R.id.editTextTitle)
        editTextDescription = view.findViewById(R.id.editTextDescription)
    }

    private fun populateFromActivity() {
        passedActivity?.let { activity ->
            editTextTitle.setText(activity.title)

            Log.d(TAG, "Activity data loaded:")
            Log.d(TAG, "- Title: ${activity.title}")
            Log.d(TAG, "- Sport: ${activity.sport}")
            Log.d(TAG, "- Metrics: ${activity.metrics}")
            Log.d(TAG, "- Route: ${activity.routeDescription}")
        }
    }

    private fun setupRecyclerView() {
        photosAdapter = PhotosAdapter(selectedPhotos) { position ->
            removePhoto(position)
        }
        recyclerViewPhotos.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        recyclerViewPhotos.adapter = photosAdapter
    }

    private fun setupActivityResultLaunchers() {
        // Solo Gallery launcher - RIMOSSO CAMERA LAUNCHER
        galleryLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.let { data ->
                    handleGalleryResult(data)
                }
            } else {
                Log.d(TAG, "Gallery result cancelled or failed")
            }
        }

        // Permission launcher - SOLO PER STORAGE
        permissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            isRequestingPermissions = false
            handlePermissionResult(permissions)
        }
    }

    private fun handleGalleryResult(data: Intent) {
        Log.d(TAG, "=== HANDLING GALLERY RESULT ===")
        Log.d(TAG, "Current photos count: ${selectedPhotos.size}/$MAX_PHOTOS")

        try {
            when {
                data.clipData != null -> {
                    val clipData = data.clipData!!
                    Log.d(TAG, "Multiple selection detected: ${clipData.itemCount} items")

                    val addedCount = minOf(clipData.itemCount, MAX_PHOTOS - selectedPhotos.size)
                    Log.d(TAG, "Will add $addedCount items")

                    for (i in 0 until addedCount) {
                        val uri = clipData.getItemAt(i).uri
                        Log.d(TAG, "Processing item $i: $uri")

                        if (isValidUri(uri)) {
                            addPhoto(uri)
                        } else {
                            Log.w(TAG, "Invalid URI detected: $uri")
                        }
                    }

                    if (clipData.itemCount > addedCount) {
                        Toast.makeText(context, "Aggiunte solo $addedCount foto (massimo $MAX_PHOTOS)", Toast.LENGTH_SHORT).show()
                    }
                }
                data.data != null -> {
                    val uri = data.data!!
                    Log.d(TAG, "Single selection detected: $uri")

                    if (isValidUri(uri)) {
                        addPhoto(uri)
                    } else {
                        Log.w(TAG, "Invalid single URI: $uri")
                        Toast.makeText(context, "Immagine non valida", Toast.LENGTH_SHORT).show()
                    }
                }
                else -> {
                    Log.w(TAG, "No data in gallery result")
                    Toast.makeText(context, "Nessuna immagine selezionata", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "SECURITY ERROR in handleGalleryResult", e)
            Toast.makeText(context, "Errore di sicurezza: riavvia l'app", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Log.e(TAG, "CRITICAL ERROR in handleGalleryResult", e)
            Toast.makeText(context, "Errore: ${e.message}", Toast.LENGTH_LONG).show()
        }

        Log.d(TAG, "Final photos count: ${selectedPhotos.size}/$MAX_PHOTOS")
        Log.d(TAG, "=== GALLERY RESULT HANDLING COMPLETED ===")
    }

    private fun isValidUri(uri: Uri): Boolean {
        return try {
            val context = requireContext()
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                cursor.moveToFirst()
            }
            context.contentResolver.openInputStream(uri)?.use {
                it.available() > 0
            } ?: false
        } catch (e: SecurityException) {
            Log.e(TAG, "Security exception checking URI: $uri", e)
            false
        } catch (e: Exception) {
            Log.e(TAG, "Error checking URI: $uri", e)
            false
        }
    }

    private fun setupClickListeners() {
        btnAddPhoto.setOnClickListener {
            if (selectedPhotos.size >= MAX_PHOTOS) {
                Toast.makeText(context, "Massimo $MAX_PHOTOS foto per post", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isRequestingPermissions) {
                Toast.makeText(context, "Richiesta permessi in corso...", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // DIRETTAMENTE GALLERIA - RIMOSSA SCELTA FOTOCAMERA/GALLERIA
            checkStoragePermissionAndOpenGallery()
        }

        btnPublishPost.setOnClickListener {
            publishPost()
        }
    }

    // NUOVO METODO - CONTROLLA SOLO PERMESSI STORAGE
    private fun checkStoragePermissionAndOpenGallery() {
        if (!isAdded || isRequestingPermissions) return

        val requiredPermissions = getStoragePermissions()
        val missingPermissions = requiredPermissions.filter { permission ->
            ContextCompat.checkSelfPermission(requireContext(), permission) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isEmpty()) {
            openGallery()
        } else {
            isRequestingPermissions = true
            permissionLauncher.launch(missingPermissions.toTypedArray())
        }
    }

    // MODIFICATO - SOLO PERMESSI STORAGE
    private fun getStoragePermissions(): List<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    private fun checkStoragePermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    // SEMPLIFICATO - SOLO STORAGE PERMISSION
    private fun handlePermissionResult(permissions: Map<String, Boolean>) {
        val storagePermissionGranted = checkStoragePermission()

        if (storagePermissionGranted) {
            openGallery()
        } else {
            showPermissionDeniedDialog("galleria")
        }
    }

    private fun showPermissionDeniedDialog(permissionType: String) {
        if (!isAdded) return

        AlertDialog.Builder(requireContext())
            .setTitle("Permessi necessari")
            .setMessage("L'app ha bisogno dei permessi per accedere alla $permissionType per aggiungere foto ai tuoi post.")
            .setPositiveButton("Riprova") { _, _ ->
                checkStoragePermissionAndOpenGallery()
            }
            .setNegativeButton("Annulla") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(true)
            .show()
    }

    // RIMOSSO COMPLETAMENTE openCamera() e tutti i metodi correlati alla fotocamera

    private fun openGallery() {
        try {
            Log.d(TAG, "Opening gallery...")

            val galleryIntent = Intent().apply {
                type = "image/*"
                action = Intent.ACTION_GET_CONTENT
                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                addCategory(Intent.CATEGORY_OPENABLE)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooserIntent = Intent.createChooser(galleryIntent, "Seleziona immagini")

            if (chooserIntent.resolveActivity(requireContext().packageManager) != null) {
                Log.d(TAG, "Launching gallery with chooser")
                galleryLauncher.launch(chooserIntent)
            } else {
                Log.d(TAG, "Chooser not available, trying ACTION_PICK")
                val pickIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).apply {
                    type = "image/*"
                    putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                if (pickIntent.resolveActivity(requireContext().packageManager) != null) {
                    galleryLauncher.launch(pickIntent)
                } else {
                    Log.d(TAG, "ACTION_PICK not available, trying basic intent")
                    val basicIntent = Intent(Intent.ACTION_GET_CONTENT).apply {
                        type = "image/*"
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    galleryLauncher.launch(basicIntent)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Errore apertura galleria", e)
            Toast.makeText(context, "Errore nell'aprire la galleria: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun addPhoto(uri: Uri) {
        Log.d(TAG, "Attempting to add photo: $uri")

        if (selectedPhotos.size >= MAX_PHOTOS) {
            Log.w(TAG, "Maximum photos reached: ${selectedPhotos.size}")
            Toast.makeText(context, "Massimo $MAX_PHOTOS foto per post", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedPhotos.contains(uri)) {
            Log.w(TAG, "Photo already selected: $uri")
            Toast.makeText(context, "Foto già selezionata", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            if (!isValidUri(uri)) {
                Log.e(TAG, "URI validation failed for: $uri")
                Toast.makeText(context, "Immagine non valida o danneggiata", Toast.LENGTH_SHORT).show()
                return
            }

            selectedPhotos.add(uri)
            val imageName = "post_image_${System.currentTimeMillis()}_${selectedPhotos.size}"
            selectedPhotoNames.add(imageName)

            Log.d(TAG, "Photo added to list: ${selectedPhotos.size}/$MAX_PHOTOS")

            photosAdapter?.notifyDataSetChanged()
            updatePublishButtonState()

            Log.d(TAG, "Photo successfully added: ${selectedPhotos.size}/$MAX_PHOTOS")
            Toast.makeText(context, "Foto aggiunta (${selectedPhotos.size}/$MAX_PHOTOS)", Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Log.e(TAG, "Security error adding photo", e)
            Toast.makeText(context, "Errore di sicurezza: riavvia l'app", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e(TAG, "Error adding photo", e)
            Toast.makeText(context, "Errore nell'aggiungere la foto: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun removePhoto(position: Int) {
        if (position in 0 until selectedPhotos.size) {
            selectedPhotos.removeAt(position)
            selectedPhotoNames.removeAt(position)
            photosAdapter?.notifyItemRemoved(position)
            photosAdapter?.notifyItemRangeChanged(position, selectedPhotos.size)
            updatePublishButtonState()

            Log.d(TAG, "Foto rimossa: ${selectedPhotos.size}/$MAX_PHOTOS")
        }
    }

    private fun updatePublishButtonState() {
        val hasPhotos = selectedPhotos.isNotEmpty()
        val hasTitle = editTextTitle.text.toString().trim().isNotEmpty()

        btnPublishPost.isEnabled = hasPhotos && hasTitle
        recyclerViewPhotos.visibility = if (hasPhotos) View.VISIBLE else View.GONE
    }

    private fun publishPost() {
        val title = editTextTitle.text.toString().trim()
        val description = editTextDescription.text.toString().trim()

        when {
            selectedPhotos.isEmpty() -> {
                Toast.makeText(context, "Seleziona almeno una foto", Toast.LENGTH_SHORT).show()
                return
            }
            title.isEmpty() -> {
                editTextTitle.error = "Campo obbligatorio"
                editTextTitle.requestFocus()
                return
            }
            title.length < 3 -> {
                editTextTitle.error = "Il titolo deve avere almeno 3 caratteri"
                editTextTitle.requestFocus()
                return
            }
        }

        if (passedActivity == null) {
            createGenericPost(title, description)
        } else {
            createActivityPost(title, description)
        }
    }

    private fun createActivityPost(title: String, description: String) {
        btnPublishPost.isEnabled = false
        btnPublishPost.text = "Pubblicazione..."

        try {
            val activity = passedActivity!!

            val detailedDescription = buildString {
                append(description)

                /*
                if (activity.routeDescription?.isNotEmpty() == true) {
                    append("\n📝 ${activity.routeDescription}")
                }*/
            }

            val newPost = Post(
                userIcon = utente1?.userIcon,
                userName = utente1?.username ?: "default_user",
                title = title,
                activity = activity,
                daysAgo = 0,
                description = detailedDescription,
                images = ArrayList(selectedPhotos), // CAMBIA: usa selectedPhotos invece di selectedPhotoNames
                numLikes = 0,
                isLiked = false,
                comments = mutableListOf(),
                startPoint = activity.startLocationName,
                endPoint = activity.endLocationName
            )

            Post.postListAdmin.add(0, newPost)

            Log.d(TAG, "Activity post created successfully:")
            Log.d(TAG, "- Title: $title")
            Log.d(TAG, "- Activity type: ${activity.sport}")
            Log.d(TAG, "- Photos count: ${selectedPhotos.size}")
            Log.d(TAG, "- Photo URIs: $selectedPhotos")

            Toast.makeText(context, "📤 Post con attività pubblicato!", Toast.LENGTH_SHORT).show()

            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                if (isAdded) {
                    val singlePostFragment = SinglePostFragment.newInstance(newPost)
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, singlePostFragment)
                        .addToBackStack(null)
                        .commit()
                }
            }, 2000)

        } catch (e: Exception) {
            Log.e(TAG, "Errore nella creazione del post da attività", e)
            Toast.makeText(context, "Errore nella pubblicazione: ${e.message}", Toast.LENGTH_LONG).show()
            btnPublishPost.isEnabled = true
            btnPublishPost.text = "Pubblica Post"
        }
    }

    private fun createGenericPost(title: String, description: String) {
        btnPublishPost.isEnabled = false
        btnPublishPost.text = "Pubblicazione..."

        try {
            val genericActivity = CustomActivity(
                title = title,
                sport = "Generale",
                activity = ARG_ACTIVITY_SPORT,
                metrics = emptyMap(),
                date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()),
                startLocationName = null,
                endLocationName = null
            )

            val newPost = Post(
                userIcon = "android.resource://com.example.iffitness/drawable/img_nunu_pic".toUri(),
                userName = "CurrentUser",
                title = title,
                activity = genericActivity,
                daysAgo = 0,
                description = description,
                images = ArrayList(selectedPhotos), // CAMBIA: usa selectedPhotos invece di selectedPhotoNames
                numLikes = 0,
                isLiked = false,
                comments = mutableListOf()
            )

            Post.postListAdmin.add(0, newPost)
            Log.d(TAG, "Generic post created with ${selectedPhotos.size} photos")
            Toast.makeText(context, "📤 Post generico pubblicato!", Toast.LENGTH_SHORT).show()

            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                if (isAdded) {
                    val singlePostFragment = SinglePostFragment.newInstance(newPost)
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, singlePostFragment)
                        .addToBackStack(null)
                        .commit()
                }
            }, 2000)

        } catch (e: Exception) {
            Log.e(TAG, "Errore nella creazione del post generico", e)
            Toast.makeText(context, "Errore nella pubblicazione: ${e.message}", Toast.LENGTH_LONG).show()
            btnPublishPost.isEnabled = true
            btnPublishPost.text = "Pubblica Post"
        }
    }

    // ADAPTER CORRETTO - CARICA LE IMMAGINI REALI
    private class PhotosAdapter(
        private val photos: MutableList<Uri>,
        private val onRemoveClick: (Int) -> Unit
    ) : RecyclerView.Adapter<PhotosAdapter.PhotoViewHolder>() {

        class PhotoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val imageView: ImageView = view.findViewById(R.id.imageViewPhoto)
            val btnRemove: ImageView = view.findViewById(R.id.btnRemovePhoto)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_single_photo, parent, false)
            return PhotoViewHolder(view)
        }

        override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
            val photoUri = photos[position]
            Log.d("PhotosAdapter", "Binding photo at position $position: $photoUri")

            try {
                // CORREZIONE: CARICA L'URI REALE INVECE DELL'IMMAGINE DI DEFAULT
                holder.imageView.setImageURI(photoUri)
                holder.imageView.scaleType = ImageView.ScaleType.CENTER_CROP

                // FALLBACK: Se l'URI non viene caricato correttamente
                holder.imageView.post {
                    if (holder.imageView.drawable == null) {
                        // Prova a caricare usando ContentResolver
                        try {
                            val context = holder.itemView.context
                            val inputStream = context.contentResolver.openInputStream(photoUri)
                            val bitmap = BitmapFactory.decodeStream(inputStream)
                            inputStream?.close()

                            if (bitmap != null) {
                                holder.imageView.setImageBitmap(bitmap)
                            } else {
                                // Solo se tutto fallisce, usa l'immagine di default
                                holder.imageView.setImageResource(R.drawable.img_nunu_pic)
                                Log.w("PhotosAdapter", "Failed to load URI, using default image")
                            }
                        } catch (e: Exception) {
                            Log.e("PhotosAdapter", "Error loading image", e)
                            holder.imageView.setImageResource(R.drawable.img_nunu_pic)
                        }
                    }
                }

            } catch (e: Exception) {
                Log.e("PhotosAdapter", "Error setting image", e)
                holder.imageView.setImageResource(R.drawable.img_nunu_pic)
            }

            holder.btnRemove.setOnClickListener {
                onRemoveClick(position)
            }
        }

        override fun getItemCount() = photos.size
    }
    // Listener per validazione input
    private val textWatcher = object : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: android.text.Editable?) {
            updatePublishButtonState()
            if (s?.isNotEmpty() == true) {
                editTextTitle.error = null
            }
        }
    }

    override fun onResume() {
        super.onResume()
        editTextTitle.addTextChangedListener(textWatcher)
    }

    override fun onPause() {
        super.onPause()
        editTextTitle.removeTextChangedListener(textWatcher)
    }


    override fun onDestroyView() {
        super.onDestroyView()
        isRequestingPermissions = false

        // Pulisci il bitmap per evitare memory leak
        currentRouteBitmap?.recycle()
        currentRouteBitmap = null
        tempRouteBitmap?.recycle()
        tempRouteBitmap = null
    }
}
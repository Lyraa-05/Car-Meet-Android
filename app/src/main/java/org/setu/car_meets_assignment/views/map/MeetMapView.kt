package org.setu.car_meets_assignment.views.map

import android.Manifest
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import com.google.android.material.floatingactionbutton.FloatingActionButton
import org.setu.car_meets_assignment.R
import org.setu.car_meets_assignment.models.CarmeetModel

// View: draws the map and info panel, and passes user actions to the presenter
class MeetMapView : AppCompatActivity() {

    private lateinit var presenter: MeetMapPresenter
    private lateinit var mapView: MapView

    private lateinit var txtTitle: TextView
    private lateinit var txtDescription: TextView
    private lateinit var txtDate: TextView
    private lateinit var txtEmpty: TextView
    private lateinit var imgMeet: ImageView
    private lateinit var editButton: Button
    private lateinit var shareButton: Button

    // Markers we added, so they can be removed when the meets are redrawn
    private val meetMarkers = mutableListOf<Marker>()

    // Blue "you are here" dot, created once location permission is allowed
    private var myLocationOverlay: MyLocationNewOverlay? = null

    // Shows Android's "Allow location?" dialog and passes the answer to the presenter
    private val locationPermissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            presenter.doLocationPermissionResult(results.values.any { it })
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map_list)

        // Keep content clear of the status bar and the navigation buttons (Android 15+ draws edge-to-edge)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mapListRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        supportActionBar?.hide()

        // Initialise views
        mapView = findViewById(R.id.mapList)
        txtTitle = findViewById(R.id.mapTitleText)
        txtDescription = findViewById(R.id.mapDescText)
        txtDate = findViewById(R.id.mapDateText)
        txtEmpty = findViewById(R.id.mapEmptyText)
        imgMeet = findViewById(R.id.mapImageView)
        editButton = findViewById(R.id.editMeetButton)
        shareButton = findViewById(R.id.shareMeetButton)

        // Configure OpenStreetMap
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.overlays.add(CopyrightOverlay(this))

        presenter = MeetMapPresenter(this)

        editButton.setOnClickListener { presenter.doEditSelected() }
        shareButton.setOnClickListener { presenter.doShareSelected() }
        findViewById<Button>(R.id.mapBackButton).setOnClickListener { presenter.doBack() }
        findViewById<FloatingActionButton>(R.id.myLocationButton).setOnClickListener {
            presenter.doShowMyLocation()
        }

        findViewById<SearchView>(R.id.mapSearch).setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {
                override fun onQueryTextChange(newText: String?): Boolean {
                    presenter.doSearch(newText.orEmpty())
                    return true
                }

                override fun onQueryTextSubmit(query: String?): Boolean {
                    presenter.doSearch(query.orEmpty())
                    return true
                }
            }
        )

        presenter.doStartLocation()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
        myLocationOverlay?.enableMyLocation()
        // Reload so edits made on the add/edit screen show up
        presenter.doLoadMeets()
    }

    override fun onPause() {
        // Stop location updates while the screen isn't visible (saves battery)
        myLocationOverlay?.disableMyLocation()
        mapView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        mapView.onDetach()
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onLowMemory() {
        super.onLowMemory()
        mapView.tileProvider.clearTileCache()
        mapView.invalidate()
    }

    // Called by the presenter

    fun showMarkers(meets: List<CarmeetModel>) {
        mapView.overlays.removeAll(meetMarkers)
        meetMarkers.clear()

        meets.forEach { meet ->
            val marker = Marker(mapView).apply {
                position = GeoPoint(meet.x, meet.y)
                title = meet.title
                snippet = meet.description
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                icon = ContextCompat.getDrawable(this@MeetMapView, R.drawable.marker_car)

                // true consumes the click so the default info window doesn't open
                setOnMarkerClickListener { _, _ ->
                    presenter.doSelectMeet(meet)
                    true
                }
            }
            meetMarkers.add(marker)
            mapView.overlays.add(marker)
        }

        mapView.invalidate()
    }

    fun showEmptyMessage(message: String) {
        txtEmpty.text = message
        txtEmpty.visibility = View.VISIBLE
    }

    fun hideEmptyMessage() {
        txtEmpty.visibility = View.GONE
    }

    fun zoomToMeets(meets: List<CarmeetModel>) {
        val points = meets.map { GeoPoint(it.x, it.y) }

        when {
            points.isEmpty() -> {
                // Default view (same start point as the map picker)
                mapView.controller.setZoom(12.0)
                mapView.controller.setCenter(GeoPoint(52.245954, -7.139539))
            }

            points.distinct().size == 1 -> {
                mapView.controller.setZoom(15.0)
                mapView.controller.setCenter(points.first())
            }

            else -> {
                // Wait until the map has a size, otherwise the zoom is wrong
                val box = BoundingBox.fromGeoPoints(points)
                mapView.post {
                    mapView.zoomToBoundingBox(box.increaseByScale(1.3f), false)
                }
            }
        }
    }

    fun showMeet(meet: CarmeetModel) {
        txtTitle.text = meet.title
        txtDescription.text = meet.description
        txtDate.text = if (meet.date.isNotBlank()) "Date: ${meet.date}" else ""

        if (meet.imageUri != null) {
            imgMeet.setImageURI(Uri.parse(meet.imageUri))
        } else {
            imgMeet.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        editButton.isEnabled = true
        shareButton.isEnabled = true
    }

    fun clearMeet() {
        txtTitle.text = "Tap a marker to see its details"
        txtDescription.text = ""
        txtDate.text = ""
        imgMeet.setImageResource(android.R.drawable.ic_menu_gallery)

        editButton.isEnabled = false
        shareButton.isEnabled = false
    }

    fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    fun hasLocationPermission(): Boolean =
        hasPermission(Manifest.permission.ACCESS_FINE_LOCATION) ||
            hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION)

    fun requestLocationPermission() {
        locationPermissionRequest.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    // Adds the "you are here" dot to the map and starts location updates
    fun showMyLocation() {
        val overlay = myLocationOverlay ?: run {
            val provider = GpsMyLocationProvider(this)
            // With only "approximate" location allowed, GPS can't be used, so use the network instead
            if (!hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
                provider.clearLocationSources()
                provider.addLocationSource(LocationManager.NETWORK_PROVIDER)
            }
            MyLocationNewOverlay(provider, mapView).also {
                mapView.overlays.add(it)
                myLocationOverlay = it
            }
        }
        overlay.enableMyLocation()
        mapView.invalidate()
    }

    // Moves the map to the user's location, waiting for the first location fix if needed
    fun centreOnMyLocation() {
        val overlay = myLocationOverlay ?: return
        val here = overlay.myLocation

        if (here != null) {
            mapView.controller.setZoom(16.0)
            mapView.controller.animateTo(here)
        } else {
            showMessage("Finding your location...")
            overlay.runOnFirstFix {
                runOnUiThread {
                    overlay.myLocation?.let {
                        mapView.controller.setZoom(16.0)
                        mapView.controller.animateTo(it)
                    }
                }
            }
        }
    }

    private fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
}

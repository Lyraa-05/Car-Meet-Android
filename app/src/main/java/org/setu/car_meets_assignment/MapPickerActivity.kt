package org.setu.car_meets_assignment

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Bundle
import android.widget.Button
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

class MapPickerActivity : AppCompatActivity() {
    private lateinit var map: MapView
    private var selectedPoint: GeoPoint? = null
    private var marker: Marker? = null
    private var markerTitle: String = "Selected location"
    private var editingId: Long = -1L

    // True once the user taps the map, so a late location fix doesn't move their pin
    private var userPicked = false
    private var myLocationOverlay: MyLocationNewOverlay? = null

    // Asks "Allow location?" and starts from the user's location if they allow it
    private val locationPermissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            if (results.values.any { it }) useMyLocation()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map_picker)

        // Keep content clear of the status bar and the navigation buttons (Android 15+ draws edge-to-edge)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mapPickerRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)

        val lat = intent.getDoubleExtra("latitude", 52.245954)
        val lon = intent.getDoubleExtra("longitude", -7.139539)
        val start = GeoPoint(lat, lon)

        intent.getStringExtra("title")
            ?.takeIf { it.isNotBlank() }
            ?.let { markerTitle = it }
        editingId = intent.getLongExtra("id", -1L)

        map.controller.setZoom(18.0)
        map.controller.setCenter(start)
        setSelectedPoint(start)
        showExistingMarkers()
        val receiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(point: GeoPoint): Boolean {
                userPicked = true
                setSelectedPoint(point)
                return true
            }

            override fun longPressHelper(point: GeoPoint): Boolean {
                userPicked = true
                setSelectedPoint(point)
                return true
            }
        }
        // Index 0 so taps on markers still open their info windows
        map.overlays.add(0, MapEventsOverlay(receiver))

        // New car meet (no coordinates passed in): start at the user's location if possible
        if (!intent.hasExtra("latitude")) {
            if (hasLocationPermission()) {
                useMyLocation()
            } else {
                locationPermissionRequest.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }

        findViewById<Button>(R.id.confirmLocationButton).setOnClickListener {
            val point = selectedPoint ?: return@setOnClickListener
            val result = intent
                .putExtra("latitude", point.latitude)
                .putExtra("longitude", point.longitude)

            setResult(Activity.RESULT_OK, result)
            finish()
        }
    }

    private fun setSelectedPoint(point: GeoPoint) {
        selectedPoint = point

        if (marker == null) {
            marker = Marker(map).apply {
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                // Custom blue pin so the selected location stands out
                icon = ContextCompat.getDrawable(
                    this@MapPickerActivity,
                    R.drawable.ic_marker_selected
                )
            }
            map.overlays.add(marker)
        }

        marker?.position = point
        marker?.title = markerTitle
        map.invalidate()
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
        myLocationOverlay?.enableMyLocation()
    }

    override fun onPause() {
        // Stop location updates while the screen isn't visible (saves battery)
        myLocationOverlay?.disableMyLocation()
        map.onPause()
        super.onPause()
    }

    // Shows the "you are here" dot and moves the pin to the user's location
    private fun useMyLocation() {
        val provider = GpsMyLocationProvider(this)
        // With only "approximate" location allowed, GPS can't be used, so use the network instead
        if (!hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
            provider.clearLocationSources()
            provider.addLocationSource(LocationManager.NETWORK_PROVIDER)
        }

        val overlay = MyLocationNewOverlay(provider, map)
        map.overlays.add(overlay)
        overlay.enableMyLocation()
        myLocationOverlay = overlay

        // Use the last known location straight away; otherwise wait for the first fix
        val lastKnown = lastKnownLocation()
        if (lastKnown != null) {
            moveStartTo(lastKnown)
        } else {
            overlay.runOnFirstFix {
                runOnUiThread {
                    if (!isFinishing && !isDestroyed) overlay.myLocation?.let { moveStartTo(GeoPoint(it)) }
                }
            }
        }
    }

    private fun moveStartTo(point: GeoPoint) {
        if (userPicked) return
        map.controller.setCenter(point)
        setSelectedPoint(point)
    }

    // Most recent location the phone already knows about (from any enabled provider)
    @SuppressLint("MissingPermission")
    private fun lastKnownLocation(): GeoPoint? {
        val locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        return locationManager.getProviders(true)
            .mapNotNull { provider ->
                try {
                    locationManager.getLastKnownLocation(provider)
                } catch (e: SecurityException) {
                    null
                }
            }
            .maxByOrNull { it.time }
            ?.let { GeoPoint(it.latitude, it.longitude) }
    }

    private fun hasLocationPermission(): Boolean =
        hasPermission(Manifest.permission.ACCESS_FINE_LOCATION) ||
            hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION)

    private fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

    private fun showExistingMarkers() {
        val placemarks = AppData.carMeets.findAll()

        placemarks
            .filter { it.id != editingId } // the selected marker already shows this one
            .forEach { placemark ->
            val point = GeoPoint(
                placemark.x, // latitude
                placemark.y  // longitude
            )

            val marker = Marker(map).apply {
                position = point
                title = placemark.title
                snippet = placemark.description
                setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
                )
                icon = ContextCompat.getDrawable(this@MapPickerActivity,R.drawable.marker_car)
            }

            map.overlays.add(marker)
        }

        map.invalidate()
    }
}

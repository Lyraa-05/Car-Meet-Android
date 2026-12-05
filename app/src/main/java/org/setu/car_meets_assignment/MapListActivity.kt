package org.setu.car_meets_assignment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import org.setu.car_meets_assignment.models.CarmeetModel

class MapListActivity : AppCompatActivity() {

    private lateinit var mapView: MapView

    private lateinit var txtTitle: TextView
    private lateinit var txtDescription: TextView
    private lateinit var txtDate: TextView
    private lateinit var txtEmpty: TextView
    private lateinit var imgMeet: ImageView
    private lateinit var editButton: Button

    // Markers we added, so they can be removed when the list is reloaded
    private val meetMarkers = mutableListOf<Marker>()
    private var selectedMeetId: Long? = null
    private var hasZoomed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map_list)
        supportActionBar?.hide()

        // Initialise views
        mapView = findViewById(R.id.mapList)
        txtTitle = findViewById(R.id.mapTitleText)
        txtDescription = findViewById(R.id.mapDescText)
        txtDate = findViewById(R.id.mapDateText)
        txtEmpty = findViewById(R.id.mapEmptyText)
        imgMeet = findViewById(R.id.mapImageView)
        editButton = findViewById(R.id.editMeetButton)

        // Configure OpenStreetMap
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.overlays.add(CopyrightOverlay(this))

        editButton.setOnClickListener {
            val id = selectedMeetId ?: return@setOnClickListener
            startActivity(
                Intent(this, AddEditActivity::class.java)
                    .putExtra("id", id)
            )
        }

        findViewById<Button>(R.id.mapBackButton).setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
        // Reload every time so edits made in AddEditActivity show up
        loadMarkers()
    }

    override fun onPause() {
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

    private fun loadMarkers() {
        val meets = AppData.carMeets.findAll()

        mapView.overlays.removeAll(meetMarkers)
        meetMarkers.clear()

        meets.forEach { meet ->
            val marker = Marker(mapView).apply {
                position = GeoPoint(meet.x, meet.y)
                title = meet.title
                snippet = meet.description
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

                // Show the meet in the info panel; true consumes the click
                setOnMarkerClickListener { _, _ ->
                    displayMeet(meet)
                    true
                }
            }
            meetMarkers.add(marker)
            mapView.overlays.add(marker)
        }

        txtEmpty.visibility = if (meets.isEmpty()) View.VISIBLE else View.GONE

        // Keep the selected meet in the panel if it still exists (it may have been edited or deleted)
        val selected = meets.find { it.id == selectedMeetId }
        if (selected != null) displayMeet(selected) else clearPanel()

        // Only zoom on first load so returning from an edit keeps the current view
        if (!hasZoomed) {
            zoomToMeets(meets)
            hasZoomed = true
        }
        mapView.invalidate()
    }

    private fun zoomToMeets(meets: List<CarmeetModel>) {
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

    private fun displayMeet(meet: CarmeetModel) {
        selectedMeetId = meet.id

        txtTitle.text = meet.title
        txtDescription.text = meet.description
        txtDate.text = if (meet.date.isNotBlank()) "Date: ${meet.date}" else ""

        if (meet.imageUri != null) {
            imgMeet.setImageURI(Uri.parse(meet.imageUri))
        } else {
            imgMeet.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        editButton.isEnabled = true
    }

    private fun clearPanel() {
        selectedMeetId = null

        txtTitle.text = "Tap a marker to see its details"
        txtDescription.text = ""
        txtDate.text = ""
        imgMeet.setImageResource(android.R.drawable.ic_menu_gallery)

        editButton.isEnabled = false
    }
}

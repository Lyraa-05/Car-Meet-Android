package org.setu.car_meets_assignment.views.map

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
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
        shareButton = findViewById(R.id.shareMeetButton)

        // Configure OpenStreetMap
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.overlays.add(CopyrightOverlay(this))

        presenter = MeetMapPresenter(this)

        editButton.setOnClickListener { presenter.doEditSelected() }
        shareButton.setOnClickListener { presenter.doShareSelected() }
        findViewById<Button>(R.id.mapBackButton).setOnClickListener { presenter.doBack() }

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
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
        // Reload so edits made on the add/edit screen show up
        presenter.doLoadMeets()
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
}

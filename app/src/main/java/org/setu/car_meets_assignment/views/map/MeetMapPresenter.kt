package org.setu.car_meets_assignment.views.map

import android.content.Intent
import org.setu.car_meets_assignment.AddEditActivity
import org.setu.car_meets_assignment.helpers.shareMeet
import org.setu.car_meets_assignment.models.CarmeetModel

// Presenter: works with the model, keeps track of the selected meet and
// the search text, and tells the view what to show
class MeetMapPresenter(private val view: MeetMapView) {

    private val carMeets = AppData.carMeets
    private var selectedMeetId: Long? = null
    private var hasZoomed = false
    private var query = ""

    fun doLoadMeets() {
        val meets = showMatchingMeets()

        // Only zoom on first load so returning from an edit keeps the current view
        if (!hasZoomed) {
            view.zoomToMeets(meets)
            hasZoomed = true
        }
    }

    fun doSearch(text: String) {
        query = text
        val meets = showMatchingMeets()

        // Zoom to the results so the user can see them
        if (meets.isNotEmpty()) view.zoomToMeets(meets)
    }

    fun doSelectMeet(meet: CarmeetModel) {
        selectedMeetId = meet.id
        view.showMeet(meet)
    }

    fun doEditSelected() {
        val id = selectedMeetId ?: return
        val intent = Intent(view, AddEditActivity::class.java)
            .putExtra("id", id)
        view.startActivity(intent)
    }

    fun doShareSelected() {
        val meet = selectedMeetId?.let { carMeets.findOnebyID(it) } ?: return
        shareMeet(view, meet)
    }

    fun doBack() {
        view.finish()
    }

    // Shows the markers matching the current search and updates the panel
    private fun showMatchingMeets(): List<CarmeetModel> {
        val meets = carMeets.search(query)
        view.showMarkers(meets)

        when {
            carMeets.findAll().isEmpty() -> view.showEmptyMessage("No car meets yet. Add one to see it on the map.")
            meets.isEmpty() -> view.showEmptyMessage("No car meets match \"$query\"")
            else -> view.hideEmptyMessage()
        }

        // Keep the selected meet in the panel if it's still shown (it may have been edited, deleted or filtered out)
        val selected = meets.find { it.id == selectedMeetId }
        if (selected != null) {
            view.showMeet(selected)
        } else {
            selectedMeetId = null
            view.clearMeet()
        }

        return meets
    }
}

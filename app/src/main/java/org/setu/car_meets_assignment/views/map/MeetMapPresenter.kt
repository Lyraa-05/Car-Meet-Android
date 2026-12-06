package org.setu.car_meets_assignment.views.map

import android.content.Intent
import org.setu.car_meets_assignment.AddEditActivity
import org.setu.car_meets_assignment.models.CarmeetModel

// Presenter: works with the model, keeps track of the selected meet
// and tells the view what to show
class MeetMapPresenter(private val view: MeetMapView) {

    private val carMeets = AppData.carMeets
    private var selectedMeetId: Long? = null
    private var hasZoomed = false

    fun doLoadMeets() {
        val meets = carMeets.findAll()
        view.showMarkers(meets)

        // Keep the selected meet in the panel if it still exists (it may have been edited or deleted)
        val selected = meets.find { it.id == selectedMeetId }
        if (selected != null) {
            view.showMeet(selected)
        } else {
            selectedMeetId = null
            view.clearMeet()
        }

        // Only zoom on first load so returning from an edit keeps the current view
        if (!hasZoomed) {
            view.zoomToMeets(meets)
            hasZoomed = true
        }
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

    fun doBack() {
        view.finish()
    }
}

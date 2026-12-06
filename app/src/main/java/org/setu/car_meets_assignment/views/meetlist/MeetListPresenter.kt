package org.setu.car_meets_assignment.views.meetlist

import android.content.Intent
import org.setu.car_meets_assignment.AddEditActivity
import org.setu.car_meets_assignment.MainActivity
import org.setu.car_meets_assignment.helpers.shareMeet
import org.setu.car_meets_assignment.models.CarmeetModel

// Presenter: works with the model and tells the view what to show
class MeetListPresenter(private val view: MeetListView) {

    private val carMeets = AppData.carMeets
    private var query = ""

    fun doLoadMeets() {
        val meets = carMeets.search(query)
        view.showMeets(meets)

        when {
            carMeets.findAll().isEmpty() -> view.showEmptyMessage("No car meets yet. Add one from the main menu.")
            meets.isEmpty() -> view.showEmptyMessage("No car meets match \"$query\"")
            else -> view.hideEmptyMessage()
        }
    }

    fun doSearch(text: String) {
        query = text
        doLoadMeets()
    }

    fun doEditMeet(meet: CarmeetModel) {
        val intent = Intent(view, AddEditActivity::class.java)
            .putExtra("id", meet.id)
        view.startActivity(intent)
    }

    fun doShareMeet(meet: CarmeetModel) {
        shareMeet(view, meet)
    }

    fun doRequestDelete(meet: CarmeetModel) {
        view.showDeleteConfirmation(meet)
    }

    fun doDelete(meet: CarmeetModel) {
        carMeets.delete(meet.id)
        doLoadMeets()
    }

    fun doReturnToMenu() {
        view.startActivity(Intent(view, MainActivity::class.java))
    }
}

package org.setu.car_meets_assignment.views.meetlist

import android.content.Intent
import org.setu.car_meets_assignment.AddEditActivity
import org.setu.car_meets_assignment.MainActivity
import org.setu.car_meets_assignment.models.CarmeetModel

// Presenter: works with the model and tells the view what to show
class MeetListPresenter(private val view: MeetListView) {

    private val carMeets = AppData.carMeets

    fun doLoadMeets() {
        view.showMeets(carMeets.findAll())
    }

    fun doEditMeet(meet: CarmeetModel) {
        val intent = Intent(view, AddEditActivity::class.java)
            .putExtra("id", meet.id)
        view.startActivity(intent)
    }

    fun doRequestDelete(meet: CarmeetModel) {
        view.showDeleteConfirmation(meet)
    }

    fun doDelete(meet: CarmeetModel) {
        carMeets.delete(meet.id)
        view.showMeets(carMeets.findAll())
    }

    fun doReturnToMenu() {
        view.startActivity(Intent(view, MainActivity::class.java))
    }
}

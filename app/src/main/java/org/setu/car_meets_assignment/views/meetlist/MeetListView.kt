package org.setu.car_meets_assignment.views.meetlist

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.setu.car_meets_assignment.OnMeetListener
import org.setu.car_meets_assignment.R
import org.setu.car_meets_assignment.models.CarmeetModel

// View: sets up the screen and passes every user action to the presenter
class MeetListView : AppCompatActivity() {

    private lateinit var presenter: MeetListPresenter
    private lateinit var adapter: CarMeetAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meet_list)
        supportActionBar?.hide()

        presenter = MeetListPresenter(this)

        adapter = CarMeetAdapter(
            meets = emptyList(),
            listener = object : OnMeetListener {
                override fun onMeetClick(meet: CarmeetModel) {
                    presenter.doEditMeet(meet)
                }

                override fun onMeetLongClick(meet: CarmeetModel): Boolean {
                    presenter.doRequestDelete(meet)
                    return true
                }
            }
        )

        val recyclerView = findViewById<RecyclerView>(R.id.meetsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<ImageView>(R.id.returnButton).setOnClickListener {
            presenter.doReturnToMenu()
        }
    }

    override fun onResume() {
        super.onResume()
        // Reload so changes made on the add/edit screen show up
        presenter.doLoadMeets()
    }

    // Called by the presenter

    fun showMeets(meets: List<CarmeetModel>) {
        adapter.updateMeets(meets)
    }

    fun showDeleteConfirmation(meet: CarmeetModel) {
        AlertDialog.Builder(this)
            .setTitle("Delete Car Meet")
            .setMessage("Are you sure you want to delete '${meet.title}'?")
            .setPositiveButton("Delete") { dialog, _ ->
                presenter.doDelete(meet)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}

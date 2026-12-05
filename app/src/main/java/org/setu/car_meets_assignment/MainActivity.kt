package org.setu.car_meets_assignment

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.content.Intent

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainMenu)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val viewMeetsButton =
            findViewById<Button>(R.id.viewMeetsButton)

        val addMarkButton =
            findViewById<Button>(R.id.addMeetButton)

        viewMeetsButton.setOnClickListener {
            startActivity(
                Intent(this, MeetListActivity::class.java)
            )
        }

        addMarkButton.setOnClickListener {
            startActivity(
                Intent(this, AddEditActivity::class.java)
            )
        }

        findViewById<Button>(R.id.mapMeetsButton).setOnClickListener {
            startActivity(
                Intent(this, MapListActivity::class.java)
            )
        }
        AppData.initialize(this)
    }
}

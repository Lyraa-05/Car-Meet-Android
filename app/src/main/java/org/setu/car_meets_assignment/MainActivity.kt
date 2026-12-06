package org.setu.car_meets_assignment

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.content.Intent
import org.setu.car_meets_assignment.views.map.MeetMapView
import org.setu.car_meets_assignment.views.meetlist.MeetListView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Show the splash screen while the app starts (must be before super.onCreate)
        installSplashScreen()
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
                Intent(this, MeetListView::class.java)
            )
        }

        addMarkButton.setOnClickListener {
            startActivity(
                Intent(this, AddEditActivity::class.java)
            )
        }

        findViewById<Button>(R.id.mapMeetsButton).setOnClickListener {
            startActivity(
                Intent(this, MeetMapView::class.java)
            )
        }
        AppData.initialize(this)
    }
}

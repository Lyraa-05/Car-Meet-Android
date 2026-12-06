package org.setu.car_meets_assignment

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import com.google.android.material.switchmaterial.SwitchMaterial
import org.setu.car_meets_assignment.views.map.MeetMapView
import org.setu.car_meets_assignment.views.meetlist.MeetListView

class MainActivity : AppCompatActivity() {

    private val prefsName = "settings"
    private val darkModeKey = "dark_mode"

    // Runs before onCreate, before the screen's light/dark resources are set up,
    // so the first screen is drawn in the right mode
    override fun attachBaseContext(newBase: Context) {
        applySavedTheme(newBase)
        super.attachBaseContext(newBase)
    }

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

        // Show the current mode, then switch the app when toggled (the screen redraws itself)
        val darkModeSwitch = findViewById<SwitchMaterial>(R.id.darkModeSwitch)
        darkModeSwitch.isChecked = isDarkMode()
        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            // Ignore if nothing would change, so the app can't keep switching back and forth
            if (isChecked != isDarkMode()) setDarkMode(isChecked)
        }

        AppData.initialize(this)
    }

    // Applies the saved light/dark choice. If the user never chose, the app follows the phone's setting.
    private fun applySavedTheme(context: Context) {
        val prefs = context.getSharedPreferences(prefsName, MODE_PRIVATE)

        val mode = when {
            !prefs.contains(darkModeKey) -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            prefs.getBoolean(darkModeKey, false) -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_NO
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    // Saves the choice and switches the whole app straight away
    private fun setDarkMode(enabled: Boolean) {
        getSharedPreferences(prefsName, MODE_PRIVATE)
            .edit()
            .putBoolean(darkModeKey, enabled)
            .apply()

        AppCompatDelegate.setDefaultNightMode(
            if (enabled) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }

    // True if the app is currently showing dark mode (from the user's choice or the phone's setting)
    private fun isDarkMode(): Boolean {
        val nightMask = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return nightMask == Configuration.UI_MODE_NIGHT_YES
    }
}

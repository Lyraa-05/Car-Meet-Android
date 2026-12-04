
package org.setu.car_meets_assignment

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.net.Uri
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import org.setu.car_meets_assignment.models.CarmeetModel
import java.util.Calendar
import java.util.Locale


class AddEditActivity : AppCompatActivity() {

    private lateinit var titleInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var xInput: EditText
    private lateinit var yInput: EditText
    private lateinit var dateInput: EditText
    private lateinit var formTitle: TextView

    private var editingId: Long? = null

    private lateinit var imagePreview: ImageView
    private var selectedImageUri: Uri? = null

    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) {
                // Keep access to the document URI for later use, when supported.
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Some providers may not grant persistable access.
                }

                selectedImageUri = uri
                imagePreview.setImageURI(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit)

        titleInput = findViewById(R.id.titleInput)
        descriptionInput = findViewById(R.id.descriptionInput)
        xInput = findViewById(R.id.xInput)
        yInput = findViewById(R.id.yInput)
        dateInput = findViewById(R.id.dateInput)
        formTitle = findViewById(R.id.formTitle)

        findViewById<Button>(R.id.saveButton).setOnClickListener {
            saveCarMeet()
        }

        findViewById<Button>(R.id.cancelButton).setOnClickListener {
            finish()
        }

        dateInput.setOnClickListener {
            showDatePicker()
        }

        val mapPicker =
            registerForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    val data = result.data ?: return@registerForActivityResult
                    selectedLatitude = data.getDoubleExtra("latitude", 0.0)
                    selectedLongitude = data.getDoubleExtra("longitude", 0.0)

                    selectedLatitude?.let {
                        xInput.setText(it.toString())
                    }

                    selectedLongitude?.let {
                        yInput.setText(it.toString())
                    }
                }
            }


        imagePreview = findViewById(R.id.imagePreview)
        findViewById<Button>(R.id.imagePickButton).setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        val id = intent.getLongExtra("id", -1L)
        editingId = if (id == -1L) null else id

        if (editingId != null) {
            formTitle.text = "Edit Car Meet"
            loadExistingCarMeet(editingId!!)
        } else {
            formTitle.text = "Add Car Meet"
        }

        findViewById<Button>(R.id.mapButton).setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java)

            // Start the map at the coordinates already in the form (if valid)
            val lat = xInput.text.toString().trim().toDoubleOrNull()
            val lon = yInput.text.toString().trim().toDoubleOrNull()
            if (lat != null && lon != null) {
                intent.putExtra("latitude", lat)
                intent.putExtra("longitude", lon)
            }

            // Pass the title so the marker can show it
            intent.putExtra("title", titleInput.text.toString().trim())

            // Pass the id so the map doesn't draw this meet twice
            editingId?.let { intent.putExtra("id", it) }

            mapPicker.launch(intent)
        }

    }


    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        val existingDate = dateInput.text.toString().trim()

        if (existingDate.isNotEmpty()) {
            try {
                val parts = existingDate.split("/")
                require(parts.size == 3)

                val day = parts[0].toInt()
                val month = parts[1].toInt()
                val year = parts[2].toInt()

                calendar.set(year, month - 1, day) // calendar num 0 - 11 months

                require(calendar.get(Calendar.YEAR) == year)
                require(calendar.get(Calendar.MONTH) == month - 1)
                require(calendar.get(Calendar.DAY_OF_MONTH) == day)
            } catch (_: Exception) {
                calendar.timeInMillis = System.currentTimeMillis()
            }
        }

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                dateInput.setText(
                    String.format(
                        Locale.UK,
                        "%02d/%02d/%04d",
                        dayOfMonth,
                        month + 1,
                        year
                    )
                )
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun loadExistingCarMeet(id: Long) {
        val cmeet = AppData.carMeets.findOnebyID(id)

        if (cmeet == null) {
            Toast.makeText(
                this,
                "Car meet not found",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        titleInput.setText(cmeet.title)
        descriptionInput.setText(cmeet.description)
        xInput.setText(cmeet.x.toString())
        yInput.setText(cmeet.y.toString())
        dateInput.setText(cmeet.date)

        selectedImageUri = cmeet.imageUri?.let { Uri.parse(it) }

        if (selectedImageUri != null) {
            imagePreview.setImageURI(selectedImageUri)
        } else {
            imagePreview.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun saveCarMeet() {
        val title = titleInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()
        val date = dateInput.text.toString().trim()

        if (title.isEmpty()) {
            titleInput.error = "Title is required"
            return
        }

        val x = xInput.text.toString().trim().toDoubleOrNull()
        if (x == null) {
            xInput.error = "Enter a valid latitude"
            return
        }

        val y = yInput.text.toString().trim().toDoubleOrNull()
        if (y == null) {
            yInput.error = "Enter a valid longitude"
            return
        }

        if (date.isEmpty()) {
            dateInput.error = "Please select a date"
            return
        }

        val cmeet = CarmeetModel(
            id = editingId ?: 0L,
            title = title,
            description = description,
            x = x,
            y = y,
            date = date,
            imageUri = selectedImageUri?.toString()
        )

        try {
            cmeet.validate()
        } catch (e: IllegalArgumentException) {
            Toast.makeText(
                this,
                e.message ?: "Please check the entered values.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (editingId == null) {
            AppData.carMeets.create(cmeet)

            Toast.makeText(
                this,
                "Car meet created",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            AppData.carMeets.update(cmeet)

            Toast.makeText(
                this,
                "Car meet updated",
                Toast.LENGTH_SHORT
            ).show()
        }

        finish()
    }
}

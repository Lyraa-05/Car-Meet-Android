package org.setu.car_meets_assignment.helpers

import android.app.Activity
import android.content.Intent
import org.setu.car_meets_assignment.models.CarmeetModel

// Text sent when a car meet is shared, with a Google Maps link to its location
fun shareText(meet: CarmeetModel): String {
    val lines = mutableListOf(meet.title)

    if (meet.date.isNotBlank()) lines.add("Date: ${meet.date}")
    if (meet.description.isNotBlank()) lines.add(meet.description)
    lines.add("Location: https://www.google.com/maps/search/?api=1&query=${meet.x},${meet.y}")

    return lines.joinToString("\n")
}

// Opens the Android share menu (WhatsApp, Messages, email, ...) for a car meet
fun shareMeet(activity: Activity, meet: CarmeetModel) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, meet.title)
        putExtra(Intent.EXTRA_TEXT, shareText(meet))
    }
    activity.startActivity(Intent.createChooser(intent, "Share car meet"))
}

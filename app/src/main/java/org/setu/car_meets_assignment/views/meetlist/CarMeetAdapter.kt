package org.setu.car_meets_assignment.views.meetlist

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import org.setu.car_meets_assignment.OnMeetListener
import org.setu.car_meets_assignment.R
import org.setu.car_meets_assignment.models.CarmeetModel

class CarMeetAdapter(
    private var meets: List<CarmeetModel>,
    private val listener: OnMeetListener

) : RecyclerView.Adapter<CarMeetAdapter.MeetViewHolder>() {

    class MeetViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val cmeetImage: ImageView = itemView.findViewById(R.id.cmeetImage)
        val titleText: TextView =
            itemView.findViewById(R.id.titleText)

        val descriptionText: TextView =
            itemView.findViewById(R.id.descriptionText)

        val xText: TextView =
            itemView.findViewById(R.id.xText)

        val yText: TextView =
            itemView.findViewById(R.id.yText)

        val dateText: TextView =
            itemView.findViewById(R.id.dateText)

        val shareButton: Button =
            itemView.findViewById(R.id.shareButton)

    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MeetViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_car_meet,
                parent,
                false
            )

        return MeetViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: MeetViewHolder,
        position: Int
    ) {

        val meet = meets[position]

        holder.titleText.text =
            "${meet.id}: ${meet.title}"

        holder.descriptionText.text =
            meet.description

        holder.xText.text = "Latitude (x): ${meet.x}"

        holder.yText.text = "Longitude (y): ${meet.y}"

        holder.dateText.text = "Date: ${meet.date}"

        val imageUri = meet.imageUri?.let { Uri.parse(it) }

        if (imageUri != null) {
            holder.cmeetImage.setImageURI(imageUri)
        } else {
            holder.cmeetImage.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }

        holder.itemView.setOnClickListener {
            listener.onMeetClick(meet)
        }

        holder.itemView.setOnLongClickListener {
            listener.onMeetLongClick(meet)
        }

        holder.shareButton.setOnClickListener {
            listener.onMeetShare(meet)
        }

    }

    override fun getItemCount(): Int {
        return meets.size
    }

    fun updateMeets(newMeets: List<CarmeetModel>) {
        meets = newMeets
        notifyDataSetChanged()
    }
}

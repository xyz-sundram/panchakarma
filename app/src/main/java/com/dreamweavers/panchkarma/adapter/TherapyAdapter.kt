package com.dreamweavers.panchkarma.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dreamweavers.panchkarma.R
import com.dreamweavers.panchkarma.model.Therapy
import com.dreamweavers.panchkarma.model.TherapyStatus
import java.text.SimpleDateFormat
import java.util.Locale

class TherapyAdapter : ListAdapter<Therapy, TherapyAdapter.TherapyViewHolder>(TherapyDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TherapyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_therapy, parent, false)
        return TherapyViewHolder(view)
    }

    override fun onBindViewHolder(holder: TherapyViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class TherapyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: CardView = itemView.findViewById(R.id.cardTherapy)
        private val tvTherapyName: TextView = itemView.findViewById(R.id.tvTherapyName)
        private val tvTherapyStatus: TextView = itemView.findViewById(R.id.tvTherapyStatus)
        private val tvTherapyTime: TextView = itemView.findViewById(R.id.tvTherapyTime)
        private val tvTherapist: TextView = itemView.findViewById(R.id.tvTherapist)

        fun bind(therapy: Therapy) {
            tvTherapyName.text = therapy.name
            tvTherapist.text = "Therapist: ${therapy.therapist}"

            val timeFormat = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
            tvTherapyTime.text = timeFormat.format(therapy.scheduledTime)

            when (therapy.status) {
                TherapyStatus.COMPLETED -> {
                    tvTherapyStatus.text = "✅ Completed"
                    cardView.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.completed_bg)
                    )
                }
                TherapyStatus.ONGOING -> {
                    tvTherapyStatus.text = "🔄 Ongoing"
                    cardView.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.ongoing_bg)
                    )
                }
                TherapyStatus.UPCOMING -> {
                    tvTherapyStatus.text = "📅 Upcoming"
                    cardView.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.upcoming_bg)
                    )
                }
            }
        }
    }

    class TherapyDiffCallback : DiffUtil.ItemCallback<Therapy>() {
        override fun areItemsTheSame(oldItem: Therapy, newItem: Therapy): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Therapy, newItem: Therapy): Boolean {
            return oldItem == newItem
        }
    }
}
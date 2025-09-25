package com.dreamweavers.panchkarma.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dreamweavers.panchkarma.databinding.ItemTherapyCenterBinding
import com.dreamweavers.panchkarma.model.TherapyCenter

class TherapyCenterAdapter(
    private val onBookClicked: (TherapyCenter) -> Unit
) : ListAdapter<TherapyCenter, TherapyCenterAdapter.CenterViewHolder>(CenterDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CenterViewHolder {
        val binding = ItemTherapyCenterBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CenterViewHolder(binding, onBookClicked)
    }

    override fun onBindViewHolder(holder: CenterViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CenterViewHolder(
        private val binding: ItemTherapyCenterBinding,
        private val onBookClicked: (TherapyCenter) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(center: TherapyCenter) {
            binding.apply {
                tvCenterName.text = center.name
                tvLocation.text = center.location
                tvDistance.text = String.format("%.1f km away", center.distance)

                // Load the image using Glide
                if (center.imageResId != 0) {
                    // Load from drawable resource
                    Glide.with(ivCenterImage)
                        .load(center.imageResId)
                        .centerCrop()
                        .into(ivCenterImage)
                } else if (!center.imageUrl.isNullOrEmpty()) {
                    // Load from URL
                    Glide.with(ivCenterImage)
                        .load(center.imageUrl)
                        .centerCrop()
                        .into(ivCenterImage)
                }

                btnBookNow.setOnClickListener {
                    onBookClicked(center)
                }
            }
        }
    }

    private class CenterDiffCallback : DiffUtil.ItemCallback<TherapyCenter>() {
        override fun areItemsTheSame(oldItem: TherapyCenter, newItem: TherapyCenter): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: TherapyCenter, newItem: TherapyCenter): Boolean {
            return oldItem == newItem
        }
    }
}
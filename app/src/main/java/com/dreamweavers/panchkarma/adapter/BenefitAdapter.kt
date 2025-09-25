package com.dreamweavers.panchkarma.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dreamweavers.panchkarma.databinding.ItemBenefitBinding
import com.dreamweavers.panchkarma.model.Benefit

class BenefitAdapter : ListAdapter<Benefit, BenefitAdapter.BenefitViewHolder>(BenefitDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BenefitViewHolder {
        val binding = ItemBenefitBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BenefitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BenefitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class BenefitViewHolder(
        private val binding: ItemBenefitBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(benefit: Benefit) {
            binding.apply {
                tvBenefitTitle.text = benefit.title
                tvBenefitDescription.text = benefit.description
                ivBenefitIcon.setImageResource(benefit.iconResId)
            }
        }
    }

    private class BenefitDiffCallback : DiffUtil.ItemCallback<Benefit>() {
        override fun areItemsTheSame(oldItem: Benefit, newItem: Benefit): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Benefit, newItem: Benefit): Boolean {
            return oldItem == newItem
        }
    }
}
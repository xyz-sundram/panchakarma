package com.dreamweavers.panchkarma.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dreamweavers.panchkarma.databinding.ItemTestimonialBinding
import com.dreamweavers.panchkarma.model.Testimonial

class TestimonialAdapter : ListAdapter<Testimonial, TestimonialAdapter.TestimonialViewHolder>(TestimonialDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TestimonialViewHolder {
        val binding = ItemTestimonialBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TestimonialViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TestimonialViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class TestimonialViewHolder(
        private val binding: ItemTestimonialBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(testimonial: Testimonial) {
            binding.apply {
                tvTestimonialName.text = testimonial.name
                tvTestimonialDuration.text = "${testimonial.duration} days journey"
                tvTestimonialDescription.text = testimonial.description

                Glide.with(ivTestimonialImage)
                    .load(testimonial.imageUrl)
                    .centerCrop()
                    .into(ivTestimonialImage)
            }
        }
    }

    private class TestimonialDiffCallback : DiffUtil.ItemCallback<Testimonial>() {
        override fun areItemsTheSame(oldItem: Testimonial, newItem: Testimonial): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Testimonial, newItem: Testimonial): Boolean {
            return oldItem == newItem
        }
    }
}
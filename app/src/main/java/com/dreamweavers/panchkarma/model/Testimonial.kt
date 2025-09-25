package com.dreamweavers.panchkarma.model

data class Testimonial(
    val id: String,
    val name: String,
    val duration: Int,
    val description: String,
    val imageUrl: String? = null,  // URL for remote images
    val imageResId: Int = 0        // Resource ID for local drawables
)
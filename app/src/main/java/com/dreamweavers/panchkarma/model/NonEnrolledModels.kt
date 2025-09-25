package com.dreamweavers.panchkarma.model

data class Testimonial(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String,
    val duration: Int // duration in days
)

data class TherapyCenter(
    val id: String,
    val name: String,
    val location: String,
    val imageUrl: String,
    val rating: Float,
    val distance: Float // in kilometers
)

data class Benefit(
    val id: String,
    val title: String,
    val description: String,
    val iconResId: Int // resource ID for the icon
)
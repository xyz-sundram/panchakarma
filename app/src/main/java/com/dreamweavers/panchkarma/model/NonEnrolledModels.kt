package com.dreamweavers.panchkarma.model

data class TherapyCenter(
    val id: String,
    val name: String,
    val location: String,
    val imageUrl: String? = null,
    val imageResId: Int = 0,
    val rating: Float,
    val distance: Float // in kilometers
)

data class Benefit(
    val id: String,
    val title: String,
    val description: String,
    val iconResId: Int // resource ID for the icon
)
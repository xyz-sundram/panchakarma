package com.dreamweavers.panchkarma.core

import android.app.Activity
import android.content.Intent

object Navigator {
    fun toHome(activity: Activity, finish: Boolean = true) {
        val intent = Intent(activity, com.dreamweavers.panchkarma.HomeActivity::class.java)
        activity.startActivity(intent)
        if (finish) activity.finish()
    }

    fun toNonEnrolled(activity: Activity, finish: Boolean = true) {
        val intent = Intent(activity, com.dreamweavers.panchkarma.NonEnrolledUserHomeActivity::class.java)
        activity.startActivity(intent)
        if (finish) activity.finish()
    }
}



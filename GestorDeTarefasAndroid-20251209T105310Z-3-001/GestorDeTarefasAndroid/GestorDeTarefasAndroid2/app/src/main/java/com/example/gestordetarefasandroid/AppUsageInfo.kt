package com.example.gestordetarefasandroid

import android.graphics.drawable.Drawable

data class AppUsageInfo(
    val packageName: String,
    val appName: String,
    val appIcon: Drawable?,
    val totalTimeInForegroundMs: Long
)
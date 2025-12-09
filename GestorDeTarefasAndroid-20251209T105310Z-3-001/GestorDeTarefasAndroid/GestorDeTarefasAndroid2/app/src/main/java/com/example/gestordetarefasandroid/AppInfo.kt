package com.example.gestordetarefasandroid

import android.graphics.drawable.Drawable

/**
 * Data class para representar uma aplicação dentro de um ecrã.
 * O ícone (Drawable) não é seguro para passar entre atividades.
 */
data class AppInfo(
    val appName: String,
    val packageName: String,
    val icon: Drawable? // O ícone é carregado e usado apenas dentro do seu ecrã
) {
    var isSelected: Boolean = false
}
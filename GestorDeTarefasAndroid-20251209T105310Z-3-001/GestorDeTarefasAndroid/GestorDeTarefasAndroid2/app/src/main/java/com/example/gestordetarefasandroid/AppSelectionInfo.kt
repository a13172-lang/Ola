package com.example.gestordetarefasandroid

import android.graphics.drawable.Drawable

/**
 * Modelo de dados para representar uma aplicação na checklist de otimização.
 * * Contém os dados básicos da aplicação e o estado de seleção do utilizador.
 */
data class AppSelectionInfo(
    val appName: String,
    val packageName: String,
    val appIcon: Drawable,
    var isSelected: Boolean = false // O estado de seleção do utilizador (mutável)
)
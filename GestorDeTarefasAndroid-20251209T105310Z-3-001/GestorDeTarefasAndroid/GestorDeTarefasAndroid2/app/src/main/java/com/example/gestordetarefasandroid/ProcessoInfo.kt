package com.example.gestordetarefasandroid // Confirme o nome do seu pacote

// Classe de dados para armazenar informações de um processo
data class ProcessoInfo(
    val nomeApp: String,            // Nome visível da aplicação
    val nomePacote: String,         // Nome técnico do pacote (para a Intent de fecho)
    val pid: Int,                   // Process ID
    val usoMemoriaMB: Int,          // Uso de RAM em MegaBytes
    val isAppSistema: Boolean = false
)
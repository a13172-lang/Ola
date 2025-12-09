package com.example.gestordetarefasandroid

import java.io.File

/**
 * Data class para representar um ficheiro ou pasta de lixo encontrado.
 *
 * @param file O objeto File correspondente.
 * @param type O tipo de lixo (ex: "Cache", "Log", "Pasta Vazia").
 * @param size O tamanho do ficheiro em bytes.
 * @param isSelected Indica se o utilizador marcou este item para limpeza.
 */
data class JunkFileInfo(
    val file: File,
    val type: String,
    val size: Long,
    var isSelected: Boolean = true // Por defeito, todos os itens vêm selecionados
) 

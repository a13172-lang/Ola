package com.example.gestordetarefasandroid

import java.io.Serializable

/**
 * Enum que define os tipos de operações de otimização disponíveis na aplicação.
 * É Serializable para poder ser passado entre Atividades e Fragmentos através de Intents e Bundles.
 */
enum class OperationType : Serializable {
    CLEAR_CACHE,
    FORCE_STOP
}
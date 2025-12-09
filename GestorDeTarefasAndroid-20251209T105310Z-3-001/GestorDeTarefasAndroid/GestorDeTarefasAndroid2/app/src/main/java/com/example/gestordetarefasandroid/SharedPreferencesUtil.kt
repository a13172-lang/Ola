package com.example.gestordetarefasandroid // ALERTA: Substitua 'com.yourprojectname' pelo nome real do seu package

import android.content.Context
import android.content.SharedPreferences

/**
 * Utilitário para gerir a preferência de subscrição do utilizador,
 * simulando o estado 'FREE' ou 'PREMIUM' obtido após o Login.
 */
object SharedPreferencesUtil {

    private const val PREFS_NAME = "AppPrefs"
    private const val KEY_IS_PREMIUM = "is_premium_user"

    /**
     * Devolve uma instância de SharedPreferences.
     */
    private fun getPrefs(context: Context): SharedPreferences {
        // Usa o modo PRIVATE para que apenas a sua aplicação consiga ler e escrever estes dados.
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Define o estado de subscrição do utilizador.
     * Na vida real, isto seria chamado APENAS após a resposta de sucesso do servidor PHP.
     *
     * @param context O contexto da aplicação.
     * @param isPremium Verdadeiro se o utilizador for Premium, Falso caso contrário (Free).
     */
    fun setPremiumStatus(context: Context, isPremium: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_IS_PREMIUM, isPremium).apply()
    }

    /**
     * Obtém o estado de subscrição atual do utilizador.
     * Por defeito, um novo utilizador é sempre 'false' (Free).
     *
     * @param context O contexto da aplicação.
     * @return Verdadeiro se o utilizador for Premium, Falso se for Free.
     */
    fun isPremium(context: Context): Boolean {
        // Por defeito, devolve 'false' (utilizador Free)
        return getPrefs(context).getBoolean(KEY_IS_PREMIUM, false)
    }

    /**
     * Função de teste para mudar o status para demonstração.
     * Pode usar esta função para testar as duas funcionalidades (Free e Premium).
     */
    fun togglePremiumStatus(context: Context): Boolean {
        val currentStatus = isPremium(context)
        val newStatus = !currentStatus
        setPremiumStatus(context, newStatus)
        return newStatus
    }
}
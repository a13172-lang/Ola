package com.example.gestordetarefasandroid

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/**
 * Objeto singleton para gerir o estado de autenticação do utilizador em toda a aplicação,
 * usando LiveData para ser compatível com a arquitetura baseada em Views.
 * Versão Corrigida.
 */
object AuthStateManager {

    private val _isLoggedIn = MutableLiveData<Boolean>(false)
    val isLoggedIn: LiveData<Boolean> get() = _isLoggedIn

    private val _userId = MutableLiveData<String?>(null)
    val userId: LiveData<String?> get() = _userId

    private val _isPremiumUser = MutableLiveData<Boolean>(false)
    val isPremiumUser: LiveData<Boolean> get() = _isPremiumUser

    fun login(email: String, isPremium: Boolean) {
        _isLoggedIn.postValue(true)
        _userId.postValue(email)
        _isPremiumUser.postValue(isPremium)
    }

    fun logout() {
        _isLoggedIn.postValue(false)
        _userId.postValue(null)
        _isPremiumUser.postValue(false)
    }
}
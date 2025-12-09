package com.example.gestordetarefasandroid

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.gestordetarefasandroid.databinding.FragmentContaBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class ContaFragment : Fragment() {

    private var _binding: FragmentContaBinding? = null
    private val binding get() = _binding!!

    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializar o Firebase Auth
        auth = Firebase.auth

        // Preencher as informações do utilizador
        populateUserInfo()

        // Configura o botão de logout
        setupLogoutButton()
    }

    private fun populateUserInfo() {
        val currentUser = auth.currentUser

        if (currentUser != null) {
            // Preenche o email
            binding.tvUserEmail.text = currentUser.email ?: "N/A"

            // Mantém a lógica do status da conta (pode ser expandida no futuro)
            binding.tvUserStatus.text = "FREE"
        } else {
            // Caso não haja utilizador, mostra informação por defeito
            binding.tvUserEmail.text = "N/A"
            binding.tvUserStatus.text = "N/A"
        }
    }

    private fun setupLogoutButton() {
        binding.btnLogout.setOnClickListener {
            // Termina a sessão no Firebase Auth
            auth.signOut()

            // Limpa o estado no gestor local (se ainda for necessário)
            // AuthStateManager.logout() // Comentei esta linha, pois o logout do Firebase já é suficiente

            // Navega de volta para o ecrã de login e limpa o histórico
            val intent = Intent(requireContext(), AuthActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

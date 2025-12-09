package com.example.gestordetarefasandroid

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.gestordetarefasandroid.databinding.FragmentDetalhesBinding

class DetalhesFragment : Fragment() {

    private var _binding: FragmentDetalhesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetalhesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadDeviceInfo()
    }

    private fun loadDeviceInfo() {
        // Carrega as informações do dispositivo usando a classe Build
        binding.tvManufacturerValue.text = Build.MANUFACTURER
        binding.tvModelValue.text = Build.MODEL
        binding.tvAndroidValue.text = Build.VERSION.RELEASE
        binding.tvApiLevel.text = Build.VERSION.SDK_INT.toString()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

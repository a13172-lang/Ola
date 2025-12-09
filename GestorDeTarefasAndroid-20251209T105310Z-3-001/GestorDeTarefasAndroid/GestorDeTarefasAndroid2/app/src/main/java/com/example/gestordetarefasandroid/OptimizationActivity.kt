package com.example.gestordetarefasandroid

import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.gestordetarefasandroid.databinding.ActivityOptimizationBinding

class OptimizationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOptimizationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOptimizationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Recebe o NOME da operação como String
        val operationTypeName = intent.getStringExtra("OPERATION_TYPE_NAME")
        // Converte a String de volta para o enum OperationType
        val operationType = try {
            operationTypeName?.let { OperationType.valueOf(it) }
        } catch (e: IllegalArgumentException) {
            null
        }

        val appList = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayListExtra("APP_LIST", AppInfoParcelable::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableArrayListExtra<AppInfoParcelable>("APP_LIST")
        }

        if (operationType != null && appList != null) {
            val fragment = OptimizationSelectionFragment().apply {
                arguments = Bundle().apply {
                    putSerializable("OPERATION_TYPE", operationType) // Agora passamos o enum correto
                    putParcelableArrayList("APP_LIST", appList)
                }
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()
        } else {
            // Falha ao receber os dados, fecha a atividade
            finish()
        }
    }
}
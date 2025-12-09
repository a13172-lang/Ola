package com.example.gestordetarefasandroid

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.gestordetarefasandroid.databinding.ActivityContaBinding

class ContaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityContaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ContaFragment())
                .commit()
        }
    }
}

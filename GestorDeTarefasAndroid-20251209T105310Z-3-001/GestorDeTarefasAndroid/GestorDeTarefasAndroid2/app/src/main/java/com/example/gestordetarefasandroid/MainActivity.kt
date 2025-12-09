package com.example.gestordetarefasandroid

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.example.gestordetarefasandroid.databinding.ActivityMainBinding
import com.google.android.material.tabs.TabLayoutMediator

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- Configuração da Toolbar ---
        setSupportActionBar(binding.toolbar)
        binding.toolbar.title = "Gestor de Tarefas"

        // --- Configuração do ViewPager e TabLayout (agora com 4 abas) ---
        val viewPagerAdapter = ViewPagerAdapter(this)
        binding.viewPager.adapter = viewPagerAdapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Monitor"
                1 -> "Ferramentas"
                2 -> "Uso"
                3 -> "Detalhes"
                else -> null
            }
        }.attach()
    }

    // --- Lógica para adicionar o ícone da conta à Toolbar ---

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // Infla o nosso menu (main_menu.xml) na toolbar
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Verifica qual item do menu foi clicado
        return when (item.itemId) {
            R.id.action_account -> {
                // Se foi o ícone da conta, abre a ContaActivity
                val intent = Intent(this, ContaActivity::class.java)
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}

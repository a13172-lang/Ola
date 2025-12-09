package com.example.gestordetarefasandroid

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.text.format.Formatter
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gestordetarefasandroid.databinding.ActivityJunkCleanerBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class JunkCleanerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityJunkCleanerBinding
    private lateinit var junkAdapter: JunkFileAdapter
    private val foundFiles = mutableListOf<JunkFileInfo>()

    // Launcher para o pedido de permissão de ficheiros (para Android < 11)
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            startScanFlow()
        }
    }

    // Launcher para o pedido de permissão de acesso a todos os ficheiros (Android 11+)
    private val manageStorageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { 
        // A verificação será feita no onResume
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJunkCleanerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()

        binding.btnAnalyze.setOnClickListener { startScanFlow() }
        binding.btnGrantPermission.setOnClickListener { requestStoragePermission() }
        binding.btnCleanJunk.setOnClickListener { cleanSelectedFiles() }
    }

    private fun startScanFlow() {
        if (hasStoragePermission()) {
            binding.layoutInitialState.visibility = View.GONE
            binding.layoutPermission.visibility = View.GONE
            binding.groupScanner.visibility = View.VISIBLE
            startJunkScan()
        } else {
            binding.layoutInitialState.visibility = View.GONE
            showPermissionRequestUI()
        }
    }

    private fun hasStoragePermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = Uri.parse("package:$packageName")
                manageStorageLauncher.launch(intent)
            } catch (e: Exception) {
                val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                manageStorageLauncher.launch(intent)
            }
        } else {
            requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    private fun showPermissionRequestUI() {
        binding.layoutInitialState.visibility = View.GONE
        binding.layoutPermission.visibility = View.VISIBLE
        binding.groupScanner.visibility = View.GONE
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Limpeza de Lixo"
    }

    private fun setupRecyclerView() {
        junkAdapter = JunkFileAdapter(foundFiles) { updateCleanButtonState() }
        binding.recyclerViewFiles.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewFiles.adapter = junkAdapter
    }

    private fun startJunkScan() {
        if (foundFiles.isNotEmpty()) return

        binding.progressBar.isIndeterminate = true
        binding.progressBar.visibility = View.VISIBLE
        binding.tvScanStatus.text = "A analisar..."

        lifecycleScope.launch(Dispatchers.IO) {
            scanDirectory(Environment.getExternalStorageDirectory())

            withContext(Dispatchers.Main) {
                binding.progressBar.visibility = View.GONE
                if (foundFiles.isEmpty()) {
                    binding.tvScanStatus.text = "Nenhum lixo encontrado."
                    // Opcional: mostrar um botão para voltar ou analisar de novo
                } else {
                    binding.btnCleanJunk.visibility = View.VISIBLE
                    updateCleanButtonState()
                }
                junkAdapter.notifyDataSetChanged()
            }
        }
    }

    private fun scanDirectory(directory: File) {
        val files = directory.listFiles() ?: return

        for (file in files) {
            if (file.isDirectory) {
                if (file.listFiles()?.isEmpty() == true) {
                    foundFiles.add(JunkFileInfo(file, "Pasta Vazia", 0L))
                    updateScanStatusOnMainThread()
                } else {
                    if (!isCriticalSystemDirectory(file)) {
                        scanDirectory(file)
                    }
                }
            } else {
                val extension = file.extension.lowercase()
                var junkType: String? = null
                when (extension) {
                    "log" -> junkType = "Ficheiro de Log"
                    "tmp" -> junkType = "Ficheiro Temporário"
                    "apk" -> junkType = "Instalador de App"
                    "cache" -> junkType = "Ficheiro de Cache"
                }
                if (junkType != null) {
                    foundFiles.add(JunkFileInfo(file, junkType, file.length()))
                    updateScanStatusOnMainThread()
                }
            }
        }
    }

    private fun isCriticalSystemDirectory(file: File): Boolean {
        val path = file.absolutePath
        return path.startsWith("/proc") || path.startsWith("/sys") || path.contains("/Android/data")
    }

    private fun updateScanStatusOnMainThread() {
        val totalSize = foundFiles.sumOf { it.size }
        val formattedSize = Formatter.formatShortFileSize(this, totalSize)

        lifecycleScope.launch(Dispatchers.Main) {
            binding.tvScanStatus.text = "Analisando... ${foundFiles.size} ficheiros encontrados ($formattedSize)"
        }
    }

    private fun updateCleanButtonState() {
        val selectedSize = junkAdapter.getSelectedFilesSize()
        val formattedSize = Formatter.formatShortFileSize(this, selectedSize)
        if (selectedSize > 0) {
            binding.btnCleanJunk.text = "Limpar $formattedSize de Lixo"
            binding.btnCleanJunk.isEnabled = true
        } else {
            binding.btnCleanJunk.text = "Nenhum item selecionado"
            binding.btnCleanJunk.isEnabled = false
        }
    }

    private fun cleanSelectedFiles() {
        val filesToClean = junkAdapter.getSelectedFiles()
        var cleanedCount = 0
        var cleanedSize = 0L

        lifecycleScope.launch(Dispatchers.IO) {
            filesToClean.forEach { junkInfo ->
                if (junkInfo.file.deleteRecursively()) {
                    cleanedCount++
                    cleanedSize += junkInfo.size
                }
            }

            withContext(Dispatchers.Main) {
                val formattedSize = Formatter.formatShortFileSize(this@JunkCleanerActivity, cleanedSize)
                binding.tvScanStatus.text = "$cleanedCount ficheiros limpos ($formattedSize)!"
                binding.btnCleanJunk.visibility = View.GONE
                foundFiles.removeAll(filesToClean.toSet())
                junkAdapter.notifyDataSetChanged()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
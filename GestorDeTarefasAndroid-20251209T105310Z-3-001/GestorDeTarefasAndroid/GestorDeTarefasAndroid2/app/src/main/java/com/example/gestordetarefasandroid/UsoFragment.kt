package com.example.gestordetarefasandroid

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gestordetarefasandroid.databinding.FragmentUsoBinding
import java.util.Calendar

class UsoFragment : Fragment() {

    private var _binding: FragmentUsoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUsoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnRefreshUsage.setOnClickListener {
            loadUsageData()
            Toast.makeText(context, "Dados de uso atualizados.", Toast.LENGTH_SHORT).show()
        }

        binding.btnGrantPermission.setOnClickListener {
            openUsageAccessSettings()
        }
    }

    override fun onResume() {
        super.onResume()
        checkUsageAccessPermission()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // --- LÓGICA DE PERMISSÃO ---

    private fun checkUsageAccessPermission() {
        if (!hasUsageStatsPermission(requireContext())) {
            showPermissionRequiredScreen()
        } else {
            showUsageDataScreen()
            loadUsageData()
        }
    }

    private fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun showPermissionRequiredScreen() {
        binding.layoutPermissionRequired.visibility = View.VISIBLE
        binding.layoutUsageData.visibility = View.GONE
    }

    private fun showUsageDataScreen() {
        binding.layoutPermissionRequired.visibility = View.GONE
        binding.layoutUsageData.visibility = View.VISIBLE
    }

    private fun openUsageAccessSettings() {
        try {
            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            val uri = Uri.fromParts("package", requireContext().packageName, null)
            intent.data = uri
            startActivity(intent)
        } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            Toast.makeText(requireContext(), "Procure a sua aplicação na lista e conceda a permissão.", Toast.LENGTH_LONG).show()
        }
    }

    // --- LÓGICA DE CARREGAMENTO E EXIBIÇÃO DE DADOS ---

    private fun loadUsageData() {
        binding.tvStatus.text = "A carregar dados..."
        
        val usageData = getUsageStats(requireContext())

        val filteredList = usageData
            .filter { it.totalTimeInForegroundMs > 0 }
            .sortedByDescending { it.totalTimeInForegroundMs }

        if (filteredList.isEmpty()) {
            binding.tvStatus.text = "Nenhum dado de uso encontrado nas últimas 24 horas."
        } else {
            binding.tvStatus.text = "Tempo de uso de ${filteredList.size} aplicações nas últimas 24h."
            binding.recyclerUsageStats.apply {
                layoutManager = LinearLayoutManager(context)
                adapter = UsageStatsAdapter(filteredList)
            }
        }
    }

    private fun getUsageStats(context: Context): List<AppUsageInfo> {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val packageManager = context.packageManager
        val list = mutableListOf<AppUsageInfo>()

        val calendar = Calendar.getInstance()
        val endTime = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val startTime = calendar.timeInMillis

        val usageStatsList = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )

        if (usageStatsList.isNullOrEmpty()) return emptyList()

        for (usageStats in usageStatsList) {
            val packageName = usageStats.packageName
            val timeInForeground = usageStats.totalTimeInForeground

            if (timeInForeground == 0L || packageName == context.packageName) continue

            try {
                val appInfo = packageManager.getApplicationInfo(packageName, 0)
                val appName = packageManager.getApplicationLabel(appInfo).toString()
                val appIcon = packageManager.getApplicationIcon(appInfo)

                list.add(
                    AppUsageInfo(
                        packageName = packageName,
                        appName = appName,
                        appIcon = appIcon,
                        totalTimeInForegroundMs = timeInForeground
                    )
                )
            } catch (e: PackageManager.NameNotFoundException) {
                Log.e("UsoFragment", "App não encontrada: $packageName")
            }
        }

        return list
    }
}
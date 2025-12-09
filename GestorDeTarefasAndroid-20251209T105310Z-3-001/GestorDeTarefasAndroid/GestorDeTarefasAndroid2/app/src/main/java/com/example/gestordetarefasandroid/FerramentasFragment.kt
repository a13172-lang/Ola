package com.example.gestordetarefasandroid

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.gestordetarefasandroid.databinding.FragmentFerramentasBinding
import java.util.concurrent.Executors

class FerramentasFragment : Fragment() {

    private var _binding: FragmentFerramentasBinding? = null
    private val binding get() = _binding!!

    private var appListCache: List<AppInfo>? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFerramentasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        observeAuthState()
        loadAppListInBackground()
    }

    private fun setupListeners() {
        binding.btnJunkCleaner.setOnClickListener {
            val intent = Intent(context, JunkCleanerActivity::class.java)
            startActivity(intent)
        }
    }

    private fun observeAuthState() {
        AuthStateManager.userId.observe(viewLifecycleOwner) { email ->
            binding.tvWelcome.text = "Bem-vindo, ${email?.split("@")?.first() ?: "Convidado"}!"
        }

        AuthStateManager.isPremiumUser.observe(viewLifecycleOwner) { isPremium ->
            binding.tvPremiumStatus.text = if (isPremium) "✅ UTILIZADOR PREMIUM" else "❌ UTILIZADOR FREE"

            binding.btnCleanCache.isEnabled = isPremium
            binding.btnCleanCache.alpha = if (isPremium) 1.0f else 0.5f

            binding.btnCleanCache.setOnClickListener {
                if (isPremium) {
                    startOptimizationActivity(OperationType.CLEAR_CACHE)
                } else {
                    Toast.makeText(context, "Esta é uma funcionalidade Premium.", Toast.LENGTH_LONG).show()
                }
            }

            binding.btnForceStop.setOnClickListener {
                startOptimizationActivity(OperationType.FORCE_STOP)
            }
        }
    }

    private fun startOptimizationActivity(operationType: OperationType) {
        val apps = appListCache

        if (apps.isNullOrEmpty()) {
            Toast.makeText(context, "Aguarde, a carregar a lista de aplicações...", Toast.LENGTH_SHORT).show()
            loadAppListInBackground()
            return
        }

        val parcelableAppList = ArrayList(apps.map { AppInfoParcelable.fromAppInfo(it) })

        val intent = Intent(requireContext(), OptimizationActivity::class.java).apply {
            // Passa o NOME do enum como String para evitar ambiguidade
            putExtra("OPERATION_TYPE_NAME", operationType.name)
            putParcelableArrayListExtra("APP_LIST", parcelableAppList)
        }
        startActivity(intent)
    }

    private fun loadAppListInBackground() {
        if (appListCache != null) return

        Executors.newSingleThreadExecutor().execute {
            val apps = getListOfInstalledApps()
            activity?.runOnUiThread {
                appListCache = apps
            }
        }
    }

    private fun getListOfInstalledApps(): List<AppInfo> {
        val pm = context?.packageManager ?: return emptyList()
        val appList = mutableListOf<AppInfo>()
        val installedApps = pm.getInstalledApplications(PackageManager.GET_META_DATA)

        for (app in installedApps) {
            if (app.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM == 0 && app.packageName != context?.packageName) {
                try {
                    val appName = pm.getApplicationLabel(app).toString()
                    appList.add(AppInfo(appName, app.packageName, null))
                } catch (e: PackageManager.NameNotFoundException) {
                    // Ignora
                }
            }
        }
        return appList.sortedBy { it.appName }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
package com.example.gestordetarefasandroid

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.gestordetarefasandroid.databinding.FragmentMonitorBinding
import java.text.DecimalFormat

class MonitorFragment : Fragment() {

    private var _binding: FragmentMonitorBinding? = null
    private val binding get() = _binding!!

    private val handler = Handler(Looper.getMainLooper())
    private val UPDATE_INTERVAL: Long = 2000 // 2 segundos

    private var totalRamBytes: Long = 0
    private var totalStorageBytes: Long = 0

    private val updateStatsRunnable = object : Runnable {
        override fun run() {
            updateAllStats()
            handler.postDelayed(this, UPDATE_INTERVAL)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMonitorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initializeTotals()
        handler.post(updateStatsRunnable)
    }

    private fun initializeTotals() {
        totalRamBytes = getTotalRamBytes()
        binding.tvTotalRam.text = "Total: ${formatBytes(totalRamBytes)}"

        totalStorageBytes = getTotalStorageBytes()
        binding.tvTotalStorage.text = "Total: ${formatBytes(totalStorageBytes)}"
    }

    private fun updateAllStats() {
        if (!isAdded) return

        updateRamUsage()
        updateBatteryStatus()
        updateStorageUsage()
    }

    private fun getTotalRamBytes(): Long {
        return try {
            val activityManager = requireContext().getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memoryInfo = ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(memoryInfo)
            memoryInfo.totalMem
        } catch (e: Exception) { 0L }
    }

    private fun updateRamUsage() {
        val memoryInfo = ActivityManager.MemoryInfo()
        (requireContext().getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(memoryInfo)

        val usedRam = totalRamBytes - memoryInfo.availMem
        val percentUsed = if (totalRamBytes > 0) (usedRam * 100 / totalRamBytes).toInt() else 0

        binding.progressRam.progress = percentUsed
        binding.tvUsedRamPercent.text = "Usada: $percentUsed% (${formatBytes(usedRam)})"
    }

    private fun updateBatteryStatus() {
        val batteryIntent = requireContext().registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (level != -1 && scale != -1) (level * 100 / scale.toFloat()).toInt() else 0

        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val statusText = if (isCharging) "A carregar" else "Não está a carregar"

        binding.progressBattery.progress = batteryPct
        binding.tvBatteryLevel.text = "Nível: $batteryPct%"
        binding.tvBatteryStatus.text = statusText
    }

    private fun getTotalStorageBytes(): Long {
        val stat = StatFs(Environment.getDataDirectory().path)
        return stat.blockCountLong * stat.blockSizeLong
    }

    private fun updateStorageUsage() {
        val stat = StatFs(Environment.getDataDirectory().path)
        val availableBytes = stat.availableBlocksLong * stat.blockSizeLong
        val usedBytes = totalStorageBytes - availableBytes
        val percentUsed = if (totalStorageBytes > 0) (usedBytes * 100 / totalStorageBytes).toInt() else 0

        binding.progressStorage.progress = percentUsed
        binding.tvUsedStorage.text = "Usado: $percentUsed% (${formatBytes(usedBytes)})"
    }

    private fun formatBytes(bytes: Long): String {
        if (bytes < 1) return "0 B"
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        val mb = bytes / (1024.0 * 1024.0)
        val df = DecimalFormat("#.0")

        return if (gb >= 1) {
            "${df.format(gb)} GB"
        } else {
            "${df.format(mb)} MB"
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(updateStatsRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updateStatsRunnable)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
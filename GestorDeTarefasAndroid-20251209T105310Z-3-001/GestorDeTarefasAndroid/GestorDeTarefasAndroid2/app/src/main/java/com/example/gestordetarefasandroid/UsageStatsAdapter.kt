package com.example.gestordetarefasandroid

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
// Verifique o nome do binding (deve ser ItemUsoBinding se o layout for item_uso.xml)
import com.example.gestordetarefasandroid.databinding.ItemUsoBinding
import java.util.concurrent.TimeUnit

class UsageStatsAdapter(private val usageList: List<AppUsageInfo>) :
    RecyclerView.Adapter<UsageStatsAdapter.UsageViewHolder>() {

    class UsageViewHolder(private val binding: ItemUsoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(usageInfo: AppUsageInfo) {
            binding.tvAppName.text = usageInfo.appName
            // A linha abaixo foi removida porque o tvAppPackage já não existe no novo layout.
            // binding.tvAppPackage.text = usageInfo.packageName 
            binding.ivAppIcon.setImageDrawable(usageInfo.appIcon)
            binding.tvAppTime.text = formatTime(usageInfo.totalTimeInForegroundMs)
        }

        private fun formatTime(ms: Long): String {
            if (ms <= 0) return "0s"
            val totalSeconds = TimeUnit.MILLISECONDS.toSeconds(ms)
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60

            return when {
                hours > 0 -> "${hours}h ${minutes}m"
                minutes > 0 -> "${minutes}m ${seconds}s"
                else -> "${seconds}s"
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsageViewHolder {
        val binding = ItemUsoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return UsageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UsageViewHolder, position: Int) {
        holder.bind(usageList[position])
    }

    override fun getItemCount() = usageList.size
}
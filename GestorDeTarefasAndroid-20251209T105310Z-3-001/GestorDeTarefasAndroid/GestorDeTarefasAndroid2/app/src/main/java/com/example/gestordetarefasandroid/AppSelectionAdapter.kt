package com.example.gestordetarefasandroid

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.gestordetarefasandroid.databinding.ItemAppSelectionBinding

class AppSelectionAdapter(
    private var appList: List<AppInfo>
) : RecyclerView.Adapter<AppSelectionAdapter.AppViewHolder>() {

    private var fullAppList: List<AppInfo> = ArrayList(appList)

    class AppViewHolder(val binding: ItemAppSelectionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val binding = ItemAppSelectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AppViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        val app = appList[position]
        val context = holder.itemView.context

        holder.binding.appName.text = app.appName

        try {
            val icon = context.packageManager.getApplicationIcon(app.packageName)
            holder.binding.appIcon.setImageDrawable(icon)
        } catch (e: PackageManager.NameNotFoundException) {
            holder.binding.appIcon.setImageResource(R.mipmap.ic_launcher)
        }

        // Abre as definições da app ao clicar na seta ou no item
        val clickListener = View.OnClickListener {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            intent.data = Uri.fromParts("package", app.packageName, null)
            context.startActivity(intent)
        }

        holder.binding.root.setOnClickListener(clickListener)
        holder.binding.appAction.setOnClickListener(clickListener)
    }

    override fun getItemCount() = appList.size

    // Função para filtrar a lista com base na pesquisa
    fun filter(query: String) {
        appList = if (query.isEmpty()) {
            fullAppList
        } else {
            val lowerCaseQuery = query.lowercase()
            fullAppList.filter {
                it.appName.lowercase().contains(lowerCaseQuery)
            }
        }
        notifyDataSetChanged()
    }
}
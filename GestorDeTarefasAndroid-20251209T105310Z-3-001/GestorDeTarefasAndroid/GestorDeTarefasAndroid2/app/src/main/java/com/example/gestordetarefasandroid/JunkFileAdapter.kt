package com.example.gestordetarefasandroid

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.gestordetarefasandroid.databinding.ItemJunkFileBinding

class JunkFileAdapter(
    private val junkFiles: List<JunkFileInfo>,
    private val onSelectionChanged: () -> Unit
) : RecyclerView.Adapter<JunkFileAdapter.JunkFileViewHolder>() {

    class JunkFileViewHolder(val binding: ItemJunkFileBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JunkFileViewHolder {
        val binding = ItemJunkFileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return JunkFileViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JunkFileViewHolder, position: Int) {
        val junkFile = junkFiles[position]

        holder.binding.tvFileName.text = junkFile.file.name
        holder.binding.tvFileType.text = junkFile.type
        // USA O TAMANHO PRÉ-CALCULADO
        holder.binding.tvFileSize.text = android.text.format.Formatter.formatShortFileSize(holder.itemView.context, junkFile.size)
        holder.binding.checkboxSelect.isChecked = junkFile.isSelected

        holder.binding.checkboxSelect.setOnCheckedChangeListener { _, isChecked ->
            junkFile.isSelected = isChecked
            onSelectionChanged()
        }

        holder.binding.root.setOnClickListener {
            holder.binding.checkboxSelect.toggle()
        }
    }

    override fun getItemCount() = junkFiles.size

    fun getSelectedFilesSize(): Long {
        // USA O TAMANHO PRÉ-CALCULADO
        return junkFiles.filter { it.isSelected }.sumOf { it.size }
    }

    fun getSelectedFiles(): List<JunkFileInfo> {
        return junkFiles.filter { it.isSelected }
    }
}
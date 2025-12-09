package com.example.gestordetarefasandroid

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// O construtor recebe agora o Context e uma função lambda para o clique
class ProcessoAdapter(
    private val context: Context,
    private var listaProcessos: MutableList<ProcessoInfo>,
    private val onButtonClick: (ProcessoInfo) -> Unit // Função a ser chamada no clique
) : RecyclerView.Adapter<ProcessoAdapter.ProcessoViewHolder>() {

    // 1. Definição do ViewHolder (Corrigido para usar a view do item)
    class ProcessoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val appNameTextView: TextView = view.findViewById(R.id.appNameTextView)
        val detailsTextView: TextView = view.findViewById(R.id.detailsTextView)
        val memoriaTextView: TextView = view.findViewById(R.id.memoriaTextView)
        val iconImageView: ImageView = view.findViewById(R.id.iconImageView)
        val btnFechar: Button = view.findViewById(R.id.btnFechar)
    }

    // 2. Criação do ViewHolder (Inflar o layout do item)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProcessoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_processo, parent, false)
        return ProcessoViewHolder(view)
    }

    // 3. Contagem de itens
    override fun getItemCount(): Int = listaProcessos.size

    // 4. Ligar os dados (Bind)
    override fun onBindViewHolder(holder: ProcessoViewHolder, position: Int) {
        val processo = listaProcessos[position]

        // --- PREENCHIMENTO DOS DETALHES ---

        // 1. Preencher o Nome e Pacote
        holder.detailsTextView.text = "PID: ${processo.pid} | ${processo.nomePacote}"

        // 2. Preencher o uso da memória
        holder.memoriaTextView.text = "${processo.usoMemoriaMB} MB"

        // 3. Obter e preencher o Nome da App (Novo: função interna do Adapter)
        holder.appNameTextView.text = getAppName(processo.nomePacote)

        // 4. Obter e preencher o Ícone (Novo: função interna do Adapter)
        holder.iconImageView.setImageDrawable(getAppIcon(processo.nomePacote))

        // 5. Ligar o botão à função lambda (Corrigido)
        holder.btnFechar.setOnClickListener {
            onButtonClick(processo) // Chama a função passada pelo MonitorFragment
        }
    }

    // --- FUNÇÕES AUXILIARES MIGRADAS (CONTEXTUALIZADAS) ---

    // A. Função para obter o nome amigável da aplicação
    private fun getAppName(packageName: String): String {
        return try {
            val appInfo = context.packageManager.getApplicationInfo(packageName, 0)
            context.packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            packageName // Retorna o nome do pacote se não encontrar
        }
    }

    // B. Função para obter o ícone da aplicação
    private fun getAppIcon(packageName: String): Drawable {
        return try {
            context.packageManager.getApplicationIcon(packageName)
        } catch (e: PackageManager.NameNotFoundException) {
            // Retorna um ícone padrão se não encontrar
            context.packageManager.defaultActivityIcon
        }
    }

    // C. Função para atualizar a lista (chamada pelo MonitorFragment)
    fun atualizarLista(novaLista: List<ProcessoInfo>) {
        listaProcessos.clear()
        listaProcessos.addAll(novaLista)
        notifyDataSetChanged()
    }
}
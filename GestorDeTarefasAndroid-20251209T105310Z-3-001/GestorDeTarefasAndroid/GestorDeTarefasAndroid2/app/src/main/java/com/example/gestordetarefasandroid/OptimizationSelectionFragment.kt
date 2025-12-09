package com.example.gestordetarefasandroid

import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gestordetarefasandroid.databinding.FragmentOptimizationSelectionBinding

class OptimizationSelectionFragment : Fragment() {

    private var _binding: FragmentOptimizationSelectionBinding? = null
    private val binding get() = _binding!!

    private lateinit var operationType: OperationType
    private lateinit var appList: List<AppInfo>
    private lateinit var adapter: AppSelectionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        arguments?.let {
            operationType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                it.getSerializable("OPERATION_TYPE", OperationType::class.java)
            } else {
                @Suppress("DEPRECATION")
                it.getSerializable("OPERATION_TYPE") as? OperationType
            } ?: return@let

            val parcelableAppList = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                it.getParcelableArrayList("APP_LIST", AppInfoParcelable::class.java)
            } else {
                @Suppress("DEPRECATION")
                it.getParcelableArrayList<AppInfoParcelable>("APP_LIST")
            }

            appList = parcelableAppList?.map { parcelable ->
                AppInfo(parcelable.appName, parcelable.packageName, null)
            } ?: emptyList()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOptimizationSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val actionName = when (operationType) {
            OperationType.CLEAR_CACHE -> "Limpar Cache"
            OperationType.FORCE_STOP -> "Forçar Paragem"
        }

        binding.optimizationTitle.text = actionName

        adapter = AppSelectionAdapter(appList)

        binding.recyclerViewApps.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewApps.adapter = adapter

        binding.appSearchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                adapter.filter(newText.orEmpty())
                return true
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
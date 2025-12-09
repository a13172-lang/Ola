package com.example.gestordetarefasandroid

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.provider.Settings
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.os.Handler
import android.os.Looper
import android.widget.Toast

class MyAccessibilityService : AccessibilityService() {

    private val TAG = "AccessibilityService"
    private val handler = Handler(Looper.getMainLooper())

    private var packagesToOptimize: ArrayList<String> = arrayListOf()
    private var currentPackageIndex = 0
    private var operationType: OperationType? = null
    private var state = State.IDLE

    private enum class State {
        IDLE,
        START_SETTINGS,
        WAIT_FOR_DETAILS,
        PERFORM_ACTION,
        NAVIGATE_BACK
    }

    override fun onServiceConnected() {
        Log.d(TAG, "Serviço de Acessibilidade conectado.")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "ACTION_OPTIMIZE_APPS") {
            packagesToOptimize = intent.getStringArrayListExtra("PACKAGE_LIST") ?: arrayListOf()
            
            // Recebe o NOME da operação como String e converte para o enum
            val operationTypeName = intent.getStringExtra("OPERATION_TYPE_NAME")
            operationType = try {
                operationTypeName?.let { OperationType.valueOf(it) }
            } catch (e: IllegalArgumentException) {
                null
            }

            if (packagesToOptimize.isNotEmpty() && operationType != null) {
                currentPackageIndex = 0
                startOptimizationProcess()
            } else {
                showToast("Erro: Dados de otimização inválidos.")
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    private fun startOptimizationProcess() {
        if (currentPackageIndex < packagesToOptimize.size) {
            val packageName = packagesToOptimize[currentPackageIndex]
            Log.i(TAG, "Otimizando: $packageName")
            
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = android.net.Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            applicationContext.startActivity(intent)
            state = State.WAIT_FOR_DETAILS
        } else {
            showToast("Otimização concluída.")
            state = State.IDLE
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) return

        val rootNode = rootInActiveWindow ?: return

        when (state) {
            State.WAIT_FOR_DETAILS -> {
                if (findAndPerformAction(rootNode, operationType)) {
                    state = State.PERFORM_ACTION
                }
            }
            State.PERFORM_ACTION -> {
                if (operationType == OperationType.FORCE_STOP) {
                    findAndClickNode(rootNode, "OK", "Force stop", "Parar")
                }
                handler.postDelayed({ navigateBackAndContinue() }, 500)
                state = State.NAVIGATE_BACK
            }
            else -> {}
        }
    }

    private fun findAndPerformAction(rootNode: AccessibilityNodeInfo, operation: OperationType?): Boolean {
        return when (operation) {
            OperationType.CLEAR_CACHE -> findAndClickNode(rootNode, "Limpar cache", "Clear cache")
            OperationType.FORCE_STOP -> findAndClickNode(rootNode, "Forçar Paragem", "Force stop")
            else -> false
        }
    }

    private fun findAndClickNode(rootNode: AccessibilityNodeInfo, vararg texts: String): Boolean {
        for (text in texts) {
            val nodes = rootNode.findAccessibilityNodeInfosByText(text)
            for (node in nodes) {
                if (node.isClickable) {
                    node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    return true
                } else if (node.parent != null && node.parent.isClickable) {
                    node.parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    return true
                }
                node.recycle()
            }
        }
        return false
    }

    private fun navigateBackAndContinue() {
        performGlobalAction(GLOBAL_ACTION_BACK)
        currentPackageIndex++
        handler.postDelayed({ startOptimizationProcess() }, 1000)
    }

    private fun showToast(message: String) {
        handler.post { Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show() }
    }

    override fun onInterrupt() {
        Log.w(TAG, "Serviço interrompido.")
        state = State.IDLE
    }

    override fun onUnbind(intent: Intent?): Boolean {
        state = State.IDLE
        return super.onUnbind(intent)
    }
}
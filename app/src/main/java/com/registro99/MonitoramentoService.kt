
package com.registro99

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import android.widget.Toast

class MonitoramentoService : AccessibilityService() {

    private var ultimoPacote = ""
    private var ultimaMensagem = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()

        val info = serviceInfo
        info.eventTypes = AccessibilityEvent.TYPES_ALL_MASK
        info.packageNames = null
        info.notificationTimeout = 100
        info.flags = info.flags or
            AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS

        serviceInfo = info

        Toast.makeText(
            this,
            "Diagnóstico iniciado",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun pacoteDaJanelaEmFoco(): String {
        return try {
            val janela = windows.firstOrNull {
                it.type == AccessibilityWindowInfo.TYPE_APPLICATION &&
                it.isFocused
            }

            janela?.root?.packageName?.toString() ?: "Nenhuma janela identificada"
        } catch (e: Exception) {
            "Erro ao consultar janela"
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val pacoteFoco = pacoteDaJanelaEmFoco()
        val agora = System.currentTimeMillis()

        if (pacoteFoco == ultimoPacote && agora - ultimaMensagem < 3000) {
            return
        }

        ultimoPacote = pacoteFoco
        ultimaMensagem = agora

        Toast.makeText(
            this,
            "Janela em foco: $pacoteFoco",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onInterrupt() {
    }
}
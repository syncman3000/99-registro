package com.registro99

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class MonitoramentoService : AccessibilityService() {

    private var ultimoPacote = ""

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
            "Monitoramento iniciado",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val pacote = event.packageName?.toString() ?: return

        if (pacote == ultimoPacote) return

        ultimoPacote = pacote

        Toast.makeText(
            this,
            "Pacote detectado: $pacote",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onInterrupt() {
    }
}
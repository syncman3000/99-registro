package com.registro99

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class MonitoramentoService : AccessibilityService() {

    private var ultimaMensagem = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()

        Toast.makeText(
            this,
            "99 Registro: serviço iniciado",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return
        }

        val agora = System.currentTimeMillis()
        if (agora - ultimaMensagem < 2000) return

        val pacote = event.packageName?.toString() ?: "Desconhecido"

        Toast.makeText(
            this,
            "Aplicativo detectado: $pacote",
            Toast.LENGTH_LONG
        ).show()

        ultimaMensagem = agora
    }

    override fun onInterrupt() {
    }
}
package com.registro99

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class MonitoramentoService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()

        Toast.makeText(
            this,
            "99 Registro: monitoramento ativado",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Os eventos da tela serão processados aqui.
    }

    override fun onInterrupt() {
        // Interrupção do serviço.
    }
}

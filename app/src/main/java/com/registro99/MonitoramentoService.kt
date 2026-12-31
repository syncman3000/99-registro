package com.registro99

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class MonitoramentoService : AccessibilityService() {

    private var ultimoPacote = ""
    private var ultimaMensagem = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val pacote = event.packageName?.toString() ?: return
        val agora = System.currentTimeMillis()

        if (pacote == ultimoPacote && agora - ultimaMensagem < 2000) {
            return
        }

        ultimoPacote = pacote
        ultimaMensagem = agora

        Toast.makeText(
            this,
            "Pacote: $pacote",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onInterrupt() {
    }
}
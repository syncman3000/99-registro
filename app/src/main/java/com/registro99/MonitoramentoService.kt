package com.registro99

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class MonitoramentoService : AccessibilityService() {

    private var app99Detectado = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        app99Detectado = false
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {

        if (event == null) return

        val pacote = event.packageName?.toString()

        if (pacote == "com.app99.driver") {

            if (!app99Detectado) {
                app99Detectado = true

                Toast.makeText(
                    this,
                    "99 Motorista detectado!",
                    Toast.LENGTH_SHORT
                ).show()
            }

        } else {
            app99Detectado = false
        }
    }

    override fun onInterrupt() {
    }
}

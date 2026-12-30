
package com.registro99

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class MonitoramentoService : AccessibilityService() {

    private var appDetectado = false
    private var ultimoTeste = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.packageName?.toString() != "com.app99.driver") {
            appDetectado = false
            return
        }

        if (!appDetectado) {
            appDetectado = true
            Toast.makeText(
                this,
                "99 Motorista detectado!",
                Toast.LENGTH_SHORT
            ).show()
        }

        val agora = System.currentTimeMillis()

        if (agora - ultimoTeste < 5000) return

        val raiz = rootInActiveWindow ?: return
        val textos = StringBuilder()

        fun lerTexto(no: AccessibilityNodeInfo?) {
            if (no == null) return

            no.text?.let {
                if (it.isNotBlank()) textos.append(it).append(" | ")
            }

            no.contentDescription?.let {
                if (it.isNotBlank()) textos.append(it).append(" | ")
            }

            for (i in 0 until no.childCount) {
                lerTexto(no.getChild(i))
            }
        }

        lerTexto(raiz)

        val resultado = textos.toString()

        if (resultado.isNotBlank()) {
            ultimoTeste = agora

            Toast.makeText(
                this,
                resultado.take(350),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onInterrupt() {
    }
}


package com.registro99

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class MonitoramentoService : AccessibilityService() {

    private var appDetectado = false
    private var ofertaDetectada = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val pacote = event.packageName?.toString()

        if (pacote != "com.app99.driver") {
            appDetectado = false
            ofertaDetectada = false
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

        val raiz = rootInActiveWindow ?: return
        val textos = StringBuilder()

        fun lerTexto(no: AccessibilityNodeInfo?) {
            if (no == null) return

            textos.append(no.text ?: "").append(" ")
            textos.append(no.contentDescription ?: "").append(" ")

            for (i in 0 until no.childCount) {
                lerTexto(no.getChild(i))
            }
        }

        lerTexto(raiz)

        val tela = textos.toString()

        val temValor = tela.contains("R$")
        val temKm = tela.contains("/km", ignoreCase = true)
        val temEscolher = tela.contains("Escolher", ignoreCase = true)

        val oferta = temValor && (temKm || temEscolher)

        if (oferta && !ofertaDetectada) {
            ofertaDetectada = true

            Toast.makeText(
                this,
                "Tela de oferta identificada!",
                Toast.LENGTH_LONG
            ).show()
        }

        if (!oferta) {
            ofertaDetectada = false
        }
    }

    override fun onInterrupt() {
    }
}

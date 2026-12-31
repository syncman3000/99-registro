
package com.registro99

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import java.util.Locale

class MonitoramentoService : AccessibilityService() {

    private val pacote99 = "com.app99.driver"
    private var ultimaMensagem = 0L

    private fun lerTela(
        node: AccessibilityNodeInfo?,
        textos: StringBuilder
    ) {
        if (node == null) return

        node.text?.let {
            textos.append(it).append(" ")
        }

        node.contentDescription?.let {
            textos.append(it).append(" ")
        }

        for (i in 0 until node.childCount) {
            lerTela(node.getChild(i), textos)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.packageName?.toString() != pacote99) return

        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        ) return

        val agora = System.currentTimeMillis()
        if (agora - ultimaMensagem < 3000) return

        val raiz = rootInActiveWindow ?: return

        try {
            if (raiz.packageName?.toString() != pacote99) return

            val textos = StringBuilder()
            lerTela(raiz, textos)

            val conteudo = textos.toString()
                .lowercase(Locale.ROOT)
                .replace(",", ".")

            val temValor = Regex("""r\$\s*\d+(\.\d{1,2})?""")
                .containsMatchIn(conteudo)

            val temKm = Regex("""/\s*km|por\s*km""")
                .containsMatchIn(conteudo)

            val mensagem =
                "Texto lido: ${conteudo.length} caracteres\n" +
                "Encontrou R$: ${if (temValor) "SIM" else "NÃO"}\n" +
                "Encontrou /km: ${if (temKm) "SIM" else "NÃO"}"

            Toast.makeText(
                this,
                mensagem,
                Toast.LENGTH_LONG
            ).show()

            ultimaMensagem = agora

        } finally {
            raiz.recycle()
        }
    }

    override fun onInterrupt() {
    }
}
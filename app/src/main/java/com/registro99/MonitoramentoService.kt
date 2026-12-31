
package com.registro99

import android.accessibilityservice.AccessibilityService
import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast

class MonitoramentoService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var ultimaMensagem = ""
    private var ultimaExibicao = 0L

    private val verificarAplicativo = object : Runnable {
        override fun run() {
            try {
                val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager

                val modo = appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    android.os.Process.myUid(),
                    packageName
                )

                if (modo != AppOpsManager.MODE_ALLOWED) {
                    mostrar("Acesso aos dados de uso NÃO autorizado")
                    handler.postDelayed(this, 3000)
                    return
                }

                val gerenciador =
                    getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

                val agora = System.currentTimeMillis()
                val eventos = gerenciador.queryEvents(agora - 10000, agora)

                val evento = UsageEvents.Event()
                var pacoteAtual = ""
                var quantidade = 0

                while (eventos.hasNextEvent()) {
                    eventos.getNextEvent(evento)

                    if (evento.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                        evento.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                        pacoteAtual = evento.packageName ?: ""
                        quantidade++
                    }
                }

                if (pacoteAtual.isNotEmpty()) {
                    mostrar("Em primeiro plano: $pacoteAtual")
                } else {
                    mostrar("Acesso autorizado. Eventos encontrados: $quantidade")
                }

            } catch (e: Exception) {
                mostrar("Erro: ${e.javaClass.simpleName}")
            }

            handler.postDelayed(this, 3000)
        }
    }

    private fun mostrar(mensagem: String) {
        val agora = System.currentTimeMillis()

        if (mensagem != ultimaMensagem || agora - ultimaExibicao >= 5000) {
            ultimaMensagem = mensagem
            ultimaExibicao = agora

            Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()

        Toast.makeText(this, "Serviço conectado!", Toast.LENGTH_LONG).show()

        handler.post(verificarAplicativo)
    }

    override fun onAccessibilityEvent(
        event: android.view.accessibility.AccessibilityEvent?
    ) {
    }

    override fun onInterrupt() {
    }

    override fun onDestroy() {
        handler.removeCallbacks(verificarAplicativo)
        super.onDestroy()
    }
}
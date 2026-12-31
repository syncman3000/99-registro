
package com.registro99

import android.accessibilityservice.AccessibilityService
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.os.Handler
import android.os.Looper
import android.widget.Toast

class MonitoramentoService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var ultimoPacote = ""

    private val verificarAplicativo = object : Runnable {
        override fun run() {
            try {
                val gerenciador =
                    getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager

                val agora = System.currentTimeMillis()
                val eventos = gerenciador.queryEvents(agora - 60000, agora)

                val evento = UsageEvents.Event()
                var pacoteAtual = ""

                while (eventos.hasNextEvent()) {
                    eventos.getNextEvent(evento)

                    if (evento.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                        evento.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                        pacoteAtual = evento.packageName ?: ""
                    }
                }

                if (pacoteAtual.isNotEmpty() && pacoteAtual != ultimoPacote) {
                    ultimoPacote = pacoteAtual

                    Toast.makeText(
                        this@MonitoramentoService,
                        "Aplicativo em primeiro plano: $pacoteAtual",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                if (ultimoPacote != "ERRO") {
                    ultimoPacote = "ERRO"
                    Toast.makeText(
                        this@MonitoramentoService,
                        "Erro ao consultar dados de uso",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            handler.postDelayed(this, 1000)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        handler.post(verificarAplicativo)
    }

    override fun onAccessibilityEvent(event: android.view.accessibility.AccessibilityEvent?) {
    }

    override fun onInterrupt() {
    }

    override fun onDestroy() {
        handler.removeCallbacks(verificarAplicativo)
        super.onDestroy()
    }
}
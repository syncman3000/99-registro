
package com.registro99

import android.accessibilityservice.AccessibilityService
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.os.Handler
import android.os.Looper
import android.widget.Toast

class MonitoramentoService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var ultimaLista = ""

    private val verificar = object : Runnable {
        override fun run() {
            try {
                val gerenciador =
                    getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager

                val agora = System.currentTimeMillis()
                val eventos = gerenciador.queryEvents(agora - 120000, agora)
                val evento = UsageEvents.Event()
                val pacotes = mutableListOf<String>()

                while (eventos.hasNextEvent()) {
                    eventos.getNextEvent(evento)

                    if (evento.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                        evento.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {

                        val nome = evento.packageName ?: ""

                        if (nome.isNotEmpty() && nome !in pacotes) {
                            pacotes.add(nome)
                        }
                    }
                }

                val resultado = if (pacotes.isEmpty()) {
                    "Nenhum evento encontrado"
                } else {
                    "Pacotes: " + pacotes.joinToString(", ")
                }

                if (resultado != ultimaLista) {
                    ultimaLista = resultado
                    Toast.makeText(
                        this@MonitoramentoService,
                        resultado,
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@MonitoramentoService,
                    "Erro: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }

            handler.postDelayed(this, 5000)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        handler.post(verificar)
    }

    override fun onAccessibilityEvent(
        event: android.view.accessibility.AccessibilityEvent?
    ) {
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacks(verificar)
        super.onDestroy()
    }
}

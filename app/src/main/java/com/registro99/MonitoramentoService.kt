
package com.registro99

import android.accessibilityservice.AccessibilityService
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.os.Handler
import android.os.Looper
import android.widget.Toast

class MonitoramentoService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var ultimaConsulta = 0L
    private var ultimoAppExterno = ""
    private var ultimaMensagem = ""

    private val verificar = object : Runnable {
        override fun run() {
            try {
                val agora = System.currentTimeMillis()

                if (ultimaConsulta == 0L) {
                    ultimaConsulta = agora - 10000
                }

                val gerenciador =
                    getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager

                val eventos = gerenciador.queryEvents(ultimaConsulta, agora)
                val evento = UsageEvents.Event()

                while (eventos.hasNextEvent()) {
                    eventos.getNextEvent(evento)

                    val pacote = evento.packageName ?: ""

                    if (evento.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                        evento.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {

                        val ehLauncher =
                            pacote.contains("launcher", ignoreCase = true)

                        if (pacote == "com.app99.driver") {
                            ultimoAppExterno = pacote
                        } else if (pacote != packageName &&
                            pacote.isNotEmpty() && !ehLauncher) {
                            ultimoAppExterno = pacote
                        }

                        if (pacote == packageName) {
                            val mensagem =
                                "Último aplicativo externo: $ultimoAppExterno"

                            if (mensagem != ultimaMensagem) {
                                ultimaMensagem = mensagem
                                Toast.makeText(
                                    this@MonitoramentoService,
                                    mensagem,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                }

                ultimaConsulta = agora

            } catch (e: Exception) {
                // Evita avisos repetidos.
            }

            handler.postDelayed(this, 1000)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        ultimaConsulta = System.currentTimeMillis() - 10000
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

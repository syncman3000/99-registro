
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
    private var pacoteAtual = ""
    private var pacoteAnterior = ""
    private var ultimaMensagem = ""

    private val verificar = object : Runnable {
        override fun run() {
            try {
                val agora = System.currentTimeMillis()

                if (ultimaConsulta == 0L) {
                    ultimaConsulta = agora
                }

                val gerenciador =
                    getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager

                val eventos = gerenciador.queryEvents(
                    ultimaConsulta,
                    agora
                )

                val evento = UsageEvents.Event()

                while (eventos.hasNextEvent()) {
                    eventos.getNextEvent(evento)

                    if (evento.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                        val novoPacote = evento.packageName ?: ""

                        if (novoPacote.isNotEmpty() &&
                            novoPacote != pacoteAtual) {

                            pacoteAnterior = pacoteAtual
                            pacoteAtual = novoPacote

                            if (novoPacote == packageName) {
                                val mensagem =
                                    "Aplicativo anterior: $pacoteAnterior"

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
                }

                ultimaConsulta = agora

            } catch (e: Exception) {
                // Evita mensagens repetidas durante o diagnóstico.
            }

            handler.postDelayed(this, 1000)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        ultimaConsulta = System.currentTimeMillis()
        handler.post(verificar)
    }

    override fun onAccessibilityEvent(
        event: android.view.accessibility.AccessibilityEvent?
    ) {
    }

    override fun onInterrupt() {
    }

    override fun onDestroy() {
        handler.removeCallbacks(verificar)
        super.onDestroy()
    }
}

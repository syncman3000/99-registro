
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
                val eventos = gerenciador.queryEvents(
                    agora - 120000,
                    agora
                )

                val evento = UsageEvents.Event()
                val lista = mutableListOf<Pair<Long, String>>()

                while (eventos.hasNextEvent()) {
                    eventos.getNextEvent(evento)

                    val tipo = when (evento.eventType) {
                        UsageEvents.Event.ACTIVITY_RESUMED -> "ABRIU"
                        UsageEvents.Event.ACTIVITY_PAUSED -> "PAUSOU"
                        UsageEvents.Event.ACTIVITY_STOPPED -> "FECHOU"
                        else -> ""
                    }

                    if (tipo.isNotEmpty()) {
                        lista.add(
                            Pair(
                                evento.timeStamp,
                                "$tipo: ${evento.packageName}"
                            )
                        )
                    }
                }

                val resultado = if (lista.isEmpty()) {
                    "Nenhum evento encontrado"
                } else {
                    lista.sortedBy { it.first }
                        .takeLast(6)
                        .joinToString("\n") { it.second }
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

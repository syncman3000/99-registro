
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
    private var ultimoPacote = ""

    private val verificarAplicativo = object : Runnable {
        override fun run() {
            try {
                val appOps =
                    getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager

                val modo = appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    android.os.Process.myUid(),
                    packageName
                )

                if (modo != AppOpsManager.MODE_ALLOWED) {
                    mostrar("Acesso aos dados de uso não autorizado")
                } else {
                    val gerenciador =
                        getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

                    val agora = System.currentTimeMillis()
                    val eventos = gerenciador.queryEvents(
                        agora - 24 * 60 * 60 * 1000L,
                        agora
                    )

                    val evento = UsageEvents.Event()
                    var pacoteAtual = ""
                    var horarioMaisRecente = 0L

                    while (eventos.hasNextEvent()) {
                        eventos.getNextEvent(evento)

                        if (evento.eventType ==
                            UsageEvents.Event.ACTIVITY_RESUMED &&
                            evento.timeStamp > horarioMaisRecente
                        ) {
                            horarioMaisRecente = evento.timeStamp
                            pacoteAtual = evento.packageName ?: ""
                        }
                    }

                    if (pacoteAtual.isNotEmpty()) {
                        mostrar("Em primeiro plano: $pacoteAtual")
                    } else {
                        mostrar("Nenhum evento de abertura encontrado")
                    }
                }

            } catch (e: Exception) {
                mostrar("Erro: ${e.javaClass.simpleName}")
            }

            handler.postDelayed(this, 3000)
        }
    }

    private fun mostrar(mensagem: String) {
        if (mensagem != ultimoPacote) {
            ultimoPacote = mensagem
            Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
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
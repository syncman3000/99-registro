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

    private val verificar = object : Runnable {
        override fun run() {
            try {
                val gerenciador =
                    getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager

                val agora = System.currentTimeMillis()
                val eventos = gerenciador.queryEvents(
                    agora - 24 * 60 * 60 * 1000L,
                    agora
                )

                val evento = UsageEvents.Event()
                val atividadesAtivas = linkedMapOf<String, String>()

                while (eventos.hasNextEvent()) {
                    eventos.getNextEvent(evento)

                    val pacote = evento.packageName ?: ""
                    val classe = evento.className ?: pacote
                    val chave = "$pacote|$classe"

                    when (evento.eventType) {
                        UsageEvents.Event.ACTIVITY_RESUMED,
                        UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                            atividadesAtivas.remove(chave)
                            atividadesAtivas[chave] = pacote
                        }

                        UsageEvents.Event.ACTIVITY_PAUSED,
                        UsageEvents.Event.ACTIVITY_STOPPED,
                        UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                            atividadesAtivas.remove(chave)
                        }
                    }
                }

                val pacoteAtual = atividadesAtivas.values.lastOrNull()
                    ?: "Nenhum aplicativo identificado"

                if (pacoteAtual != ultimoPacote) {
                    ultimoPacote = pacoteAtual

                    Toast.makeText(
                        this@MonitoramentoService,
                        "Aplicativo atual: $pacoteAtual",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                mostrarErro(e.javaClass.simpleName)
            }

            handler.postDelayed(this, 2000)
        }
    }

    private fun mostrarErro(erro: String) {
        Toast.makeText(
            this,
            "Erro: $erro",
            Toast.LENGTH_SHORT
        ).show()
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

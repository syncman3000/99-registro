package com.registro99

import android.accessibilityservice.AccessibilityService
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MonitoramentoService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())

    private var ultimaConsulta = 0L
    private var ultimoAppExterno = ""
    private var aplicativoEmPrimeiroPlano = ""
    private var ultimaMensagem = ""
    private var ultimaCaptura = 0L

    private val pacote99 = "com.app99.driver"

    private val verificar = object : Runnable {
        override fun run() {
            try {
                val agora = System.currentTimeMillis()

                if (ultimaConsulta == 0L) {
                    ultimaConsulta = agora - 10000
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

                    val pacote = evento.packageName ?: ""

                    if (
                        evento.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                        evento.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
                    ) {
                        aplicativoEmPrimeiroPlano = pacote

                        val ehLauncher =
                            pacote.contains("launcher", ignoreCase = true)

                        if (
                            pacote != packageName &&
                            pacote.isNotEmpty() &&
                            !ehLauncher
                        ) {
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

            } catch (_: Exception) {
            }

            handler.postDelayed(this, 1000)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()

        ultimaConsulta = System.currentTimeMillis() - 10000
        handler.post(verificar)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return

        if (event.packageName?.toString() != pacote99) return
        if (aplicativoEmPrimeiroPlano != pacote99) return

        val agora = System.currentTimeMillis()
        if (agora - ultimaCaptura < 8000) return

        val raiz = rootInActiveWindow ?: return

        if (raiz.packageName?.toString() != pacote99) {
            raiz.recycle()
            return
        }

        val textos = StringBuilder()
        coletarTextos(raiz, textos)
        raiz.recycle()

        val texto = textos.toString()
            .lowercase(Locale.ROOT)
            .replace(" ", "")

        val ofertaIndividual =
            texto.contains("r$") &&
            (texto.contains("/km") || texto.contains("porkm"))

        val ofertaLista =
            texto.contains("r$") &&
            texto.contains("escolher")

        if (ofertaIndividual || ofertaLista) {
            ultimaCaptura = agora
            capturarTela()
        }
    }

    private fun coletarTextos(
        no: AccessibilityNodeInfo,
        resultado: StringBuilder
    ) {
        no.text?.let {
            resultado.append(it).append(" ")
        }

        no.contentDescription?.let {
            resultado.append(it).append(" ")
        }

        for (i in 0 until no.childCount) {
            val filho = no.getChild(i) ?: continue
            coletarTextos(filho, resultado)
            filho.recycle()
        }
    }

    private fun capturarTela() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        if (aplicativoEmPrimeiroPlano != pacote99) return

        takeScreenshot(
            android.view.Display.DEFAULT_DISPLAY,
            mainExecutor,
            object : TakeScreenshotCallback {

                override fun onSuccess(resultado: ScreenshotResult) {
                    try {
                        if (aplicativoEmPrimeiroPlano != pacote99) {
                            resultado.hardwareBuffer.close()
                            return
                        }

                        val bitmapHardware = Bitmap.wrapHardwareBuffer(
                            resultado.hardwareBuffer,
                            resultado.colorSpace
                        ) ?: run {
                            resultado.hardwareBuffer.close()
                            return
                        }

                        resultado.hardwareBuffer.close()

                        val bitmap = bitmapHardware.copy(
                            Bitmap.Config.ARGB_8888,
                            false
                        )

                        bitmapHardware.recycle()

                        if (bitmap != null) {
                            salvarImagem(bitmap)
                            bitmap.recycle()
                        }

                    } catch (_: Exception) {
                    }
                }

                override fun onFailure(errorCode: Int) {
                }
            }
        )
    }

    private fun salvarImagem(bitmap: Bitmap) {
        try {
            val horario = SimpleDateFormat(
                "yyyyMMdd_HHmmss",
                Locale.getDefault()
            ).format(Date())

            val valores = ContentValues().apply {
                put(
                    MediaStore.Images.Media.DISPLAY_NAME,
                    "99_Oferta_$horario.jpg"
                )
                put(
                    MediaStore.Images.Media.MIME_TYPE,
                    "image/jpeg"
                )
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "Pictures/99 Registro"
                )
                put(
                    MediaStore.Images.Media.IS_PENDING,
                    1
                )
            }

            val uri = contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                valores
            ) ?: return

            contentResolver.openOutputStream(uri)?.use {
                bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    90,
                    it
                )
            }

            valores.clear()
            valores.put(MediaStore.Images.Media.IS_PENDING, 0)

            contentResolver.update(uri, valores, null, null)

        } catch (_: Exception) {
        }
    }

    override fun onInterrupt() {
    }

    override fun onDestroy() {
        handler.removeCallbacks(verificar)
        super.onDestroy()
    }
}
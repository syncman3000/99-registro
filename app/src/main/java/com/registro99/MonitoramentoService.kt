
package com.registro99

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.Display
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.content.ContentValues
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MonitoramentoService : AccessibilityService() {

    private val pacote99 = "com.app99.driver"

    private var pacoteEmPrimeiroPlano: String? = null
    private var ultimaCaptura = 0L
    private var capturaEmAndamento = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val pacote = event.packageName?.toString() ?: return

        // Atualiza o aplicativo que está em primeiro plano.
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            event.eventType == AccessibilityEvent.TYPE_WINDOWS_CHANGED
        ) {
            pacoteEmPrimeiroPlano = pacote
        }

        // Bloqueia qualquer aplicativo que não seja o 99.
        if (pacoteEmPrimeiroPlano != pacote99) return
        if (pacote != pacote99) return

        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) return

        if (Build.VERSION.SDK_INT < 30) return

        val agora = System.currentTimeMillis()

        if (capturaEmAndamento || agora - ultimaCaptura < 8000) return

        ultimaCaptura = agora
        capturarTela()
    }

    private fun capturarTela() {
        if (Build.VERSION.SDK_INT < 30) return
        if (pacoteEmPrimeiroPlano != pacote99) return

        capturaEmAndamento = true

        takeScreenshot(
            Display.DEFAULT_DISPLAY,
            mainExecutor,
            object : TakeScreenshotCallback {

                override fun onSuccess(resultado: ScreenshotResult) {
                    val buffer = resultado.hardwareBuffer

                    try {
                        // Confere novamente antes de salvar.
                        if (pacoteEmPrimeiroPlano != pacote99) return

                        val imagem = Bitmap.wrapHardwareBuffer(
                            buffer,
                            resultado.colorSpace
                        )

                        if (imagem != null) {
                            val bitmap = imagem.copy(
                                Bitmap.Config.ARGB_8888,
                                false
                            )

                            imagem.recycle()

                            if (bitmap != null) {
                                if (pacoteEmPrimeiroPlano == pacote99) {
                                    salvarImagem(bitmap)
                                } else {
                                    bitmap.recycle()
                                }
                            }
                        }
                    } catch (e: Exception) {
                        android.util.Log.e(
                            "99Registro",
                            "Erro na captura",
                            e
                        )
                    } finally {
                        buffer.close()
                        capturaEmAndamento = false
                    }
                }

                override fun onFailure(codigoErro: Int) {
                    capturaEmAndamento = false
                    android.util.Log.e(
                        "99Registro",
                        "Falha na captura: $codigoErro"
                    )
                }
            }
        )
    }

    private fun salvarImagem(bitmap: Bitmap) {
        try {
            val nome = "99Registro_" +
                SimpleDateFormat(
                    "yyyyMMdd_HHmmss",
                    Locale.getDefault()
                ).format(Date()) + ".png"

            val valores = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, nome)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/99 Registro"
                )
            }

            val uri = contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                valores
            )

            if (uri != null) {
                val salvo = contentResolver.openOutputStream(uri)?.use {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                } ?: false

                if (!salvo) {
                    contentResolver.delete(uri, null, null)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e(
                "99Registro",
                "Erro ao salvar imagem",
                e
            )
        } finally {
            bitmap.recycle()
        }
    }

    override fun onInterrupt() {
    }
}

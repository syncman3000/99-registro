
package com.registro99

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.Display
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.content.ContentValues
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MonitoramentoService : AccessibilityService() {

    private var ultimaCaptura = 0L
    private var capturaEmAndamento = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.packageName?.toString() != "com.app99.driver") return
        if (Build.VERSION.SDK_INT < 30) return

        val agora = System.currentTimeMillis()

        if (capturaEmAndamento || agora - ultimaCaptura < 8000) return

        ultimaCaptura = agora
        capturarTela()
    }

    private fun capturarTela() {
        if (Build.VERSION.SDK_INT < 30) return

        capturaEmAndamento = true

        takeScreenshot(
            Display.DEFAULT_DISPLAY,
            mainExecutor,
            object : TakeScreenshotCallback {

                override fun onSuccess(resultado: ScreenshotResult) {
                    try {
                        val buffer = resultado.hardwareBuffer

                        val imagem = Bitmap.wrapHardwareBuffer(
                            buffer,
                            resultado.colorSpace
                        )

                        buffer.close()

                        if (imagem != null) {
                            val bitmap = imagem.copy(
                                Bitmap.Config.ARGB_8888,
                                false
                            )

                            imagem.recycle()

                            if (bitmap != null) {
                                salvarImagem(bitmap)
                            }
                        }
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@MonitoramentoService,
                            "Erro ao preparar o print",
                            Toast.LENGTH_SHORT
                        ).show()
                    } finally {
                        capturaEmAndamento = false
                    }
                }

                override fun onFailure(codigoErro: Int) {
                    capturaEmAndamento = false

                    Toast.makeText(
                        this@MonitoramentoService,
                        "Falha na captura: $codigoErro",
                        Toast.LENGTH_LONG
                    ).show()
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

                if (salvo) {
                    Toast.makeText(
                        this,
                        "Print salvo em Pictures/99 Registro!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    contentResolver.delete(uri, null, null)
                }
            }
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Erro ao salvar o print",
                Toast.LENGTH_SHORT
            ).show()
        } finally {
            bitmap.recycle()
        }
    }

    override fun onInterrupt() {
    }
}
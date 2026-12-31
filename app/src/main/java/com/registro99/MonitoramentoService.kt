
package com.registro99

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.Display
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.content.ContentValues
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MonitoramentoService : AccessibilityService() {

    private val pacote99 = "com.app99.driver"

    private var ultimaCaptura = 0L
    private var capturaEmAndamento = false

    private fun obterTextos(node: AccessibilityNodeInfo?): String {
        if (node == null) return ""

        val resultado = StringBuilder()

        node.text?.let {
            resultado.append(it).append(" ")
        }

        node.contentDescription?.let {
            resultado.append(it).append(" ")
        }

        for (i in 0 until node.childCount) {
            resultado.append(obterTextos(node.getChild(i)))
            resultado.append(" ")
        }

        return resultado.toString()
    }

    private fun ofertaIdentificada(): Boolean {
        val raiz = rootInActiveWindow ?: return false

        try {
            if (raiz.packageName?.toString() != pacote99) return false

            val textos = obterTextos(raiz)
                .lowercase(Locale.ROOT)
                .replace(",", ".")

            // Valores em reais apresentados na oferta.
            val temValor = Regex("""r\$\s*\d+(\.\d{1,2})?""")
                .containsMatchIn(textos)

            // Oferta individual.
            val temValorPorKm =
                textos.contains("/km") ||
                textos.contains("por km")

            val ofertaIndividual =
                temValor && temValorPorKm

            // Lista de solicitações.
            val temEscolher = textos.contains("escolher")
            val ofertaLista = temValor && temEscolher

            return ofertaIndividual || ofertaLista

        } catch (e: Exception) {
            Log.e("99Registro", "Erro identificando oferta", e)
            return false
        } finally {
            raiz.recycle()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.packageName?.toString() != pacote99) return

        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) return

        if (Build.VERSION.SDK_INT < 30) return

        if (!ofertaIdentificada()) return

        val agora = System.currentTimeMillis()

        if (capturaEmAndamento || agora - ultimaCaptura < 8000) return

        ultimaCaptura = agora
        capturarTela()
    }

    private fun capturarTela() {
        if (Build.VERSION.SDK_INT < 30) return

        val raiz = rootInActiveWindow ?: return
        val estaNo99 = raiz.packageName?.toString() == pacote99
        raiz.recycle()

        if (!estaNo99 || !ofertaIdentificada()) return

        capturaEmAndamento = true

        takeScreenshot(
            Display.DEFAULT_DISPLAY,
            mainExecutor,
            object : TakeScreenshotCallback {

                override fun onSuccess(resultado: ScreenshotResult) {
                    val buffer = resultado.hardwareBuffer

                    try {
                        if (!ofertaIdentificada()) return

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
                                if (ofertaIdentificada()) {
                                    salvarImagem(bitmap)
                                } else {
                                    bitmap.recycle()
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("99Registro", "Erro na captura", e)
                    } finally {
                        buffer.close()
                        capturaEmAndamento = false
                    }
                }

                override fun onFailure(codigoErro: Int) {
                    capturaEmAndamento = false
                    Log.e("99Registro", "Falha na captura: $codigoErro")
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
            Log.e("99Registro", "Erro ao salvar imagem", e)
        } finally {
            bitmap.recycle()
        }
    }

    override fun onInterrupt() {
    }
}

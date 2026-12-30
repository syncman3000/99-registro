package com.registro99

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.content.ContentValues
import android.graphics.Bitmap
import android.view.Display
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MonitoramentoService : AccessibilityService() {

    private var ultimoRegistro = ""
    private var ultimoHorario = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.packageName?.toString() != "com.app99.driver") return

        if (Build.VERSION.SDK_INT < 30) return

        val raiz = rootInActiveWindow ?: return
        val textos = StringBuilder()

        fun lerTexto(no: AccessibilityNodeInfo?) {
            if (no == null) return

            no.text?.let {
                textos.append(it).append(" ")
            }

            no.contentDescription?.let {
                textos.append(it).append(" ")
            }

            for (i in 0 until no.childCount) {
                lerTexto(no.getChild(i))
            }
        }

        lerTexto(raiz)

        val tela = textos.toString()
        val temValor = tela.contains("R$")
        val temKm = tela.contains("/km", ignoreCase = true)

        val tipoUm =
            tela.contains("Pgto. no app", ignoreCase = true) ||
            tela.contains("Prioritário", ignoreCase = true)

        val tipoDois =
            tela.contains("Escolher", ignoreCase = true) &&
            tela.contains("Corridas", ignoreCase = true)

        if (temValor && temKm && (tipoUm || tipoDois)) {
            val agora = System.currentTimeMillis()

            if (tela != ultimoRegistro || agora - ultimoHorario > 10000) {
                ultimoRegistro = tela
                ultimoHorario = agora
                capturarTela()
            }
        }
    }

    private fun capturarTela() {
        if (Build.VERSION.SDK_INT < 30) return

        takeScreenshot(
            Display.DEFAULT_DISPLAY,
            mainExecutor,
            object : TakeScreenshotCallback {
                override fun onSuccess(resultado: ScreenshotResult) {
                    val buffer = resultado.hardwareBuffer
                    val bitmap = Bitmap.wrapHardwareBuffer(
                        buffer,
                        resultado.colorSpace
                    )
                    buffer.close()

                    if (bitmap != null) {
                        salvarImagem(bitmap)
                    }
                }

                override fun onFailure(codigoErro: Int) {
                }
            }
        )
    }

    private fun salvarImagem(bitmap: Bitmap) {
        val nome = "99Registro_" +
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(Date()) + ".png"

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
            contentResolver.openOutputStream(uri)?.use {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
            }

            Toast.makeText(
                this,
                "Oferta salva!",
                Toast.LENGTH_SHORT
            ).show()
        }

        bitmap.recycle()
    }

    override fun onInterrupt() {
    }
}
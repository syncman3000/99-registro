package com.registro99

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.content.Intent
import android.provider.Settings
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var botao: Button

    private fun servicoAtivo(): Boolean {
        val manager = getSystemService(
            ACCESSIBILITY_SERVICE
        ) as AccessibilityManager

        return manager
            .getEnabledAccessibilityServiceList(
                AccessibilityServiceInfo.FEEDBACK_ALL_MASK
            )
            .any {
                it.resolveInfo.serviceInfo.packageName == packageName &&
                it.resolveInfo.serviceInfo.name ==
                MonitoramentoService::class.java.name
            }
    }

    private fun atualizarStatus() {
        if (servicoAtivo()) {
            status.text = "Monitoramento autorizado"
            botao.text = "MONITORAMENTO ATIVADO"
        } else {
            status.text = "Monitoramento ainda não iniciado"
            botao.text = "INICIAR MONITORAMENTO"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.WHITE)
        }

        val titulo = TextView(this).apply {
            text = "99 REGISTRO"
            textSize = 30f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
        }

        botao = Button(this).apply {
            setOnClickListener {
                if (servicoAtivo()) {
                    Toast.makeText(
                        this@MainActivity,
                        "Monitoramento já está autorizado",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    startActivity(
                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    )
                }
            }
        }

        layout.addView(titulo)
        layout.addView(status)
        layout.addView(botao)

        setContentView(layout)
        atualizarStatus()
    }

    override fun onResume() {
        super.onResume()

        if (::status.isInitialized) {
            atualizarStatus()
        }
    }
}

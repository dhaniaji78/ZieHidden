package com.ziehidden.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 64)
        }

        val infoText = TextView(this).apply {
            text = "Status Bot: Nonaktif"
            textSize = 18f
            setPadding(0, 0, 0, 32)
        }

        val btnUsagePermission = Button(this).apply {
            text = "1. Izin Statistik Penggunaan"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            }
        }

        val btnAccessibility = Button(this).apply {
            text = "2. Aktifkan Aksesibilitas"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val btnScan = Button(this).apply {
            text = "3. Cek Aplikasi Jarang Dipakai"
            setOnClickListener {
                val unused = UnusedAppDetector.getUnusedApps(this@MainActivity, 30)
                infoText.text = if (unused.isEmpty()) {
                    "Tidak ada aplikasi jarang dipakai."
                } else {
                    "Ditemukan ${unused.size} aplikasi:\n" + unused.take(10).joinToString("\n")
                }
            }
        }

        val btnToggleBot = Button(this).apply {
            text = "4. Mulai / Stop Bot Klik"
            setOnClickListener {
                AutoClickService.isRunning = !AutoClickService.isRunning
                infoText.text = if (AutoClickService.isRunning) {
                    "Status Bot: AKTIF (Otomatis klik)"
                } else {
                    "Status Bot: Nonaktif"
                }
            }
        }

        layout.addView(infoText)
        layout.addView(btnUsagePermission)
        layout.addView(btnAccessibility)
        layout.addView(btnScan)
        layout.addView(btnToggleBot)

        setContentView(layout)
    }
}

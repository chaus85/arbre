package com.example.redfilter

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private var redStrength = 1f
    private var dimLevel = 0.25f

    companion object {
        private const val REQUEST_POST_NOTIFICATIONS = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        requestNotificationPermissionIfNeeded()

        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnStop = findViewById<Button>(R.id.btnStop)
        val seekRed = findViewById<SeekBar>(R.id.seekRed)
        val seekDim = findViewById<SeekBar>(R.id.seekDim)

        seekRed.max = 100
        seekRed.progress = 100

        seekDim.max = 85
        seekDim.progress = 25

        btnStart.setOnClickListener {
            if (Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Démarrage du filtre...", Toast.LENGTH_SHORT).show()
                startFilterService()
            } else {
                Toast.makeText(
                    this,
                    "Autorise l'affichage par-dessus les autres applications pour activer le filtre.",
                    Toast.LENGTH_LONG
                ).show()
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            }
        }

        btnStop.setOnClickListener {
            stopService(Intent(this, RedOverlayService::class.java))
        }

        seekRed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                redStrength = progress / 100f
                sendUpdate()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        seekDim.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                dimLevel = progress / 100f
                sendUpdate()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQUEST_POST_NOTIFICATIONS
            )
        }
    }

    private fun startFilterService() {
        val intent = Intent(this, RedOverlayService::class.java).apply {
            putExtra(RedOverlayService.EXTRA_RED, redStrength)
            putExtra(RedOverlayService.EXTRA_DIM, dimLevel)
        }
        ContextCompat.startForegroundService(this, intent)
    }

    private fun sendUpdate() {
        if (!Settings.canDrawOverlays(this)) return
        val intent = Intent(this, RedOverlayService::class.java).apply {
            action = RedOverlayService.ACTION_UPDATE
            putExtra(RedOverlayService.EXTRA_RED, redStrength)
            putExtra(RedOverlayService.EXTRA_DIM, dimLevel)
        }
        startService(intent)
    }
}

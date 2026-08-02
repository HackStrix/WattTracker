package com.example.battery

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class BatteryMonitorService : Service() {

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)
    private lateinit var batteryDao: BatteryDao
    private var sessionId: Long = 0L

    override fun onCreate() {
        super.onCreate()
        batteryDao = BatteryDatabase.getDatabase(applicationContext).batteryDao()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP_SERVICE") {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        sessionId = intent?.getLongExtra("SESSION_ID", System.currentTimeMillis()) ?: System.currentTimeMillis()

        val notification = NotificationCompat.Builder(this, "battery_monitor_channel")
            .setContentTitle("Battery Monitor Active")
            .setContentText("Monitoring charging wattage...")
            .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
            .setOngoing(true)
            .build()

        startForeground(1, notification)
        startMonitoring()

        return START_STICKY
    }

    private fun startMonitoring() {
        serviceScope.launch {
            val batteryManager = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            while (isActive) {
                val intentFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
                val batteryStatus = applicationContext.registerReceiver(null, intentFilter)
                
                val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
                val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
                
                if (isCharging) {
                    val voltageMv = batteryStatus?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
                    val voltageVolts = voltageMv / 1000f

                    val currentRaw = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
                    // Some OEMs (like Samsung) return milliamperes instead of microamperes.
                    // If the raw value is suspiciously small (e.g., < 20000 while charging), we assume it's in mA.
                    val rawAbs = Math.abs(currentRaw)
                    val currentAmps = if (rawAbs < 20000) {
                        rawAbs / 1000f // mA to Amps
                    } else {
                        rawAbs / 1_000_000f // µA to Amps
                    }

                    val wattage = voltageVolts * currentAmps

                    val log = BatteryLog(
                        sessionId = sessionId,
                        timestamp = System.currentTimeMillis(),
                        wattage = wattage
                    )
                    batteryDao.insert(log)
                }
                
                delay(3500) // 3.5 seconds polling
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            "battery_monitor_channel",
            "Battery Monitoring Service",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }
}

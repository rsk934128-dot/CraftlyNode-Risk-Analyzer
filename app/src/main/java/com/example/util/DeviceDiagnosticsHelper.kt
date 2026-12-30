package com.example.util

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.StatFs
import com.example.data.DeviceDiagnosticsSnapshot

object DeviceDiagnosticsHelper {

  fun readSnapshot(context: Context): DeviceDiagnosticsSnapshot {
    // Battery telemetry via sticky ACTION_BATTERY_CHANGED intent (zero permissions needed)
    val batteryIntent =
      runCatching {
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
      }.getOrNull()

    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val batteryPct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 0

    val rawTemp = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
    val tempC = rawTemp / 10f

    val statusInt = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val isCharging =
      statusInt == BatteryManager.BATTERY_STATUS_CHARGING ||
        statusInt == BatteryManager.BATTERY_STATUS_FULL

    val healthInt = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1
    val healthLabel =
      when (healthInt) {
        BatteryManager.BATTERY_HEALTH_GOOD -> "ভালো (Good)"
        BatteryManager.BATTERY_HEALTH_OVERHEAT -> "অতিরিক্ত গরম"
        BatteryManager.BATTERY_HEALTH_DEAD -> "দুর্বল/নষ্ট"
        BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "অতিরিক্ত ভোল্টেজ"
        BatteryManager.BATTERY_HEALTH_COLD -> "ঠান্ডা"
        else -> "স্বাভাবিক"
      }

    // RAM info
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    am?.getMemoryInfo(memInfo)
    val totalRamMb = memInfo.totalMem / (1024L * 1024L)
    val availRamMb = memInfo.availMem / (1024L * 1024L)

    // Storage info
    val stat = runCatching { StatFs(context.filesDir.path) }.getOrNull()
    val bytesInGb = 1024f * 1024f * 1024f
    val totalGb = stat?.let { it.totalBytes / bytesInGb } ?: 0f
    val freeGb = stat?.let { it.availableBytes / bytesInGb } ?: 0f

    // Network transport info
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val caps = cm?.getNetworkCapabilities(cm.activeNetwork)
    val networkLabel =
      when {
        caps == null -> "অফলাইন"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "মোবাইল ডেটা"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
        else -> "সংযুক্ত"
      }

    return DeviceDiagnosticsSnapshot(
      batteryLevelPercent = batteryPct,
      batteryTempC = tempC,
      isCharging = isCharging,
      batteryHealthBn = healthLabel,
      totalRamMb = totalRamMb,
      availableRamMb = availRamMb,
      cpuCores = Runtime.getRuntime().availableProcessors(),
      cpuArch = Build.SUPPORTED_ABIS.firstOrNull().orEmpty().ifBlank { "unknown" },
      storageFreeGb = freeGb,
      storageTotalGb = totalGb,
      androidVersion = "Android ${Build.VERSION.RELEASE}",
      deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}",
      networkTypeBn = networkLabel,
      timestampMs = System.currentTimeMillis(),
    )
  }
}

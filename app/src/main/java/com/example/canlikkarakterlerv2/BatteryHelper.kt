
package com.example.canlikkarakterlerv2

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter

object BatteryHelper {

    fun getBatteryLevel(context: Context): Int {
        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val level = batteryIntent?.getIntExtra(
            "level", -1
        ) ?: -1

        val scale = batteryIntent?.getIntExtra(
            "scale", 100
        ) ?: 100

        if (level < 0 || scale <= 0) return -1

        return (level * 100) / scale
    }

    fun isCharging(context: Context): Boolean {
        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val status = batteryIntent?.getIntExtra(
            "status", -1
        ) ?: -1

        return status == android.os.BatteryManager.BATTERY_STATUS_CHARGING ||
            status == android.os.BatteryManager.BATTERY_STATUS_FULL
    }
}

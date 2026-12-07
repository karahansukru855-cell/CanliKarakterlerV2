
package com.example.canlikkarakterlerv2

import android.content.Context

object OverlaySettings {

    private const val PREFS = "character_overlay_settings"

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun saveSize(context: Context, size: Int) {
        preferences(context).edit()
            .putInt("character_size", size.coerceIn(40, 220))
            .apply()
    }

    fun getSize(context: Context): Int {
        return preferences(context).getInt("character_size", 120)
    }

    fun saveX(context: Context, position: Int) {
        preferences(context).edit()
            .putInt("position_x", position.coerceIn(0, 500))
            .apply()
    }

    fun getX(context: Context): Int {
        return preferences(context).getInt("position_x", 8)
    }

    fun saveY(context: Context, position: Int) {
        preferences(context).edit()
            .putInt("position_y", position.coerceIn(0, 300))
            .apply()
    }

    fun getY(context: Context): Int {
        return preferences(context).getInt("position_y", 30)
    }

    fun saveBatteryMode(context: Context, mode: Int) {
        preferences(context).edit()
            .putInt("battery_mode", mode.coerceIn(0, 2))
            .apply()
    }

    fun getBatteryMode(context: Context): Int {
        return preferences(context).getInt("battery_mode", 0)
    }

    fun saveCustomBattery(context: Context, percentage: Int) {
        preferences(context).edit()
            .putInt("custom_battery", percentage.coerceIn(0, 100))
            .apply()
    }

    fun getCustomBattery(context: Context): Int {
        return preferences(context).getInt("custom_battery", 100)
    }
}

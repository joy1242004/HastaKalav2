package com.hastakala.shop.util

import android.content.Context

object UserPrefs {
    private const val FILE = "hastakala_prefs"
    private const val KEY_LOGGED_IN = "logged_in"
    private const val KEY_USERNAME = "username"
    private const val KEY_SHOP_PHONE = "shop_phone"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    // Demo credentials. In a real app these would come from a server.
    private const val DEMO_USER = "admin"
    private const val DEMO_PASS = "1234"

    fun isLoggedIn(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_LOGGED_IN, false)

    fun login(ctx: Context, username: String, password: String): Boolean {
        if (username.trim() == DEMO_USER && password == DEMO_PASS) {
            prefs(ctx).edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_USERNAME, username.trim())
                .apply()
            return true
        }
        return false
    }

    fun logout(ctx: Context) {
        prefs(ctx).edit().putBoolean(KEY_LOGGED_IN, false).apply()
    }

    fun username(ctx: Context): String = prefs(ctx).getString(KEY_USERNAME, "Artisan") ?: "Artisan"

    fun shopPhone(ctx: Context): String = prefs(ctx).getString(KEY_SHOP_PHONE, "") ?: ""
    fun setShopPhone(ctx: Context, phone: String) {
        prefs(ctx).edit().putString(KEY_SHOP_PHONE, phone).apply()
    }
}

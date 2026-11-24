package com.example.kasku.util

import android.content.Context
import android.content.SharedPreferences

object NotifBadgeStore {
    private const val PREF = "notif_badge"
    private const val KEY_UNREAD = "unread_count"

    fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF, Context.MODE_PRIVATE)

    fun hasUnread(context: Context): Boolean =
        prefs(context).getInt(KEY_UNREAD, 0) > 0

    // Panggil saat notifikasi BARU diterima/dikirim
    fun markUnread(context: Context) {
        val p = prefs(context)
        p.edit().putInt(KEY_UNREAD, p.getInt(KEY_UNREAD, 0) + 1).apply()
    }

    // Panggil saat lonceng diklik
    fun clear(context: Context) {
        prefs(context).edit().putInt(KEY_UNREAD, 0).apply()
    }
}
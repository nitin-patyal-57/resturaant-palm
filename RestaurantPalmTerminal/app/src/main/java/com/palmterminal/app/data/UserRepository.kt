package com.palmterminal.app.data

import android.content.Context
import androidx.core.content.edit
import org.json.JSONObject

data class RegisteredUser(val palmId: String, val name: String, val phone: String)

/**
 * Minimal local store mapping a palmId -> registered user (Name + Phone).
 * Backed by SharedPreferences/JSON for now so the app works fully offline
 * out of the box. Swap the body of these three methods for a real
 * database/API call later without touching any UI code.
 */
class UserRepository(context: Context) {

    private val prefs = context.getSharedPreferences("palm_users", Context.MODE_PRIVATE)

    fun isRegistered(palmId: String): Boolean =
        prefs.contains(palmId)

    fun getUser(palmId: String): RegisteredUser? {
        val raw = prefs.getString(palmId, null) ?: return null
        val obj = JSONObject(raw)
        return RegisteredUser(
            palmId = palmId,
            name = obj.getString("name"),
            phone = obj.getString("phone")
        )
    }

    fun registerUser(palmId: String, name: String, phone: String) {
        val obj = JSONObject()
        obj.put("name", name)
        obj.put("phone", phone)
        prefs.edit { putString(palmId, obj.toString()) }
    }
}

package com.brian378212.oneuiheadsup.model

import org.json.JSONArray
import org.json.JSONObject

data class HeadsUpReminder(
    val id: Int,
    val title: String,
    val message: String,
    val category: String = "Heads-Up"
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("message", message)
        put("category", category)
    }

    companion object {
        fun fromJson(obj: JSONObject): HeadsUpReminder = HeadsUpReminder(
            id = obj.optInt("id", (System.currentTimeMillis() and 0x7FFFFFFF).toInt()),
            title = obj.optString("title", "Reminder"),
            message = obj.optString("message", ""),
            category = obj.optString("category", "Heads-Up")
        )

        fun encodeList(items: List<HeadsUpReminder>): String {
            val arr = JSONArray()
            items.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }

        fun decodeList(raw: String?): MutableList<HeadsUpReminder> {
            if (raw.isNullOrBlank()) return mutableListOf()
            return try {
                val arr = JSONArray(raw)
                MutableList(arr.length()) { index -> fromJson(arr.getJSONObject(index)) }
            } catch (_: Exception) {
                mutableListOf()
            }
        }
    }
}

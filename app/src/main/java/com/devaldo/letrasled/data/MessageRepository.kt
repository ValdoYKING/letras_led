package com.devaldo.letrasled.data

import android.content.Context
import android.content.SharedPreferences
import com.devaldo.letrasled.model.LedMessage
import org.json.JSONArray
import org.json.JSONObject

class MessageRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("letrasled_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_MESSAGES = "saved_messages"
    }

    fun getSavedMessages(): List<LedMessage> {
        val jsonString = prefs.getString(KEY_MESSAGES, null) ?: return defaultMessages()
        return try {
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<LedMessage>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val scrollDir = if (obj.has("scrollDirection")) {
                    obj.getString("scrollDirection")
                } else if (obj.has("isVertical")) {
                    if (obj.getBoolean("isVertical")) "BTT" else "RTL"
                } else {
                    "RTL"
                }

                list.add(
                    LedMessage(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        text = obj.getString("text"),
                        colorValue = obj.getLong("colorValue"),
                        isScrolling = obj.getBoolean("isScrolling"),
                        speed = obj.optDouble("speed", 5.0).toFloat(),
                        scrollDirection = scrollDir
                    )
                )
            }
            list
        } catch (e: Exception) {
            defaultMessages()
        }
    }

    fun saveMessages(messages: List<LedMessage>) {
        val jsonArray = JSONArray()
        for (msg in messages) {
            val obj = JSONObject().apply {
                put("id", msg.id)
                put("text", msg.text)
                put("colorValue", msg.colorValue)
                put("isScrolling", msg.isScrolling)
                put("speed", msg.speed)
                put("scrollDirection", msg.scrollDirection)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_MESSAGES, jsonArray.toString()).apply()
    }

    fun addMessage(message: LedMessage) {
        val current = getSavedMessages().toMutableList()
        current.add(0, message)
        saveMessages(current)
    }

    fun updateMessage(message: LedMessage) {
        val current = getSavedMessages().toMutableList()
        val index = current.indexOfFirst { it.id == message.id }
        if (index != -1) {
            current[index] = message
            saveMessages(current)
        } else {
            addMessage(message)
        }
    }

    fun deleteMessage(id: String) {
        val current = getSavedMessages().toMutableList()
        current.removeAll { it.id == id }
        saveMessages(current)
    }

    private fun defaultMessages(): List<LedMessage> {
        return listOf(
            LedMessage(
                text = "¡BIENVENIDO A LETRAS LED!",
                colorValue = 0xFFFF0000, // Red
                isScrolling = true,
                speed = 5.0f,
                scrollDirection = "RTL"
            ),
            LedMessage(
                text = "¡HOLA MUNDO!",
                colorValue = 0xFF00FF00, // Green
                isScrolling = false,
                speed = 5.0f,
                scrollDirection = "RTL"
            )
        )
    }
}

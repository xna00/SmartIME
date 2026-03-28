package com.example.customsoftkeyboard.data

import android.content.ClipboardManager
import android.content.Context

object ClipboardHistory {
    private val history = mutableListOf<String>()
    private const val MAX_HISTORY_SIZE = 10

    fun addClip(text: String) {
        if (text.isNotBlank() && !history.contains(text)) {
            history.add(0, text)
            if (history.size > MAX_HISTORY_SIZE) {
                history.removeAt(history.size - 1)
            }
        }
    }

    fun getHistory(): List<String> {
        return history.toList()
    }

    fun clear() {
        history.clear()
    }

    fun getCurrentClip(context: Context): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = clipboard.primaryClip
        if (clip != null && clip.itemCount > 0) {
            val text = clip.getItemAt(0).text
            if (text != null) {
                return text.toString()
            }
        }
        return null
    }

    fun updateFromClipboard(context: Context) {
        val currentClip = getCurrentClip(context)
        if (currentClip != null) {
            addClip(currentClip)
        }
    }
}

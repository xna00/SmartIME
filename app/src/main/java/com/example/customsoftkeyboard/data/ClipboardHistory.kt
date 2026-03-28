package com.example.customsoftkeyboard.data

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri

sealed class ClipboardItem {
    data class TextItem(val text: String) : ClipboardItem()
    data class ImageItem(val uri: Uri, val bitmap: Bitmap? = null) : ClipboardItem()
}

object ClipboardHistory {
    private val history = mutableListOf<ClipboardItem>()
    private const val MAX_HISTORY_SIZE = 10

    fun addClip(item: ClipboardItem) {
        // 检查是否已存在相同项
        val exists = history.any { existingItem ->
            when {
                existingItem is ClipboardItem.TextItem && item is ClipboardItem.TextItem -> 
                    existingItem.text == item.text
                existingItem is ClipboardItem.ImageItem && item is ClipboardItem.ImageItem -> 
                    existingItem.uri == item.uri
                else -> false
            }
        }
        
        if (!exists) {
            history.add(0, item)
            if (history.size > MAX_HISTORY_SIZE) {
                history.removeAt(history.size - 1)
            }
        }
    }

    fun getHistory(): List<ClipboardItem> {
        return history.toList()
    }

    fun clear() {
        history.clear()
    }

    fun getCurrentClip(context: Context): ClipboardItem? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = clipboard.primaryClip
        if (clip != null && clip.itemCount > 0) {
            val item = clip.getItemAt(0)
            
            // 检查是否是图片
            val uri = item.uri
            if (uri != null) {
                return ClipboardItem.ImageItem(uri)
            }
            
            // 检查是否是文本
            val text = item.text
            if (text != null) {
                return ClipboardItem.TextItem(text.toString())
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

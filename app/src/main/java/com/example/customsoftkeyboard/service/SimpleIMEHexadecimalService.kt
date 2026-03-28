package com.example.customsoftkeyboard.service

import android.content.ClipboardManager
import android.content.Context
import android.inputmethodservice.InputMethodService
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.AbstractComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.customsoftkeyboard.compose.SimpleHexKeyboard
import com.example.customsoftkeyboard.data.ClipboardHistory
import com.example.customsoftkeyboard.data.ClipboardItem
import com.example.customsoftkeyboard.ui.theme.HexadecimalBoardTheme

class SimpleIMEHexadecimalService : InputMethodService(), LifecycleOwner,
    SavedStateRegistryOwner {

    private var lifecycleRegistry: LifecycleRegistry = LifecycleRegistry(this)
    private var clipboardManager: ClipboardManager? = null
    private var clipboardListener: ClipboardManager.OnPrimaryClipChangedListener? = null

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onCreateCandidatesView(): View? {
        return super.onCreateCandidatesView()
    }

    override fun onCreateExtractTextView(): View? {
        return super.onCreateExtractTextView()
    }
    
    override fun onCreateInputView(): View {
        window?.window?.decorView?.let { decorView ->
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
        }
        return object : AbstractComposeView(this) {
            @Composable
            override fun Content() {
                HexadecimalBoardTheme {
                    SimpleHexKeyboard(ime = this@SimpleIMEHexadecimalService)
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        
        // 初始化剪切板监听器
        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboardListener = ClipboardManager.OnPrimaryClipChangedListener {
            Log.d("SimpleIME", "剪切板内容已改变")
            val clip = clipboardManager?.primaryClip
            if (clip != null && clip.itemCount > 0) {
                val item = clip.getItemAt(0)
                
                // 检查是否是图片
                val uri = item.uri
                if (uri != null) {
                    Log.d("SimpleIME", "复制了图片: $uri")
                    // 添加图片到剪切板历史
                    ClipboardHistory.addClip(ClipboardItem.ImageItem(uri))
                    // 显示 Toast
                    Toast.makeText(
                        applicationContext,
                        "已复制图片",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    // 检查是否是文本
                    val text = item.text
                    if (text != null) {
                        val copiedText = text.toString()
                        Log.d("SimpleIME", "复制的内容: $copiedText")
                        // 添加到剪切板历史
                        ClipboardHistory.addClip(ClipboardItem.TextItem(copiedText))
                        // 显示 Toast
                        Toast.makeText(
                            applicationContext,
                            "已复制: ${if (copiedText.length > 20) copiedText.substring(0, 20) + "..." else copiedText}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
        clipboardManager?.addPrimaryClipChangedListener(clipboardListener!!)
        Log.d("SimpleIME", "剪切板监听器已注册")
    }

    override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(editorInfo, restarting)
        handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    }

    override fun onDestroy() {
        super.onDestroy()
        handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        
        // 移除剪切板监听器
        clipboardListener?.let {
            clipboardManager?.removePrimaryClipChangedListener(it)
        }
    }

    private fun handleLifecycleEvent(event: Lifecycle.Event) =
        lifecycleRegistry.handleLifecycleEvent(event)
}

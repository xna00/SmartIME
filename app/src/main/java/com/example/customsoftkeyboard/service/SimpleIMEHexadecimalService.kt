package com.example.customsoftkeyboard.service

import android.inputmethodservice.InputMethodService
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.AbstractComposeView
import com.example.customsoftkeyboard.compose.SimpleHexKeyboard
import com.example.customsoftkeyboard.ui.theme.HexadecimalBoardTheme

class SimpleIMEHexadecimalService : InputMethodService() {
    override fun onCreateInputView(): View {
        return object : AbstractComposeView(this) {
            @Composable
            override fun Content() {
                HexadecimalBoardTheme {
                    SimpleHexKeyboard(ime = this@SimpleIMEHexadecimalService)
                }
            }
        }
    }
}
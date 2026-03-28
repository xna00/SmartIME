package com.example.customsoftkeyboard.view

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.AbstractComposeView
import com.example.customsoftkeyboard.compose.HexadecimalKeyBoard
import com.example.customsoftkeyboard.ui.theme.HexadecimalBoardTheme

class ComposeHexadecimalKeyBoardView(context: Context) : AbstractComposeView(context) {
    @Composable
    override fun Content() {
        HexadecimalBoardTheme {
            HexadecimalKeyBoard()
        }
    }
}
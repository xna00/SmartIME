package com.example.customsoftkeyboard.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.example.customsoftkeyboard.R
import com.example.customsoftkeyboard.models.SimpleKeyAction
import com.example.customsoftkeyboard.models.SimpleKeyItem
import com.example.customsoftkeyboard.models.SimpleKeyType
import com.example.customsoftkeyboard.service.SimpleIMEHexadecimalService

@Composable
fun SimpleHexKeyboard(ime: SimpleIMEHexadecimalService?) {
    var isUpperCase by remember { mutableStateOf(false) }
    var showSymbols by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        if (showSymbols) {
            // 符号键盘
            SymbolKeyboard(
                ime = ime,
                onToggleSymbols = { showSymbols = false }
            )
        } else {
            // 字母键盘
            QwertyKeyboard(
                ime = ime,
                isUpperCase = isUpperCase,
                onToggleCase = { isUpperCase = !isUpperCase },
                onToggleSymbols = { showSymbols = true }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun QwertyKeyboard(
    ime: SimpleIMEHexadecimalService?,
    isUpperCase: Boolean,
    onToggleCase: () -> Unit,
    onToggleSymbols: () -> Unit
) {
    // 第一行：QWERTYUIOP
    Row(modifier = Modifier.fillMaxWidth()) {
        val row1 = if (isUpperCase) "QWERTYUIOP" else "qwertyuiop"
        row1.forEach { char ->
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(char.toString()),
                    type = SimpleKeyType.Text(char.toString())
                ),
                ime = ime,
                modifier = Modifier.weight(1f)
            )
        }
    }

    // 第二行：ASDFGHJKL
    Row(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.weight(0.5f))
        val row2 = if (isUpperCase) "ASDFGHJKL" else "asdfghjkl"
        row2.forEach { char ->
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(char.toString()),
                    type = SimpleKeyType.Text(char.toString())
                ),
                ime = ime,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.weight(0.5f))
    }

    // 第三行：Shift + ZXCVBNM + 删除
    Row(modifier = Modifier.fillMaxWidth()) {
        // Shift键
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(""),
                type = SimpleKeyType.Text(if (isUpperCase) "⇧" else "↑")
            ),
            ime = ime,
            onAction = onToggleCase,
            modifier = Modifier.weight(1.5f)
        )

        val row3 = if (isUpperCase) "ZXCVBNM" else "zxcvbnm"
        row3.forEach { char ->
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(char.toString()),
                    type = SimpleKeyType.Text(char.toString())
                ),
                ime = ime,
                modifier = Modifier.weight(1f)
            )
        }

        // 删除键
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.Delete,
                type = SimpleKeyType.Icon(
                    ImageVector.vectorResource(R.drawable.ic_delete_text)
                )
            ),
            ime = ime,
            modifier = Modifier.weight(1.5f)
        )
    }

    // 第四行：符号切换、逗号、空格、句号、回车
    Row(modifier = Modifier.fillMaxWidth()) {
        // 符号切换键
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(""),
                type = SimpleKeyType.Text("123")
            ),
            ime = ime,
            onAction = onToggleSymbols,
            modifier = Modifier.weight(1.5f)
        )

        // 逗号
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(","),
                type = SimpleKeyType.Text(",")
            ),
            ime = ime,
            modifier = Modifier.weight(1f)
        )

        // 空格键
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(" "),
                type = SimpleKeyType.Text("空格")
            ),
            ime = ime,
            modifier = Modifier.weight(4f)
        )

        // 句号
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText("."),
                type = SimpleKeyType.Text(".")
            ),
            ime = ime,
            modifier = Modifier.weight(1f)
        )

        // 回车键
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.Enter,
                type = SimpleKeyType.Text("↵")
            ),
            ime = ime,
            modifier = Modifier.weight(1.5f)
        )
    }
}

@Composable
private fun SymbolKeyboard(
    ime: SimpleIMEHexadecimalService?,
    onToggleSymbols: () -> Unit
) {
    // 第一行：数字 1-0
    Row(modifier = Modifier.fillMaxWidth()) {
        "1234567890".forEach { char ->
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(char.toString()),
                    type = SimpleKeyType.Text(char.toString())
                ),
                ime = ime,
                modifier = Modifier.weight(1f)
            )
        }
    }

    // 第二行：常用符号
    Row(modifier = Modifier.fillMaxWidth()) {
        listOf("@", "#", "$", "%", "&", "*", "-", "+", "(", ")").forEach { symbol ->
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(symbol),
                    type = SimpleKeyType.Text(symbol)
                ),
                ime = ime,
                modifier = Modifier.weight(1f)
            )
        }
    }

    // 第三行：更多符号
    Row(modifier = Modifier.fillMaxWidth()) {
        listOf("!", "\"", "'", ":", ";", "/", "?", "<", ">", "=").forEach { symbol ->
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(symbol),
                    type = SimpleKeyType.Text(symbol)
                ),
                ime = ime,
                modifier = Modifier.weight(1f)
            )
        }
    }

    // 第四行：返回字母、空格、删除
    Row(modifier = Modifier.fillMaxWidth()) {
        // 返回字母键盘
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(""),
                type = SimpleKeyType.Text("ABC")
            ),
            ime = ime,
            onAction = onToggleSymbols,
            modifier = Modifier.weight(2f)
        )

        // 空格键
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(" "),
                type = SimpleKeyType.Text("空格")
            ),
            ime = ime,
            modifier = Modifier.weight(6f)
        )

        // 删除键
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.Delete,
                type = SimpleKeyType.Icon(
                    ImageVector.vectorResource(R.drawable.ic_delete_text)
                )
            ),
            ime = ime,
            modifier = Modifier.weight(2f)
        )
    }
}

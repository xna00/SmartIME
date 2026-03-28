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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // 第一行：数字 7-9, A-C, 删除键
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("7", "8", "9", "A", "B", "C").forEach {
                SimpleHexKey(
                    key = SimpleKeyItem(
                        action = SimpleKeyAction.CommitText(it),
                        type = SimpleKeyType.Text(it)
                    ),
                    ime = ime,
                    modifier = Modifier.weight(1.0f)
                )
            }
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.Delete,
                    type = SimpleKeyType.Icon(
                        ImageVector.vectorResource(R.drawable.ic_delete_text)
                    )
                ),
                ime = ime,
                modifier = Modifier.weight(1.0f)
            )
        }

        // 第二行：数字 4-6, D-F, 完成键
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("4", "5", "6", "D", "E", "F").forEach {
                SimpleHexKey(
                    key = SimpleKeyItem(
                        action = SimpleKeyAction.CommitText(it),
                        type = SimpleKeyType.Text(it)
                    ),
                    ime = ime,
                    modifier = Modifier.weight(1.0f)
                )
            }
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.Done,
                    type = SimpleKeyType.Icon(Icons.Default.Done)
                ),
                ime = ime,
                modifier = Modifier.weight(1.0f)
            )
        }

        // 第三行：数字 0-3, 特殊符号, 空格, 回车键
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("0", "1", "2", "3", "-", "0x").forEach {
                SimpleHexKey(
                    key = SimpleKeyItem(
                        action = SimpleKeyAction.CommitText(it),
                        type = SimpleKeyType.Text(it)
                    ),
                    ime = ime,
                    modifier = Modifier.weight(1.0f)
                )
            }
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(" "),
                    type = SimpleKeyType.Text(" ")
                ),
                ime = ime,
                modifier = Modifier.weight(1.0f)
            )
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.Enter,
                    type = SimpleKeyType.Icon(
                        ImageVector.vectorResource(R.drawable.ic_enter)
                    )
                ),
                ime = ime,
                modifier = Modifier.weight(1.0f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}
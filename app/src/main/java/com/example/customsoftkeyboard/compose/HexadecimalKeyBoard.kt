package com.example.customsoftkeyboard.compose

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.customsoftkeyboard.R
import com.example.customsoftkeyboard.models.KeyAction
import com.example.customsoftkeyboard.models.KeyItem
import com.example.customsoftkeyboard.models.KeyType
import com.example.customsoftkeyboard.ui.theme.HexadecimalBoardTheme

@Composable
fun HexadecimalKeyBoard() {
    val hexadecimalKeySymbols = listOf(
        "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f",
        "-", "0x", ".", "p",
    ).chunked(7)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        )
        GenerateRowWithKeyTexts(itemsText = hexadecimalKeySymbols[2]) {
            HexadecimalKey(
                key = KeyItem(
                    keyAction = KeyAction.Delete,
                    keyType = KeyType.KeyIcon(
                        icon = ImageVector.vectorResource(R.drawable.ic_delete_text),
                        description = R.string.clear
                    )
                ),
                vibrateOnClick = true,
                soundOnClick = true,
                keyPadding = 2,
                keyHeight = 54f,
                keyWidth = 60f,
                keyBorderWidth = 1f,
                keyRadius = 5f,
                modifier = Modifier.weight(1f)
            )
        }
        GenerateRowWithKeyTexts(itemsText = hexadecimalKeySymbols[1]) {
            HexadecimalKey(
                key = KeyItem(
                    keyAction = KeyAction.Done,
                    keyType = KeyType.KeyIcon(
                        icon = Icons.Default.Done,
                        description = R.string.done
                    )
                ),
                vibrateOnClick = true,
                soundOnClick = true,
                keyPadding = 2,
                keyHeight = 54f,
                keyWidth = 60f,
                keyBorderWidth = 1f,
                keyRadius = 5f,
                modifier = Modifier.weight(1f)
            )
        }

        GenerateRowWithKeyTexts(itemsText = hexadecimalKeySymbols[0]) {
            HexadecimalKey(
                key = KeyItem(
                    keyAction = KeyAction.CommitText(text = " "),
                    keyType = KeyType.KeyText(
                        value = " ",
                        description = R.string.space
                    )
                ),
                vibrateOnClick = true,
                soundOnClick = true,
                keyPadding = 2,
                keyHeight = 54f,
                keyWidth = 60f,
                keyBorderWidth = 1f,
                keyRadius = 5f,
                modifier = Modifier.weight(2f)
            )
            HexadecimalKey(
                key = KeyItem(
                    keyAction = KeyAction.Enter,
                    keyType = KeyType.KeyIcon(
                        icon = ImageVector.vectorResource(R.drawable.ic_enter),
                        description = R.string.enter
                    )
                ),
                vibrateOnClick = true,
                soundOnClick = true,
                keyPadding = 2,
                keyHeight = 54f,
                keyWidth = 60f,
                keyBorderWidth = 1f,
                keyRadius = 5f,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) 60.dp else 10.dp)
        )
    }
}

@Composable
private fun GenerateRowWithKeyTexts(
    itemsText: List<String>,
    rightKey: @Composable () -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        for (item in itemsText) {
            HexadecimalKey(
                key = KeyItem(
                    keyAction = KeyAction.CommitText(text = item),
                    keyType = KeyType.KeyText(value = item)
                ),
                vibrateOnClick = true,
                soundOnClick = true,
                keyPadding = 2,
                keyHeight = 54f,
                keyWidth = 60f,
                keyBorderWidth = 1f,
                keyRadius = 5f,
                modifier = Modifier.weight(1f)
            )
        }
        rightKey()
    }
}

@Preview
@Composable
fun HexadecimalKeyBoardPreview() {
    HexadecimalBoardTheme() {
        HexadecimalKeyBoard()
    }
}
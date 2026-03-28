package com.example.customsoftkeyboard.compose

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.example.customsoftkeyboard.models.SimpleKeyAction
import com.example.customsoftkeyboard.models.SimpleKeyItem
import com.example.customsoftkeyboard.models.SimpleKeyType
import com.example.customsoftkeyboard.service.SimpleIMEHexadecimalService

@Composable
fun SimpleHexKey(
    key: SimpleKeyItem,
    ime: SimpleIMEHexadecimalService?,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val backgroundColor = MaterialTheme.colorScheme.secondary
    val textColor = MaterialTheme.colorScheme.onSecondary
    val borderColor = MaterialTheme.colorScheme.outline
    val view = LocalView.current

    fun handleKeyAction() {
        // 如果有自定义的 onAction，优先使用它，不执行默认操作
        if (onAction != null) {
            onAction.invoke()
            return
        }
        
        // 否则执行默认的按键操作
        when (val action = key.action) {
            is SimpleKeyAction.CommitText -> {
                if (action.text.isNotEmpty()) {
                    ime?.currentInputConnection?.commitText(action.text, 1)
                }
            }
            SimpleKeyAction.Delete -> {
                ime?.currentInputConnection?.deleteSurroundingText(1, 0)
            }
            SimpleKeyAction.Done -> {
                ime?.requestHideSelf(0)
            }
            SimpleKeyAction.Enter -> {
                ime?.currentInputConnection?.commitText("\n", 1)
            }
        }
    }

    Box(
        modifier = modifier
            .size(60.dp, 54.dp)
            .padding(2.dp)
            .clip(RoundedCornerShape(5.dp))
            .border(1.dp, borderColor, RoundedCornerShape(5.dp))
            .background(backgroundColor)
            .clickable {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                handleKeyAction()
            }
    ) {
        when (val type = key.type) {
            is SimpleKeyType.Text -> {
                Text(
                    text = type.value,
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            is SimpleKeyType.Icon -> {
                Icon(
                    imageVector = type.icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

package com.example.customsoftkeyboard.compose

import android.content.Context.AUDIO_SERVICE
import android.media.AudioManager
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.customsoftkeyboard.R
import com.example.customsoftkeyboard.models.KeyAction
import com.example.customsoftkeyboard.models.KeyItem
import com.example.customsoftkeyboard.models.KeyType
import com.example.customsoftkeyboard.service.IMEHexadecimalService
import com.example.customsoftkeyboard.ui.theme.HexadecimalBoardTheme
import com.example.customsoftkeyboard.utils.performKeyAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val MINUTE_IN_MILLISECONDS = 60000L
private const val REPEATABLE_ACTION_TIME_DELAY = 60L

@Composable
fun HexadecimalKey(
    key: KeyItem,
    keyPadding: Int,
    keyHeight: Float,
    keyWidth: Float,
    keyBorderWidth: Float,
    keyRadius: Float,
    vibrateOnClick: Boolean,
    soundOnClick: Boolean,
    modifier: Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val context = LocalContext.current
    val ime = context as? IMEHexadecimalService


    val coroutineScope = rememberCoroutineScope()
    val longClickPressed = remember { mutableStateOf(false) }

    val view = LocalView.current
    val audioManager = context.getSystemService(AUDIO_SERVICE) as AudioManager

    val backgroundColor =
        if (!isPressed) {
            MaterialTheme.colorScheme.secondary
        } else {
            MaterialTheme.colorScheme.primary
        }
    val keyInfoColor =
        if (!isPressed) {
            MaterialTheme.colorScheme.onSecondary
        } else {
            MaterialTheme.colorScheme.onPrimary
        }


    val keyBorderColour = MaterialTheme.colorScheme.outline

    fun soundAndVibrate() {
        if (vibrateOnClick) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
        if (soundOnClick) {
            audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK, .1f)
        }
    }

    fun onLongClick() {
        if (key.keyAction != KeyAction.Done) {
            longClickPressed.value = true
            coroutineScope.launch(Dispatchers.IO) {
                withTimeout(MINUTE_IN_MILLISECONDS) {
                    while (true) {
                        performKeyAction(
                            action = key.keyAction,
                            ime = ime,
                        )
                        delay(
                            REPEATABLE_ACTION_TIME_DELAY
                        )
                    }
                }
            }
        } else {
            performKeyAction(
                action = key.keyAction,
                ime = ime,
            )
        }
        soundAndVibrate()
    }

    LaunchedEffect(key1 = isPressed, key2 = longClickPressed) {
        if (isPressed) {
            soundAndVibrate()
        } else {
            if (longClickPressed.value) {
                coroutineScope.coroutineContext.cancelChildren()
                longClickPressed.value = false
            }
        }
    }

    val keyboardKeyModifier =
        modifier
            .height(keyHeight.dp)
            .defaultMinSize(minWidth = keyWidth.dp)
            .padding(keyPadding.dp)
            .clip(RoundedCornerShape(keyRadius.dp))
            .then(
                if (keyBorderWidth > 0.0) {
                    Modifier.border(
                        keyBorderWidth.dp,
                        keyBorderColour,
                        shape = RoundedCornerShape(keyRadius.dp),
                    )
                } else {
                    (Modifier)
                },
            )
            .background(color = backgroundColor)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    performKeyAction(
                        action = key.keyAction,
                        ime = ime,
                    )
                },
                onLongClick = {
                    onLongClick()
                }
            )

    Box(
        modifier = keyboardKeyModifier
    ) {
        when (val type = key.keyType) {
            is KeyType.KeyText -> {
                Text(
                    text = type.value,
                    style = MaterialTheme.typography.titleMedium,
                    color = keyInfoColor,
                    modifier = Modifier.align(Alignment.Center),
                )
                if (type.showDescription) {
                    Text(
                        text = "(${stringResource(type.description!!)})",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Serif,
                        color = keyInfoColor,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }

            is KeyType.KeyIcon -> {
                Icon(
                    imageVector = type.icon,
                    contentDescription = stringResource(
                        type.description ?: R.string.description_not_available
                    ),
                    tint = keyInfoColor,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Preview
@Composable
private fun HexadecimalKeyPreview() {
    HexadecimalBoardTheme(true) {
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
            modifier = Modifier
        )
    }
}
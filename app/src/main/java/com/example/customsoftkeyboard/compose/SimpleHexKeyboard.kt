package com.example.customsoftkeyboard.compose

import android.content.ClipDescription
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.view.inputmethod.InputMethodManager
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import com.example.customsoftkeyboard.R
import com.example.customsoftkeyboard.models.SimpleKeyAction
import com.example.customsoftkeyboard.models.SimpleKeyItem
import com.example.customsoftkeyboard.models.SimpleKeyType
import com.example.customsoftkeyboard.service.SimpleIMEHexadecimalService
import com.example.customsoftkeyboard.ime.*
import com.example.customsoftkeyboard.data.ClipboardHistory
import com.example.customsoftkeyboard.data.ClipboardItem

enum class KeyboardMode {
    QWERTY,
    NINE_KEY,
    DOUBLE_PINYIN
}

@Composable
fun SimpleHexKeyboard(ime: SimpleIMEHexadecimalService?) {
    var isUpperCase by remember { mutableStateOf(false) }
    var showSymbols by remember { mutableStateOf(false) }
    var isChineseMode by remember { mutableStateOf(true) }
    var keyboardMode by remember { mutableStateOf(KeyboardMode.QWERTY) }
    
    val qwertyEngine = remember { 
        PinyinInputEngine(QwertyKeyMapping(), TriePinyinSplitter()) 
    }
    val nineKeyEngine = remember { 
        PinyinInputEngine(NineKeyMapping(), MultiPinyinSplitter()) 
    }
    
    var currentPinyin by remember { mutableStateOf("") }
    var candidates by remember { mutableStateOf(listOf<String>()) }
    var splits by remember { mutableStateOf(listOf<List<String>>()) }
    val context = LocalContext.current
    var showClipboardHistory by remember { mutableStateOf(false) }
    var clipboardHistory by remember { mutableStateOf(listOf<ClipboardItem>()) }

    fun updateState() {
        val engine = when (keyboardMode) {
            KeyboardMode.QWERTY, KeyboardMode.DOUBLE_PINYIN -> qwertyEngine
            KeyboardMode.NINE_KEY -> nineKeyEngine
        }
        currentPinyin = engine.getCurrentPinyins().joinToString("")
        candidates = engine.getCandidates()
        splits = if (keyboardMode == KeyboardMode.NINE_KEY) {
            val splitter = MultiPinyinSplitter()
            splitter.split(engine.getInputBuffer()).map { it.pinyins }
        } else {
            emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
    ) {
        if (showClipboardHistory) {
            ClipboardHistoryView(
                clipboardHistory = clipboardHistory,
                onClipboardItemSelected = { item ->
                    when (item) {
                        is ClipboardItem.TextItem -> {
                            ime?.currentInputConnection?.commitText(item.text, 1)
                        }
                        is ClipboardItem.ImageItem -> {
                            commitImage(ime, context, item.uri)
                        }
                    }
                    showClipboardHistory = false
                },
                onClose = {
                    showClipboardHistory = false
                }
            )
        }

        if (!showClipboardHistory) {
            CandidateBar(
                pinyin = currentPinyin,
                candidates = candidates,
                isChineseMode = isChineseMode,
                onCandidateSelected = { candidate ->
                    val engine = when (keyboardMode) {
                        KeyboardMode.QWERTY, KeyboardMode.DOUBLE_PINYIN -> qwertyEngine
                        KeyboardMode.NINE_KEY -> nineKeyEngine
                    }
                    val text = engine.selectCandidate(candidates.indexOf(candidate))
                    if (text != null) {
                        ime?.currentInputConnection?.commitText(text, 1)
                    }
                    updateState()
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (showSymbols && !showClipboardHistory) {
            SymbolKeyboard(
                ime = ime,
                onToggleSymbols = { showSymbols = false }
            )
        } else if (!showClipboardHistory) {
            when (keyboardMode) {
                KeyboardMode.QWERTY -> QwertyKeyboard(
                    ime = ime,
                    isUpperCase = isUpperCase,
                    isChineseMode = isChineseMode,
                    engine = qwertyEngine,
                    onStateUpdate = { updateState() },
                    onToggleCase = { isUpperCase = !isUpperCase },
                    onToggleSymbols = { showSymbols = true },
                    onToggleLanguage = { 
                        isChineseMode = !isChineseMode
                        qwertyEngine.clear()
                        updateState()
                    },
                    onToggleKeyboard = { keyboardMode = KeyboardMode.NINE_KEY }
                )
                KeyboardMode.NINE_KEY -> NineKeyKeyboard(
                    ime = ime,
                    isChineseMode = isChineseMode,
                    engine = nineKeyEngine,
                    splits = splits,
                    onSplitSelected = { index ->
                        nineKeyEngine.selectSplit(index)
                        updateState()
                    },
                    onStateUpdate = { updateState() },
                    onToggleSymbols = { showSymbols = true },
                    onToggleLanguage = { 
                        isChineseMode = !isChineseMode
                        nineKeyEngine.clear()
                        updateState()
                    },
                    onToggleKeyboard = { keyboardMode = KeyboardMode.QWERTY }
                )
                KeyboardMode.DOUBLE_PINYIN -> DoublePinyinKeyboard(
                    ime = ime,
                    isChineseMode = isChineseMode,
                    engine = qwertyEngine,
                    onStateUpdate = { updateState() },
                    onToggleSymbols = { showSymbols = true },
                    onToggleLanguage = { 
                        isChineseMode = !isChineseMode
                        qwertyEngine.clear()
                        updateState()
                    },
                    onToggleKeyboard = { keyboardMode = KeyboardMode.QWERTY }
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(""),
                    type = SimpleKeyType.Text("🌐")
                ),
                ime = ime,
                onAction = {
                    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.showInputMethodPicker()
                },
                modifier = Modifier.weight(1f)
            )
            
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(""),
                    type = SimpleKeyType.Text("🎨")
                ),
                ime = ime,
                onAction = {
                    commitRandomImage(ime, context)
                },
                modifier = Modifier.weight(1f)
            )
            
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(""),
                    type = SimpleKeyType.Text("📋")
                ),
                ime = ime,
                onAction = {
                    ClipboardHistory.updateFromClipboard(context)
                    clipboardHistory = ClipboardHistory.getHistory()
                    showClipboardHistory = !showClipboardHistory
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun QwertyKeyboard(
    ime: SimpleIMEHexadecimalService?,
    isUpperCase: Boolean,
    isChineseMode: Boolean,
    engine: PinyinInputEngine,
    onStateUpdate: () -> Unit,
    onToggleCase: () -> Unit,
    onToggleSymbols: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleKeyboard: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        val row1 = if (isUpperCase) "QWERTYUIOP" else "qwertyuiop"
        row1.forEach { char ->
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(char.toString()),
                    type = SimpleKeyType.Text(char.toString())
                ),
                ime = ime,
                onAction = {
                    if (isChineseMode && !isUpperCase) {
                        engine.processKey(char.lowercaseChar())
                        onStateUpdate()
                    } else {
                        ime?.currentInputConnection?.commitText(char.toString(), 1)
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }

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
                onAction = {
                    if (isChineseMode && !isUpperCase) {
                        engine.processKey(char.lowercaseChar())
                        onStateUpdate()
                    } else {
                        ime?.currentInputConnection?.commitText(char.toString(), 1)
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.weight(0.5f))
    }

    Row(modifier = Modifier.fillMaxWidth()) {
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
                onAction = {
                    if (isChineseMode && !isUpperCase) {
                        engine.processKey(char.lowercaseChar())
                        onStateUpdate()
                    } else {
                        ime?.currentInputConnection?.commitText(char.toString(), 1)
                    }
                },
                modifier = Modifier.weight(1f)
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
            onAction = {
                if (isChineseMode && engine.isActive()) {
                    engine.deleteLast()
                    onStateUpdate()
                } else {
                    ime?.currentInputConnection?.deleteSurroundingText(1, 0)
                }
            },
            modifier = Modifier.weight(1.5f)
        )
    }

    Row(modifier = Modifier.fillMaxWidth()) {
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(""),
                type = SimpleKeyType.Text(if (isChineseMode) "中" else "英")
            ),
            ime = ime,
            onAction = onToggleLanguage,
            modifier = Modifier.weight(1.5f)
        )

        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(""),
                type = SimpleKeyType.Text("123")
            ),
            ime = ime,
            onAction = onToggleSymbols,
            modifier = Modifier.weight(1.5f)
        )

        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(""),
                type = SimpleKeyType.Text("九键")
            ),
            ime = ime,
            onAction = onToggleKeyboard,
            modifier = Modifier.weight(1f)
        )

        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(" "),
                type = SimpleKeyType.Text("空格")
            ),
            ime = ime,
            onAction = {
                if (isChineseMode && engine.isActive()) {
                    val firstCandidate = engine.getFirstCandidate()
                    if (firstCandidate != null) {
                        val text = engine.selectCandidate(0)
                        if (text != null) {
                            ime?.currentInputConnection?.commitText(text, 1)
                        }
                        onStateUpdate()
                    } else {
                        ime?.currentInputConnection?.commitText(" ", 1)
                    }
                } else {
                    ime?.currentInputConnection?.commitText(" ", 1)
                }
            },
            modifier = Modifier.weight(3f)
        )

        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText("."),
                type = SimpleKeyType.Text(".")
            ),
            ime = ime,
            modifier = Modifier.weight(1f)
        )

        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.Enter,
                type = SimpleKeyType.Text("↵")
            ),
            ime = ime,
            onAction = {
                if (isChineseMode && engine.isActive()) {
                    val pinyin = engine.getCurrentPinyins().joinToString("")
                    ime?.currentInputConnection?.commitText(pinyin, 1)
                    engine.clear()
                    onStateUpdate()
                } else {
                    ime?.currentInputConnection?.commitText("\n", 1)
                }
            },
            modifier = Modifier.weight(1.5f)
        )
    }
}

@Composable
private fun NineKeyKeyboard(
    ime: SimpleIMEHexadecimalService?,
    isChineseMode: Boolean,
    engine: PinyinInputEngine,
    splits: List<List<String>>,
    onSplitSelected: (Int) -> Unit,
    onStateUpdate: () -> Unit,
    onToggleSymbols: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleKeyboard: () -> Unit
) {
    val keyLabels = mapOf(
        '2' to "ABC",
        '3' to "DEF",
        '4' to "GHI",
        '5' to "JKL",
        '6' to "MNO",
        '7' to "PQRS",
        '8' to "TUV",
        '9' to "WXYZ"
    )

    Row(modifier = Modifier.fillMaxWidth()) {
        VerticalSplitSelector(
            splits = splits,
            onSplitSelected = onSplitSelected,
            modifier = Modifier.weight(0.8f)
        )

        Column(modifier = Modifier.weight(4f)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf('1', '2', '3').forEach { key ->
                    SimpleHexKey(
                        key = SimpleKeyItem(
                            action = SimpleKeyAction.CommitText(key.toString()),
                            type = SimpleKeyType.Text(key.toString() + "\n" + (keyLabels[key] ?: ""))
                        ),
                        ime = ime,
                        onAction = {
                            if (key in '2'..'9') {
                                engine.processKey(key)
                                onStateUpdate()
                            }
                        },
                        modifier = Modifier.weight(1f)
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
                    onAction = {
                        if (engine.isActive()) {
                            engine.deleteLast()
                            onStateUpdate()
                        } else {
                            ime?.currentInputConnection?.deleteSurroundingText(1, 0)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf('4', '5', '6').forEach { key ->
                    SimpleHexKey(
                        key = SimpleKeyItem(
                            action = SimpleKeyAction.CommitText(key.toString()),
                            type = SimpleKeyType.Text(key.toString() + "\n" + (keyLabels[key] ?: ""))
                        ),
                        ime = ime,
                        onAction = {
                            engine.processKey(key)
                            onStateUpdate()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                SimpleHexKey(
                    key = SimpleKeyItem(
                        action = SimpleKeyAction.Enter,
                        type = SimpleKeyType.Text("↵")
                    ),
                    ime = ime,
                    onAction = {
                        if (engine.isActive()) {
                            val pinyin = engine.getCurrentPinyins().joinToString("")
                            ime?.currentInputConnection?.commitText(pinyin, 1)
                            engine.clear()
                            onStateUpdate()
                        } else {
                            ime?.currentInputConnection?.commitText("\n", 1)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf('7', '8', '9').forEach { key ->
                    SimpleHexKey(
                        key = SimpleKeyItem(
                            action = SimpleKeyAction.CommitText(key.toString()),
                            type = SimpleKeyType.Text(key.toString() + "\n" + (keyLabels[key] ?: ""))
                        ),
                        ime = ime,
                        onAction = {
                            engine.processKey(key)
                            onStateUpdate()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                SimpleHexKey(
                    key = SimpleKeyItem(
                        action = SimpleKeyAction.CommitText(""),
                        type = SimpleKeyType.Text("重输")
                    ),
                    ime = ime,
                    onAction = {
                        engine.clear()
                        onStateUpdate()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                SimpleHexKey(
                    key = SimpleKeyItem(
                        action = SimpleKeyAction.CommitText(""),
                        type = SimpleKeyType.Text(if (isChineseMode) "中" else "英")
                    ),
                    ime = ime,
                    onAction = onToggleLanguage,
                    modifier = Modifier.weight(1f)
                )
                SimpleHexKey(
                    key = SimpleKeyItem(
                        action = SimpleKeyAction.CommitText(""),
                        type = SimpleKeyType.Text("123")
                    ),
                    ime = ime,
                    onAction = onToggleSymbols,
                    modifier = Modifier.weight(1f)
                )
                SimpleHexKey(
                    key = SimpleKeyItem(
                        action = SimpleKeyAction.CommitText("0"),
                        type = SimpleKeyType.Text("0\n ")
                    ),
                    ime = ime,
                    onAction = {
                        ime?.currentInputConnection?.commitText(" ", 1)
                    },
                    modifier = Modifier.weight(1f)
                )
                SimpleHexKey(
                    key = SimpleKeyItem(
                        action = SimpleKeyAction.CommitText(""),
                        type = SimpleKeyType.Text("全键")
                    ),
                    ime = ime,
                    onAction = onToggleKeyboard,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DoublePinyinKeyboard(
    ime: SimpleIMEHexadecimalService?,
    isChineseMode: Boolean,
    engine: PinyinInputEngine,
    onStateUpdate: () -> Unit,
    onToggleSymbols: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleKeyboard: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        "qwertyuiop".forEach { char ->
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(char.toString()),
                    type = SimpleKeyType.Text(char.toString())
                ),
                ime = ime,
                onAction = {
                    if (isChineseMode) {
                        engine.processKey(char)
                        onStateUpdate()
                    } else {
                        ime?.currentInputConnection?.commitText(char.toString(), 1)
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }

    Row(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.weight(0.5f))
        "asdfghjkl".forEach { char ->
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(char.toString()),
                    type = SimpleKeyType.Text(char.toString())
                ),
                ime = ime,
                onAction = {
                    if (isChineseMode) {
                        engine.processKey(char)
                        onStateUpdate()
                    } else {
                        ime?.currentInputConnection?.commitText(char.toString(), 1)
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.weight(0.5f))
    }

    Row(modifier = Modifier.fillMaxWidth()) {
        "zxcvbnm".forEach { char ->
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(char.toString()),
                    type = SimpleKeyType.Text(char.toString())
                ),
                ime = ime,
                onAction = {
                    if (isChineseMode) {
                        engine.processKey(char)
                        onStateUpdate()
                    } else {
                        ime?.currentInputConnection?.commitText(char.toString(), 1)
                    }
                },
                modifier = Modifier.weight(1f)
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
            onAction = {
                if (isChineseMode && engine.isActive()) {
                    engine.deleteLast()
                    onStateUpdate()
                } else {
                    ime?.currentInputConnection?.deleteSurroundingText(1, 0)
                }
            },
            modifier = Modifier.weight(1f)
        )
    }

    Row(modifier = Modifier.fillMaxWidth()) {
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(""),
                type = SimpleKeyType.Text(if (isChineseMode) "中" else "英")
            ),
            ime = ime,
            onAction = onToggleLanguage,
            modifier = Modifier.weight(1f)
        )
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(""),
                type = SimpleKeyType.Text("123")
            ),
            ime = ime,
            onAction = onToggleSymbols,
            modifier = Modifier.weight(1f)
        )
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(""),
                type = SimpleKeyType.Text("全拼")
            ),
            ime = ime,
            onAction = onToggleKeyboard,
            modifier = Modifier.weight(1f)
        )
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(" "),
                type = SimpleKeyType.Text("空格")
            ),
            ime = ime,
            onAction = {
                if (isChineseMode && engine.isActive()) {
                    val firstCandidate = engine.getFirstCandidate()
                    if (firstCandidate != null) {
                        val text = engine.selectCandidate(0)
                        if (text != null) {
                            ime?.currentInputConnection?.commitText(text, 1)
                        }
                        onStateUpdate()
                    } else {
                        ime?.currentInputConnection?.commitText(" ", 1)
                    }
                } else {
                    ime?.currentInputConnection?.commitText(" ", 1)
                }
            },
            modifier = Modifier.weight(3f)
        )
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.Enter,
                type = SimpleKeyType.Text("↵")
            ),
            ime = ime,
            onAction = {
                if (isChineseMode && engine.isActive()) {
                    val pinyin = engine.getCurrentPinyins().joinToString("")
                    ime?.currentInputConnection?.commitText(pinyin, 1)
                    engine.clear()
                    onStateUpdate()
                } else {
                    ime?.currentInputConnection?.commitText("\n", 1)
                }
            },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SymbolKeyboard(
    ime: SimpleIMEHexadecimalService?,
    onToggleSymbols: () -> Unit
) {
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

    Row(modifier = Modifier.fillMaxWidth()) {
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(""),
                type = SimpleKeyType.Text("ABC")
            ),
            ime = ime,
            onAction = onToggleSymbols,
            modifier = Modifier.weight(2f)
        )

        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(" "),
                type = SimpleKeyType.Text("空格")
            ),
            ime = ime,
            modifier = Modifier.weight(6f)
        )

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

private fun commitImage(
    ime: SimpleIMEHexadecimalService?,
    context: Context,
    imageUri: Uri
) {
    val editorInfo = ime?.currentInputEditorInfo ?: return
    val inputConnection = ime.currentInputConnection ?: return
    
    val mimeTypes = EditorInfoCompat.getContentMimeTypes(editorInfo)
    val supportsImages = mimeTypes.any { it.startsWith("image/") }
    
    if (supportsImages) {
        val inputContentInfo = InputContentInfoCompat(
            imageUri,
            ClipDescription("image", arrayOf("image/png", "image/jpeg", "image/gif")),
            null
        )
        
        val flags = InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION
        
        try {
            inputContentInfo.requestPermission()
            InputConnectionCompat.commitContent(inputConnection, editorInfo, inputContentInfo, flags, null)
        } catch (e: Exception) {
            e.printStackTrace()
            InputConnectionCompat.commitContent(inputConnection, editorInfo, inputContentInfo, 0, null)
        }
    } else {
        ime.currentInputConnection?.commitText("[图片]", 1)
    }
}

private fun commitRandomImage(
    ime: SimpleIMEHexadecimalService?,
    context: Context
) {
    val imageData = generateRandomImage()
    
    val tempFile = java.io.File(context.cacheDir, "random_image_${System.currentTimeMillis()}.png")
    try {
        java.io.FileOutputStream(tempFile).use { outputStream ->
            outputStream.write(imageData)
        }
        
        val imageUri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        
        commitImage(ime, context, imageUri)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun generateRandomImage(): ByteArray {
    val width = 200
    val height = 200
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    
    val random = java.util.Random()
    val colors = IntArray(width * height)
    for (i in colors.indices) {
        val r = random.nextInt(256)
        val g = random.nextInt(256)
        val b = random.nextInt(256)
        colors[i] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }
    bitmap.setPixels(colors, 0, width, 0, 0, width, height)
    
    val outputStream = java.io.ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
    bitmap.recycle()
    
    return outputStream.toByteArray()
}

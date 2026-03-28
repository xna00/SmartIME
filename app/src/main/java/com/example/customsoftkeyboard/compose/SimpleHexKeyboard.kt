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
import com.example.customsoftkeyboard.ime.ChineseInputEngine
import com.example.customsoftkeyboard.ime.NineKeyEngine
import com.example.customsoftkeyboard.data.ClipboardHistory
import com.example.customsoftkeyboard.data.ClipboardItem

@Composable
fun SimpleHexKeyboard(ime: SimpleIMEHexadecimalService?) {
    var isUpperCase by remember { mutableStateOf(false) }
    var showSymbols by remember { mutableStateOf(false) }
    var isChineseMode by remember { mutableStateOf(true) }
    var isNineKeyMode by remember { mutableStateOf(false) }
    val chineseEngine = remember { ChineseInputEngine() }
    val nineKeyEngine = remember { NineKeyEngine() }
    var currentPinyin by remember { mutableStateOf("") }
    var candidates by remember { mutableStateOf(listOf<String>()) }
    val context = LocalContext.current
    var showClipboardHistory by remember { mutableStateOf(false) }
    var clipboardHistory by remember { mutableStateOf(listOf<ClipboardItem>()) }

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
                    if (isNineKeyMode) {
                        val text = nineKeyEngine.selectCandidate(candidates.indexOf(candidate))
                        if (text != null) {
                            ime?.currentInputConnection?.commitText(text, 1)
                        }
                    } else {
                        val text = chineseEngine.selectCandidate(candidates.indexOf(candidate))
                        if (text != null) {
                            ime?.currentInputConnection?.commitText(text, 1)
                        }
                    }
                    currentPinyin = if (isNineKeyMode) nineKeyEngine.getCurrentPinyin() else chineseEngine.getCurrentPinyin()
                    candidates = if (isNineKeyMode) nineKeyEngine.getCandidates() else chineseEngine.getCandidates()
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
            if (isNineKeyMode) {
                NineKeyKeyboard(
                    ime = ime,
                    isChineseMode = isChineseMode,
                    nineKeyEngine = nineKeyEngine,
                    onStateUpdate = { newPinyin, newCandidates ->
                        currentPinyin = newPinyin
                        candidates = newCandidates
                    },
                    onToggleSymbols = { showSymbols = true },
                    onToggleLanguage = { 
                        isChineseMode = !isChineseMode
                        nineKeyEngine.clear()
                        currentPinyin = ""
                        candidates = emptyList()
                    },
                    onToggleKeyboard = { isNineKeyMode = false }
                )
            } else {
                QwertyKeyboard(
                    ime = ime,
                    isUpperCase = isUpperCase,
                    isChineseMode = isChineseMode,
                    chineseEngine = chineseEngine,
                    onStateUpdate = { newPinyin, newCandidates ->
                        currentPinyin = newPinyin
                        candidates = newCandidates
                    },
                    onToggleCase = { isUpperCase = !isUpperCase },
                    onToggleSymbols = { showSymbols = true },
                    onToggleLanguage = { 
                        isChineseMode = !isChineseMode
                        chineseEngine.clear()
                        currentPinyin = ""
                        candidates = emptyList()
                    },
                    onToggleKeyboard = { isNineKeyMode = true }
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
    chineseEngine: ChineseInputEngine,
    onStateUpdate: (String, List<String>) -> Unit,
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
                        handleChineseInput(ime, chineseEngine, char.lowercaseChar(), onStateUpdate)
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
                        handleChineseInput(ime, chineseEngine, char.lowercaseChar(), onStateUpdate)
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
                        handleChineseInput(ime, chineseEngine, char.lowercaseChar(), onStateUpdate)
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
                if (isChineseMode && chineseEngine.isActive()) {
                    chineseEngine.deleteChar()
                    onStateUpdate(
                        chineseEngine.getCurrentPinyin(),
                        chineseEngine.getCandidates()
                    )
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
                if (isChineseMode && chineseEngine.isActive()) {
                    val firstCandidate = chineseEngine.getFirstCandidate()
                    if (firstCandidate != null) {
                        val text = chineseEngine.selectCandidate(0)
                        if (text != null) {
                            ime?.currentInputConnection?.commitText(text, 1)
                        }
                        onStateUpdate(
                            chineseEngine.getCurrentPinyin(),
                            chineseEngine.getCandidates()
                        )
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
                if (isChineseMode && chineseEngine.isActive()) {
                    val pinyin = chineseEngine.getCurrentPinyin()
                    ime?.currentInputConnection?.commitText(pinyin, 1)
                    chineseEngine.clear()
                    onStateUpdate("", emptyList())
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
    nineKeyEngine: NineKeyEngine,
    onStateUpdate: (String, List<String>) -> Unit,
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

    fun handleNineKeyPress(key: Char) {
        if (nineKeyEngine.addDigit(key)) {
            onStateUpdate(
                nineKeyEngine.getCurrentPinyin(),
                nineKeyEngine.getCandidates()
            )
        }
    }

    Row(modifier = Modifier.fillMaxWidth()) {
        listOf('1', '2', '3').forEach { key ->
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(key.toString()),
                    type = SimpleKeyType.Text(key.toString() + "\n" + (keyLabels[key] ?: ""))
                ),
                ime = ime,
                onAction = { handleNineKeyPress(key) },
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
                if (nineKeyEngine.isActive()) {
                    nineKeyEngine.deleteDigit()
                    onStateUpdate(
                        nineKeyEngine.getDigitSequence(),
                        nineKeyEngine.getCandidates()
                    )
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
                onAction = { handleNineKeyPress(key) },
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
                if (nineKeyEngine.isActive()) {
                    val pinyin = nineKeyEngine.getDigitSequence()
                    ime?.currentInputConnection?.commitText(pinyin, 1)
                    nineKeyEngine.clear()
                    onStateUpdate("", emptyList())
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
                onAction = { handleNineKeyPress(key) },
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
                nineKeyEngine.clear()
                onStateUpdate("", emptyList())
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

private fun handleChineseInput(
    ime: SimpleIMEHexadecimalService?,
    chineseEngine: ChineseInputEngine,
    char: Char,
    onStateUpdate: (String, List<String>) -> Unit,
    replaceLast: Boolean = false
) {
    val success = if (replaceLast) {
        chineseEngine.replaceLastChar(char)
    } else {
        chineseEngine.addChar(char)
    }
    if (success) {
        onStateUpdate(
            chineseEngine.getCurrentPinyin(),
            chineseEngine.getCandidates()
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

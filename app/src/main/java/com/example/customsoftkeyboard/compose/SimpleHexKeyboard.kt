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
import com.example.customsoftkeyboard.data.ClipboardHistory
import com.example.customsoftkeyboard.data.ClipboardItem

@Composable
fun SimpleHexKeyboard(ime: SimpleIMEHexadecimalService?) {
    var isUpperCase by remember { mutableStateOf(false) }
    var showSymbols by remember { mutableStateOf(false) }
    var isChineseMode by remember { mutableStateOf(true) }
    val chineseEngine = remember { ChineseInputEngine() }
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
        // 剪切板历史视图
        if (showClipboardHistory) {
            ClipboardHistoryView(
                clipboardHistory = clipboardHistory,
                onClipboardItemSelected = { item ->
                    when (item) {
                        is ClipboardItem.TextItem -> {
                            ime?.currentInputConnection?.commitText(item.text, 1)
                        }
                        is ClipboardItem.ImageItem -> {
                            // 使用 Commit Content API 发送图片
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

        // 候选词栏（始终显示）
        if (!showClipboardHistory) {
            CandidateBar(
                pinyin = currentPinyin,
                candidates = candidates,
                isChineseMode = isChineseMode,
                onCandidateSelected = { candidate ->
                    ime?.currentInputConnection?.commitText(candidate, 1)
                    chineseEngine.clear()
                    currentPinyin = ""
                    candidates = emptyList()
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (showSymbols && !showClipboardHistory) {
            // 符号键盘
            SymbolKeyboard(
                ime = ime,
                onToggleSymbols = { showSymbols = false }
            )
        } else if (!showClipboardHistory) {
            // 字母键盘
            QwertyKeyboard(
                ime = ime,
                isUpperCase = isUpperCase,
                isChineseMode = isChineseMode,
                chineseEngine = chineseEngine,
                onPinyinUpdate = { pinyin, newCandidates ->
                    currentPinyin = pinyin
                    candidates = newCandidates
                },
                onToggleCase = { isUpperCase = !isUpperCase },
                onToggleSymbols = { showSymbols = true },
                onToggleLanguage = { 
                    isChineseMode = !isChineseMode
                    chineseEngine.clear()
                    currentPinyin = ""
                    candidates = emptyList()
                }
            )
        }

        // 快速切换输入法、随机图片和剪切板按钮
        Row(modifier = Modifier.fillMaxWidth()) {
            // 左侧：切换输入法按钮
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(""),
                    type = SimpleKeyType.Text("🌐")
                ),
                ime = ime,
                onAction = {
                    // 切换输入法
                    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.showInputMethodPicker()
                },
                modifier = Modifier.weight(1f)
            )
            
            // 中间：生成随机图片按钮
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(""),
                    type = SimpleKeyType.Text("🎨")
                ),
                ime = ime,
                onAction = {
                    // 生成随机图片并提交
                    commitRandomImage(ime, context)
                },
                modifier = Modifier.weight(1f)
            )
            
            // 右侧：打开剪切板按钮
            SimpleHexKey(
                key = SimpleKeyItem(
                    action = SimpleKeyAction.CommitText(""),
                    type = SimpleKeyType.Text("📋")
                ),
                ime = ime,
                onAction = {
                    // 更新剪切板历史并显示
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
    onPinyinUpdate: (String, List<String>) -> Unit,
    onToggleCase: () -> Unit,
    onToggleSymbols: () -> Unit,
    onToggleLanguage: () -> Unit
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
                onAction = {
                    if (isChineseMode && !isUpperCase) {
                        handleChineseInput(ime, chineseEngine, char.lowercaseChar(), onPinyinUpdate)
                    } else {
                        ime?.currentInputConnection?.commitText(char.toString(), 1)
                    }
                },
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
                onAction = {
                    if (isChineseMode && !isUpperCase) {
                        handleChineseInput(ime, chineseEngine, char.lowercaseChar(), onPinyinUpdate)
                    } else {
                        ime?.currentInputConnection?.commitText(char.toString(), 1)
                    }
                },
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
                onAction = {
                    if (isChineseMode && !isUpperCase) {
                        handleChineseInput(ime, chineseEngine, char.lowercaseChar(), onPinyinUpdate)
                    } else {
                        ime?.currentInputConnection?.commitText(char.toString(), 1)
                    }
                },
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
            onAction = {
                if (isChineseMode && chineseEngine.isActive()) {
                    if (chineseEngine.deleteChar()) {
                        onPinyinUpdate(chineseEngine.getCurrentPinyin(), chineseEngine.getCandidates())
                    } else {
                        ime?.currentInputConnection?.deleteSurroundingText(1, 0)
                    }
                } else {
                    ime?.currentInputConnection?.deleteSurroundingText(1, 0)
                }
            },
            modifier = Modifier.weight(1.5f)
        )
    }

    // 第四行：中/英切换、符号切换、逗号、空格、句号、回车
    Row(modifier = Modifier.fillMaxWidth()) {
        // 中/英切换键
        SimpleHexKey(
            key = SimpleKeyItem(
                action = SimpleKeyAction.CommitText(""),
                type = SimpleKeyType.Text(if (isChineseMode) "中" else "英")
            ),
            ime = ime,
            onAction = onToggleLanguage,
            modifier = Modifier.weight(1.5f)
        )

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
            onAction = {
                if (isChineseMode && chineseEngine.isActive()) {
                    // 在中文模式下，空格选择第一个候选词
                    val firstCandidate = chineseEngine.getFirstCandidate()
                    if (firstCandidate != null) {
                        ime?.currentInputConnection?.commitText(firstCandidate, 1)
                        chineseEngine.clear()
                    } else {
                        ime?.currentInputConnection?.commitText(" ", 1)
                    }
                } else {
                    ime?.currentInputConnection?.commitText(" ", 1)
                }
            },
            modifier = Modifier.weight(3f)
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
            onAction = {
                if (isChineseMode && chineseEngine.isActive()) {
                    // 在中文模式下，回车提交拼音
                    val pinyin = chineseEngine.getCurrentPinyin()
                    ime?.currentInputConnection?.commitText(pinyin, 1)
                    chineseEngine.clear()
                } else {
                    ime?.currentInputConnection?.commitText("\n", 1)
                }
            },
            modifier = Modifier.weight(1.5f)
        )
    }
}

private fun handleChineseInput(
    ime: SimpleIMEHexadecimalService?,
    chineseEngine: ChineseInputEngine,
    char: Char,
    onPinyinUpdate: (String, List<String>) -> Unit
) {
    if (chineseEngine.addChar(char)) {
        // 拼音已更新，通知 UI 更新
        onPinyinUpdate(chineseEngine.getCurrentPinyin(), chineseEngine.getCandidates())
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

private fun commitImage(
    ime: SimpleIMEHexadecimalService?,
    context: Context,
    imageUri: Uri
) {
    val editorInfo = ime?.currentInputEditorInfo ?: return
    val inputConnection = ime.currentInputConnection ?: return
    
    // 检查编辑器是否支持图片
    val mimeTypes = EditorInfoCompat.getContentMimeTypes(editorInfo)
    val supportsImages = mimeTypes.any { it.startsWith("image/") }
    
    if (supportsImages) {
        // 创建 InputContentInfoCompat
        val inputContentInfo = InputContentInfoCompat(
            imageUri,
            ClipDescription("image", arrayOf("image/png", "image/jpeg", "image/gif")),
            null
        )
        
        // 提交图片内容
        val flags = InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION
        
        try {
            // 请求权限
            inputContentInfo.requestPermission()
            
            // 提交内容
            InputConnectionCompat.commitContent(inputConnection, editorInfo, inputContentInfo, flags, null)
        } catch (e: Exception) {
            e.printStackTrace()
            // 如果失败，尝试不带权限请求提交
            InputConnectionCompat.commitContent(inputConnection, editorInfo, inputContentInfo, 0, null)
        }
    } else {
        // 如果编辑器不支持图片，显示提示
        ime.currentInputConnection?.commitText("[图片]", 1)
    }
}

private fun commitRandomImage(
    ime: SimpleIMEHexadecimalService?,
    context: Context
) {
    // 生成随机图片
    val imageData = generateRandomImage()
    
    // 保存到临时文件
    val tempFile = java.io.File(context.cacheDir, "random_image_${System.currentTimeMillis()}.png")
    try {
        java.io.FileOutputStream(tempFile).use { outputStream ->
            outputStream.write(imageData)
        }
        
        // 使用 FileProvider 生成 URI
        val imageUri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        
        // 提交图片
        commitImage(ime, context, imageUri)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun generateRandomImage(): ByteArray {
    // 创建一个 200x200 的随机彩色图片
    val width = 200
    val height = 200
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    
    // 随机生成颜色
    val random = java.util.Random()
    val colors = IntArray(width * height)
    for (i in colors.indices) {
        val r = random.nextInt(256)
        val g = random.nextInt(256)
        val b = random.nextInt(256)
        colors[i] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }
    bitmap.setPixels(colors, 0, width, 0, 0, width, height)
    
    // 转换为 PNG 字节数组
    val outputStream = java.io.ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
    bitmap.recycle()
    
    return outputStream.toByteArray()
}

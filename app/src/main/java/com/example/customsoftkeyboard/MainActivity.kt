package com.example.customsoftkeyboard

import android.content.ClipDescription
import android.content.Context
import android.content.Context.INPUT_METHOD_SERVICE
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import com.example.customsoftkeyboard.ui.theme.CustomSoftKeyboardTheme
import java.io.InputStream

data class ImageItem(
    val uri: Uri,
    val bitmap: Bitmap?
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CustomSoftKeyboardTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HexadecimalKeyboardExample(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun HexadecimalKeyboardExample(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    
    // 存储接收到的图片列表
    val imageList = remember { mutableStateListOf<ImageItem>() }
    
    Column(
        modifier
            .padding(15.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text(text = stringResource(R.string.text_title))

        Button(modifier = Modifier.fillMaxWidth(), onClick = {
            context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }) {
            Text(text = stringResource(R.string.btn_enable_ime))
        }
        Button(modifier = Modifier.fillMaxWidth(), onClick = {
            (context.getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
        }) {
            Text(text = stringResource(R.string.btn_select_ime))
        }

        // 可复制的测试文本
        Text(
            text = "测试文本：长按复制这段文字",
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
        
        SelectionContainer {
            Text(
                text = "这是一段可以选中并复制的测试文本。你可以长按这段文字，然后选择复制。复制后应该会弹出 Toast 提示。",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
        }

        // 支持接收图片的输入框
        Text(
            text = "支持接收图片的输入框：",
            style = MaterialTheme.typography.bodyMedium
        )

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
            factory = { ctx ->
                object : EditText(ctx) {
                    override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection {
                        val ic = super.onCreateInputConnection(outAttrs)
                        
                        // 设置支持的 MIME 类型
                        EditorInfoCompat.setContentMimeTypes(outAttrs, arrayOf("image/png", "image/jpeg", "image/gif"))
                        
                        // 创建包装的 InputConnection
                        return InputConnectionCompat.createWrapper(ic, outAttrs,
                            object : InputConnectionCompat.OnCommitContentListener {
                                override fun onCommitContent(
                                    inputContentInfo: InputContentInfoCompat,
                                    flags: Int,
                                    opts: Bundle?
                                ): Boolean {
                                    // 检查是否有读取权限
                                    if (flags and InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION != 0) {
                                        try {
                                            // 请求读取权限
                                            inputContentInfo.requestPermission()
                                        } catch (e: Exception) {
                                            return false
                                        }
                                    }
                                    
                                    // 获取图片 URI
                                    val uri = inputContentInfo.contentUri
                                    
                                    // 加载图片
                                    val bitmap = loadBitmapFromUri(ctx, uri)
                                    if (bitmap != null) {
                                        // 在主线程更新 UI
                                        (context as? MainActivity)?.runOnUiThread {
                                            imageList.add(ImageItem(uri, bitmap))
                                            Toast.makeText(context, "已接收图片", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    
                                    return true
                                }
                            }
                        )
                    }
                }.apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    hint = "点击此处，然后从键盘发送图片"
                    setPadding(12, 8, 12, 8)
                    textSize = 14f
                    setBackgroundResource(android.R.drawable.edit_text)
                }
            }
        )
        
        // 显示接收到的图片
        if (imageList.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "接收到的图片：",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(imageList) { imageItem ->
                        ImagePreviewItem(
                            imageItem = imageItem,
                            onRemove = { imageList.remove(imageItem) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ImagePreviewItem(
    imageItem: ImageItem,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(120.dp)
            .background(
                MaterialTheme.colorScheme.surfaceVariant,
                RoundedCornerShape(8.dp)
            )
    ) {
        if (imageItem.bitmap != null) {
            Image(
                bitmap = imageItem.bitmap.asImageBitmap(),
                contentDescription = "接收的图片",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            )
        }
        
        // 删除提示
        Text(
            text = "长按删除",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(4.dp)
        )
    }
}

private fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return try {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream?.close()
        
        // 创建缩略图
        if (bitmap != null) {
            val maxSize = 200
            val width = bitmap.width
            val height = bitmap.height
            
            if (width > maxSize || height > maxSize) {
                val ratio = kotlin.math.min(maxSize.toFloat() / width, maxSize.toFloat() / height)
                val newWidth = (width * ratio).toInt()
                val newHeight = (height * ratio).toInt()
                Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
            } else {
                bitmap
            }
        } else {
            null
        }
    } catch (e: Exception) {
        null
    }
}

@Preview(showBackground = true)
@Composable
fun HexadecimalKeyboardPreview() {
    CustomSoftKeyboardTheme {
        HexadecimalKeyboardExample()
    }
}

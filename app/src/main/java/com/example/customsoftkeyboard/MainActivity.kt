package com.example.customsoftkeyboard

import android.content.Context.INPUT_METHOD_SERVICE
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.customsoftkeyboard.ui.theme.CustomSoftKeyboardTheme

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
    Column(
        modifier
            .padding(15.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        val context = LocalContext.current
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

        val (text, setTextValue) = remember { mutableStateOf(TextFieldValue("")) }

        OutlinedTextField(
            value = text,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 100.dp),
            onValueChange = setTextValue,
            shape = RoundedCornerShape(15.dp),
            label = { stringResource(R.string.label_input_text_here) }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HexadecimalKeyboardPreview() {
    CustomSoftKeyboardTheme {
        HexadecimalKeyboardExample()
    }
}
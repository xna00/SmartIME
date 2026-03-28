# InputMethodService 技能

## 概述

`InputMethodService` 是 Android 平台上用于实现自定义输入法的核心服务类。它提供了创建和管理输入法的完整框架，包括键盘 UI 显示、输入处理、候选词管理等功能。

## 核心功能

### 1. 基本架构
- 继承自 `AbstractInputMethodService`
- 提供了输入法的完整生命周期管理
- 处理与系统的交互，如输入焦点变化、IME 显示/隐藏

### 2. 主要组件
- **InputMethodImpl**：实现 `InputMethod` 接口，处理与系统的通信
- **InputMethodSessionImpl**：管理输入法会话
- **Keyboard**：定义键盘布局和按键行为
- **KeyboardView**：负责渲染键盘 UI
- **ExtractEditText**：用于显示提取的文本

### 3. 生命周期方法
- `onCreate()`：初始化服务
- `onCreateInputMethodInterface()`：创建输入法接口
- `onCreateInputMethodSessionInterface()`：创建会话接口
- `onBindInput()`：绑定输入连接
- `onStartInput()`：开始输入
- `onFinishInput()`：结束输入
- `onDestroy()`：销毁服务

### 4. 输入处理
- **onKeyDown/onKeyUp**：处理物理按键事件
- **onTextInput**：处理文本输入
- **onPerformEditorAction**：处理编辑器操作
- **onUpdateSelection**：处理选择范围更新

### 5. UI 管理
- **setInputView()**：设置输入视图
- **setCandidatesView()**：设置候选词视图
- **setExtractView()**：设置提取视图
- **updateInputViewShown()**：更新输入视图显示状态
- **updateCandidatesViewShown()**：更新候选词视图显示状态

### 6. 输入连接
- **InputConnection**：与编辑框的通信通道
- **getCurrentInputConnection()**：获取当前输入连接
- **commitText()**：提交文本到编辑框
- **deleteSurroundingText()**：删除周围文本
- **setComposingText()**：设置组合文本

## 使用场景

### 创建自定义输入法
1. 继承 `InputMethodService` 类
2. 实现必要的方法，如 `onCreateInputView()`
3. 定义键盘布局和行为
4. 处理输入事件和文本提交
5. 在 AndroidManifest.xml 中注册服务

### 高级功能
- 支持多种输入模式（拼音、手写、语音等）
- 实现智能联想和预测输入
- 支持自定义键盘主题和布局
- 处理特殊输入场景（如密码输入）

## 示例代码

```kotlin
class MyInputMethodService : InputMethodService() {
    override fun onCreateInputView(): View {
        val keyboardView = KeyboardView(this)
        keyboardView.keyboard = Keyboard(this, R.xml.qwerty)
        keyboardView.setOnKeyboardActionListener(object : KeyboardView.OnKeyboardActionListener {
            override fun onKey(primaryCode: Int, keyCodes: IntArray) {
                val inputConnection = currentInputConnection
                when (primaryCode) {
                    Keyboard.KEYCODE_DELETE -> {
                        inputConnection?.deleteSurroundingText(1, 0)
                    }
                    else -> {
                        inputConnection?.commitText(primaryCode.toChar().toString(), 1)
                    }
                }
            }
            // 其他方法实现...
        })
        return keyboardView
    }
}
```

## 注意事项

1. **权限**：需要在 AndroidManifest.xml 中声明 `android.permission.BIND_INPUT_METHOD` 权限
2. **服务声明**：需要在 AndroidManifest.xml 中正确配置 `<service>` 标签
3. **布局资源**：需要创建键盘布局 XML 文件
4. **性能优化**：避免在主线程执行耗时操作
5. **用户体验**：确保键盘响应迅速，提供良好的反馈

## 相关类

- **AbstractInputMethodService**：基类，提供基本功能
- **InputMethod**：定义输入法接口
- **InputMethodSession**：管理输入法会话
- **Keyboard**：定义键盘布局
- **KeyboardView**：渲染键盘 UI
- **InputConnection**：与编辑框通信

## 最佳实践

1. **模块化设计**：将输入处理、UI 渲染、语言处理等功能分离
2. **响应式设计**：适应不同屏幕尺寸和方向
3. **错误处理**：妥善处理各种异常情况
4. **测试**：在不同设备和系统版本上测试
5. **用户反馈**：提供触觉反馈和视觉反馈

## 图片键盘支持（Commit Content API）

从 Android 7.1（API 级别 25）开始，Android SDK 包含 Commit Content API，为 IME 提供了一种通用方式，直接将富媒体内容（如图片、表情符号、贴纸等）发布到应用中的文本编辑器。

**官方文档**：https://developer.android.com/develop/ui/views/touch-and-input/image-keyboard?hl=zh-cn

### 工作原理

1. 当用户点按 EditText 时，编辑器会发送 `EditorInfo.contentMimeTypes`
2. IME 读取支持的类型列表，并在编辑器可以接受的软键盘中显示内容
3. 当用户选择图片时，IME 调用 `commitContent()` 并发送 `InputContentInfo`

### 为应用添加图片支持

应用需要告知 IME 它接受的内容类型：

```kotlin
var editText: EditText = object : EditText(this) {
    override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection {
        var ic = super.onCreateInputConnection(outAttrs)
        EditorInfoCompat.setContentMimeTypes(outAttrs, arrayOf("image/png"))
        val mimeTypes = ViewCompat.getOnReceiveContentMimeTypes(this)
        if (mimeTypes != null) {
            EditorInfoCompat.setContentMimeTypes(outAttrs, mimeTypes)
            ic = InputConnectionCompat.createWrapper(this, ic, outAttrs)
        }
        return ic
    }
}
```

### 为 IME 添加图片支持

IME 需要检查编辑器支持的内容类型，并发送富媒体内容：

```kotlin
// 检查编辑器支持的 MIME 类型
val editorInfo = currentInputEditorInfo
val mimeTypes = EditorInfoCompat.getContentMimeTypes(editorInfo)

// 检查是否支持图片
val supportsImages = mimeTypes.any { it.startsWith("image/") }

if (supportsImages) {
    // 显示图片选择界面
    val imageUri = selectImage()
    
    // 提交图片内容
    val inputContentInfo = InputContentInfoCompat(
        imageUri,
        ClipDescription("image", arrayOf("image/png")),
        null
    )
    
    val inputConnection = currentInputConnection
    val flags = InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION
    
    InputConnectionCompat.commitContent(inputConnection, editorInfo, inputContentInfo, flags, null)
}
```

### 关键类和方法

- **EditorInfoCompat**：提供内容 MIME 类型支持
- **InputContentInfoCompat**：包含内容 URI 和元数据
- **InputConnectionCompat.commitContent()**：提交富媒体内容
- **setContentMimeTypes()**：设置支持的 MIME 类型
- **getContentMimeTypes()**：获取支持的 MIME 类型

### 注意事项

1. **权限**：IME 需要请求和释放 `INPUT_CONTENT_GRANT_READ_URI_PERMISSION` 权限
2. **MIME 类型匹配**：编辑器应忽略不匹配的 MIME 类型内容
3. **异步处理**：编辑器可以异步加载内容
4. **兼容性**：使用 v13 支持库以确保向后兼容

### 推荐做法

- 不支持富媒体内容的编辑器不应调用 `setContentMimeTypes()`
- 富媒体内容不会影响文本位置或光标
- 内容提交后立即生效，无法像文本一样修改
- 如需允许用户修改或删除内容，需自行实现逻辑

通过正确使用 `InputMethodService`，开发者可以创建功能丰富、用户友好的自定义输入法应用。
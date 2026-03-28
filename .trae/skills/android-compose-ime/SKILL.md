---
name: "android-compose-ime"
description: "Guides implementing Android custom soft keyboard using Jetpack Compose with proper LifecycleOwner and SavedStateRegistryOwner setup. Invoke when building IME services with Compose UI."
---

# Android Compose IME Implementation

基于 Medium 文章 "Build a Custom Keyboard in Android with Compose" 的实现指南。

## 核心设计思路

### 1. 架构组件

实现自定义软键盘需要四个核心组件：

1. **IMEHexadecimalService** - 输入法服务，继承 InputMethodService
2. **ComposeHexadecimalKeyBoardView** - 将 Compose 转换为 View 的包装器
3. **HexadecimalKeyBoard** - 主键盘 Compose 函数
4. **HexadecimalKey** - 单个按键的 Compose 组件

### 2. 生命周期管理

**关键问题**：AbstractComposeView 需要 LifecycleOwner 和 SavedStateRegistryOwner

**解决方案**：
```kotlin
class IMEHexadecimalService : InputMethodService(), LifecycleOwner, SavedStateRegistryOwner {
    private var lifecycleRegistry: LifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    
    override fun onCreateInputView(): View {
        // 通过 window -> decorView 设置生命周期所有者
        window?.window?.decorView?.let { decorView ->
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
        }
        return ComposeHexadecimalKeyBoardView(this)
    }
}
```

### 3. 生命周期事件处理

必须重写以下方法确保键盘正常工作：

```kotlin
override fun onCreate() {
    super.onCreate()
    savedStateRegistryController.performRestore(null)
    handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
}

override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
    super.onStartInputView(editorInfo, restarting)
    handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
}

override fun onFinishInputView(finishingInput: Boolean) {
    super.onFinishInputView(finishingInput)
    handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
}

override fun onDestroy() {
    super.onDestroy()
    handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
}
```

### 4. Compose 到 View 的转换

```kotlin
class ComposeHexadecimalKeyBoardView(
    private val imeService: IMEHexadecimalService
) : AbstractComposeView(imeService) {
    @Composable
    override fun Content() {
        HexadecimalBoardTheme {
            HexadecimalKeyBoard(ime = imeService)
        }
    }
}
```

### 5. 输入处理

通过 `currentInputConnection` 与输入框交互：

```kotlin
// 提交文本
ime?.currentInputConnection?.commitText(text, 1)

// 删除文本
ime?.currentInputConnection?.deleteSurroundingText(beforeLength, afterLength)

// 隐藏键盘
ime?.requestHideSelf(0)
```

## 实现步骤

1. 创建 IME Service 类，实现 LifecycleOwner 和 SavedStateRegistryOwner
2. 在 AndroidManifest.xml 中声明服务
3. 创建 AbstractComposeView 子类包装 Compose UI
4. 实现键盘布局的 Compose 函数
5. 处理按键点击和输入逻辑

## 注意事项

- **必须**在 onCreateInputView() 中设置 LifecycleOwner
- **必须**正确处理生命周期事件（ON_CREATE 顺序很重要）
- 使用 window?.window?.decorView 获取根容器
- AbstractComposeView 需要传播 LifecycleOwner 和 SavedStateRegistryOwner

## 参考资料

- [Android 官方文档 - Create an input method](https://developer.android.com/guide/topics/text/creating-input-method)
- [Medium 文章 - Build a Custom Keyboard in Android with Compose](https://medium.com/@maksymkoval1/implementation-of-a-custom-soft-keyboard-in-android-using-compose-b8522d7ed9cd)

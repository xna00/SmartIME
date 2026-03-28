package com.example.customsoftkeyboard.models

import androidx.compose.ui.graphics.vector.ImageVector

sealed class SimpleKeyAction {
    data class CommitText(val text: String) : SimpleKeyAction()
    object Delete : SimpleKeyAction()
    object Done : SimpleKeyAction()
    object Enter : SimpleKeyAction()
}

sealed class SimpleKeyType {
    data class Text(val value: String) : SimpleKeyType()
    data class Icon(val icon: ImageVector) : SimpleKeyType()
}

data class SimpleKeyItem(val action: SimpleKeyAction, val type: SimpleKeyType)
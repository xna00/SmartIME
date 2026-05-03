package com.example.customsoftkeyboard.ime

interface PinyinSplitter {
    fun split(input: String): List<SplitResult>
}

data class SplitResult(
    val pinyins: List<String>,
    val remaining: String = ""
)

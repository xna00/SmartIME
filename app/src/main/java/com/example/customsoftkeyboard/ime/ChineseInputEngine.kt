package com.example.customsoftkeyboard.ime

import com.example.customsoftkeyboard.data.PinyinDictionary

class ChineseInputEngine {
    private var currentPinyin = StringBuilder()
    private var candidates = listOf<String>()
    private var selectedIndex = 0

    fun addChar(char: Char): Boolean {
        if (char.isLetter() && char.isLowerCase()) {
            currentPinyin.append(char)
            updateCandidates()
            return true
        }
        return false
    }

    fun deleteChar(): Boolean {
        if (currentPinyin.isNotEmpty()) {
            currentPinyin.deleteCharAt(currentPinyin.length - 1)
            updateCandidates()
            return true
        }
        return false
    }

    fun getCurrentPinyin(): String {
        return currentPinyin.toString()
    }

    fun getCandidates(): List<String> {
        return candidates
    }

    fun selectCandidate(index: Int): String? {
        if (index in candidates.indices) {
            val selected = candidates[index]
            clear()
            return selected
        }
        return null
    }

    fun getFirstCandidate(): String? {
        return candidates.firstOrNull()
    }

    fun clear() {
        currentPinyin.clear()
        candidates = emptyList()
        selectedIndex = 0
    }

    fun isActive(): Boolean {
        return currentPinyin.isNotEmpty()
    }

    private fun updateCandidates() {
        val pinyin = currentPinyin.toString()
        candidates = if (pinyin.isNotEmpty()) {
            PinyinDictionary.getCandidates(pinyin)
        } else {
            emptyList()
        }
        selectedIndex = 0
    }
}

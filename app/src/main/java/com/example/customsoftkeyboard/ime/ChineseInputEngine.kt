package com.example.customsoftkeyboard.ime

import com.example.customsoftkeyboard.data.PinyinDictionary

class ChineseInputEngine {
    private var currentPinyin = StringBuilder()
    private var candidates = listOf<String>()
    private var selectedIndex = 0
    private var splitPinyins = listOf<String>()

    fun addChar(char: Char): Boolean {
        if (char.isLetter() && char.isLowerCase()) {
            currentPinyin.append(char)
            updateCandidates()
            return true
        }
        return false
    }

    fun replaceLastChar(char: Char): Boolean {
        if (char.isLetter() && char.isLowerCase() && currentPinyin.isNotEmpty()) {
            currentPinyin.setCharAt(currentPinyin.length - 1, char)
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

    fun getSplitPinyins(): List<String> {
        return splitPinyins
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
        splitPinyins = emptyList()
    }

    fun isActive(): Boolean {
        return currentPinyin.isNotEmpty()
    }

    fun hasPinyin(): Boolean {
        return currentPinyin.isNotEmpty()
    }

    private fun updateCandidates() {
        val pinyin = currentPinyin.toString()
        
        val directCandidates = PinyinDictionary.getCandidates(pinyin)
        
        val split = PinyinDictionary.splitPinyin(pinyin)
        if (split != null && split.isNotEmpty()) {
            splitPinyins = split
            
            val combinedCandidates = generateCombinedCandidates(split)
            
            candidates = directCandidates + combinedCandidates
        } else {
            splitPinyins = emptyList()
            candidates = directCandidates
        }
        
        selectedIndex = 0
    }

    private fun generateCombinedCandidates(splitPinyins: List<String>): List<String> {
        if (splitPinyins.isEmpty()) return emptyList()
        
        val result = mutableListOf<String>()
        
        val firstPinyinCandidates = PinyinDictionary.getCandidates(splitPinyins[0])
        if (firstPinyinCandidates.isEmpty()) return emptyList()
        
        if (splitPinyins.size == 1) {
            return firstPinyinCandidates
        }
        
        val restCombined = generateCombinedCandidates(splitPinyins.drop(1))
        if (restCombined.isEmpty()) return emptyList()
        
        for (first in firstPinyinCandidates.take(3)) {
            for (rest in restCombined.take(3)) {
                result.add(first + rest)
            }
        }
        
        return result
    }
}

package com.example.customsoftkeyboard.ime

import com.example.customsoftkeyboard.data.PinyinDictionary

class NineKeyEngine {
    private val keyMapping = mapOf(
        '2' to listOf("a", "b", "c"),
        '3' to listOf("d", "e", "f"),
        '4' to listOf("g", "h", "i"),
        '5' to listOf("j", "k", "l"),
        '6' to listOf("m", "n", "o"),
        '7' to listOf("p", "q", "r", "s"),
        '8' to listOf("t", "u", "v"),
        '9' to listOf("w", "x", "y", "z")
    )

    private val initials = setOf(
        "b", "p", "m", "f", "d", "t", "n", "l", "g", "k", "h", "j", "q", "x",
        "zh", "ch", "sh", "r", "z", "c", "s", "y", "w"
    )

    private val finals = setOf(
        "a", "o", "e", "i", "u", "v",
        "ai", "ei", "ao", "ou", "an", "en", "ang", "eng", "ong",
        "ia", "ie", "iao", "iu", "ian", "in", "iang", "ing", "iong",
        "ua", "uo", "uai", "ui", "uan", "un", "uang",
        "ue", "ve", "van", "vn"
    )

    private var digitSequence = StringBuilder()
    private var candidates = listOf<String>()
    private var currentPinyinList = listOf<String>()

    fun addDigit(digit: Char): Boolean {
        if (digit in '2'..'9') {
            digitSequence.append(digit)
            updateCandidates()
            return true
        }
        return false
    }

    fun deleteDigit(): Boolean {
        if (digitSequence.isNotEmpty()) {
            digitSequence.deleteCharAt(digitSequence.length - 1)
            updateCandidates()
            return true
        }
        return false
    }

    fun getDigitSequence(): String {
        return digitSequence.toString()
    }

    fun getCurrentPinyin(): String {
        return currentPinyinList.joinToString("")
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
        digitSequence.clear()
        candidates = emptyList()
        currentPinyinList = emptyList()
    }

    fun isActive(): Boolean {
        return digitSequence.isNotEmpty()
    }

    private fun updateCandidates() {
        val sequence = digitSequence.toString()
        if (sequence.isEmpty()) {
            candidates = emptyList()
            currentPinyinList = emptyList()
            return
        }

        val pinyinCombinations = generatePinyinCombinations(sequence)
        
        if (pinyinCombinations.isEmpty()) {
            currentPinyinList = emptyList()
            candidates = emptyList()
            return
        }

        currentPinyinList = pinyinCombinations[0]
        
        val allCandidates = mutableListOf<String>()
        for (pinyinList in pinyinCombinations) {
            val combinedCandidates = generateCandidatesForPinyinList(pinyinList)
            allCandidates.addAll(combinedCandidates)
        }

        candidates = allCandidates.distinct().take(20)
    }

    private fun generatePinyinCombinations(sequence: String): List<List<String>> {
        if (sequence.isEmpty()) return listOf(emptyList())

        val results = mutableListOf<List<String>>()

        for (i in 1..minOf(sequence.length, 6)) {
            val prefix = sequence.substring(0, i)
            val possiblePinyins = getPossiblePinyins(prefix)
            
            for (pinyin in possiblePinyins) {
                val restCombinations = generatePinyinCombinations(sequence.substring(i))
                for (rest in restCombinations) {
                    results.add(listOf(pinyin) + rest)
                }
            }
        }

        return results.sortedBy { it.size }
    }

    private fun getPossiblePinyins(digits: String): List<String> {
        val lettersList = digits.map { digit ->
            keyMapping[digit] ?: listOf(digit.toString())
        }

        val combinations = generateLetterCombinations(lettersList)
        
        return combinations.filter { isPossiblePinyin(it) }
    }

    private fun generateLetterCombinations(lettersList: List<List<String>>): List<String> {
        if (lettersList.isEmpty()) return listOf("")
        
        val first = lettersList[0]
        val rest = generateLetterCombinations(lettersList.drop(1))
        
        return first.flatMap { firstLetter ->
            rest.map { restStr -> firstLetter + restStr }
        }
    }

    private fun isPossiblePinyin(s: String): Boolean {
        if (s.isEmpty()) return false

        for (initial in initials) {
            if (s.startsWith(initial)) {
                val rest = s.substring(initial.length)
                if (rest.isEmpty() || finals.contains(rest)) {
                    return true
                }
            }
        }

        if (finals.contains(s)) {
            return true
        }

        return false
    }

    private fun generateCandidatesForPinyinList(pinyinList: List<String>): List<String> {
        if (pinyinList.isEmpty()) return emptyList()

        val firstPinyinCandidates = PinyinDictionary.getCandidates(pinyinList[0])
        if (firstPinyinCandidates.isEmpty()) return emptyList()

        if (pinyinList.size == 1) {
            return firstPinyinCandidates
        }

        val restCandidates = generateCandidatesForPinyinList(pinyinList.drop(1))
        if (restCandidates.isEmpty()) return emptyList()

        val result = mutableListOf<String>()
        for (first in firstPinyinCandidates.take(3)) {
            for (rest in restCandidates.take(3)) {
                result.add(first + rest)
            }
        }

        return result
    }
}

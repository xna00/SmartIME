package com.example.customsoftkeyboard.ime

class MultiPinyinSplitter(
    private val nineKeyMapping: NineKeyMapping = NineKeyMapping()
) : PinyinSplitter {
    
    private val trieSplitter = TriePinyinSplitter()
    
    override fun split(input: String): List<SplitResult> {
        if (input.isEmpty()) return listOf(SplitResult(emptyList()))
        
        val digitSequence = input.filter { it.isDigit() }
        if (digitSequence.isEmpty()) return listOf(SplitResult(emptyList(), input))
        
        val pinyinCombinations = generatePinyinCombinations(digitSequence)
        
        return pinyinCombinations.map { SplitResult(it) }.sortedBy { it.pinyins.size }
    }
    
    fun splitWithSelection(input: String, selectedPinyin: String): Pair<String, List<SplitResult>> {
        val digitSequence = input.filter { it.isDigit() }
        
        val combinations = generatePinyinCombinations(digitSequence)
        val matchingCombinations = combinations.filter { it.isNotEmpty() && it[0] == selectedPinyin }
        
        val remainingDigits = removePinyinFromDigits(digitSequence, selectedPinyin)
        val remainingResults = if (remainingDigits.isNotEmpty()) {
            split(remainingDigits)
        } else {
            listOf(SplitResult(emptyList()))
        }
        
        return Pair(remainingDigits, remainingResults)
    }
    
    private fun removePinyinFromDigits(digits: String, pinyin: String): String {
        val pinyinLength = estimatePinyinDigitLength(pinyin)
        return if (digits.length >= pinyinLength) {
            digits.substring(pinyinLength)
        } else {
            ""
        }
    }
    
    private fun estimatePinyinDigitLength(pinyin: String): Int {
        var length = 0
        var i = 0
        while (i < pinyin.length) {
            if (i + 2 <= pinyin.length) {
                val twoChar = pinyin.substring(i, i + 2)
                if (twoChar == "zh" || twoChar == "ch" || twoChar == "sh") {
                    length += 1
                    i += 2
                    continue
                }
            }
            length += 1
            i += 1
        }
        return length
    }
    
    private fun generatePinyinCombinations(digitSequence: String): List<List<String>> {
        if (digitSequence.isEmpty()) return listOf(emptyList())
        
        val results = mutableListOf<List<String>>()
        
        for (i in 1..minOf(digitSequence.length, 6)) {
            val prefix = digitSequence.substring(0, i)
            val possiblePinyins = getPossiblePinyins(prefix)
            
            for (pinyin in possiblePinyins) {
                val restCombinations = generatePinyinCombinations(digitSequence.substring(i))
                for (rest in restCombinations) {
                    results.add(listOf(pinyin) + rest)
                }
            }
        }
        
        return results.sortedBy { it.size }
    }
    
    private fun getPossiblePinyins(digits: String): List<String> {
        val lettersList = digits.map { digit ->
            nineKeyMapping.getChars(digit)
        }
        
        if (lettersList.isEmpty()) return emptyList()
        
        val combinations = generateLetterCombinations(lettersList)
        
        return combinations.filter { isValidPinyin(it) }
    }
    
    private fun generateLetterCombinations(lettersList: List<List<Char>>): List<String> {
        if (lettersList.isEmpty()) return listOf("")
        
        val first = lettersList[0]
        val rest = generateLetterCombinations(lettersList.drop(1))
        
        return first.flatMap { firstLetter ->
            rest.map { restStr -> firstLetter + restStr }
        }
    }
    
    private fun isValidPinyin(s: String): Boolean {
        return trieSplitter.isValidSyllable(s)
    }
    
    fun getFirstSplitPinyins(input: String): List<String> {
        val results = split(input)
        return results.firstOrNull()?.pinyins ?: emptyList()
    }
    
    fun getAllFirstPinyins(input: String): List<String> {
        val digitSequence = input.filter { it.isDigit() }
        if (digitSequence.isEmpty()) return emptyList()
        
        val combinations = generatePinyinCombinations(digitSequence)
        return combinations.mapNotNull { it.firstOrNull() }.distinct()
    }
}

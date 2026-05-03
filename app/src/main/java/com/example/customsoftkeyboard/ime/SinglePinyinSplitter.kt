package com.example.customsoftkeyboard.ime

class SinglePinyinSplitter : PinyinSplitter {
    
    private val initials = setOf(
        "b", "p", "m", "f", "d", "t", "n", "l", "g", "k", "h", "j", "q", "x",
        "zh", "ch", "sh", "r", "z", "c", "s", "y", "w"
    )
    
    private val finals = setOf(
        "a", "o", "e", "i", "u", "v", "ü",
        "ai", "ei", "ao", "ou", "an", "en", "ang", "eng", "ong",
        "ia", "ie", "iao", "iu", "ian", "in", "iang", "ing", "iong",
        "ua", "uo", "uai", "ui", "uan", "un", "uang",
        "ue", "üe", "üan", "ün"
    )
    
    private val validPinyins = mutableSetOf<String>()
    
    init {
        for (initial in initials) {
            for (final in finals) {
                validPinyins.add(initial + final)
            }
        }
        validPinyins.addAll(finals)
        validPinyins.addAll(initials)
    }
    
    override fun split(input: String): List<SplitResult> {
        if (input.isEmpty()) return listOf(SplitResult(emptyList()))
        
        val results = mutableListOf<SplitResult>()
        splitHelper(input.lowercase(), emptyList(), results)
        
        return if (results.isEmpty()) {
            listOf(SplitResult(emptyList(), input))
        } else {
            results.sortedBy { it.pinyins.size }
        }
    }
    
    private fun splitHelper(
        remaining: String,
        current: List<String>,
        results: MutableList<SplitResult>
    ) {
        if (remaining.isEmpty()) {
            results.add(SplitResult(current))
            return
        }
        
        if (results.isNotEmpty() && current.size >= results.minOf { it.pinyins.size }) {
            return
        }
        
        for (i in remaining.length downTo 1) {
            val prefix = remaining.substring(0, i)
            if (validPinyins.contains(prefix)) {
                splitHelper(remaining.substring(i), current + prefix, results)
            }
        }
    }
    
    fun isValidPinyin(pinyin: String): Boolean {
        return validPinyins.contains(pinyin.lowercase())
    }
}

package com.example.customsoftkeyboard.ime

class PinyinTrie {
    
    private data class TrieNode(
        val children: MutableMap<Char, TrieNode> = mutableMapOf(),
        var isEndOfSyllable: Boolean = false
    )
    
    private val root = TrieNode()
    
    init {
        initValidSyllables()
    }
    
    private fun initValidSyllables() {
        val initials = listOf(
            "b", "p", "m", "f", "d", "t", "n", "l", "g", "k", "h", "j", "q", "x",
            "zh", "ch", "sh", "r", "z", "c", "s", "y", "w"
        )
        
        val finals = listOf(
            "a", "o", "e", "i", "u", "ü",
            "ai", "ei", "ao", "ou", "an", "en", "ang", "eng", "ong",
            "ia", "ie", "iao", "iu", "ian", "in", "iang", "ing", "iong",
            "ua", "uo", "uai", "ui", "uan", "un", "uang",
            "ue", "üe", "üan", "ün"
        )
        
        val validSyllables = mutableSetOf<String>()
        
        for (initial in initials) {
            for (final in finals) {
                val syllable = initial + final
                if (isValidSyllablePattern(syllable)) {
                    validSyllables.add(syllable)
                }
            }
        }
        
        validSyllables.addAll(finals)
        
        val specialSyllables = listOf(
            "a", "o", "e", "ai", "ei", "ao", "ou", "an", "en", "ang", "eng",
            "er", "hm", "hng", "m", "n", "ng", "nv", "lv"
        )
        validSyllables.addAll(specialSyllables)
        
        validSyllables.forEach { insert(it) }
    }
    
    private fun isValidSyllablePattern(syllable: String): Boolean {
        val invalidPatterns = listOf(
            "bua", "bue", "bui", "buo", "buü",
            "cua", "cue", "cui", "cuo", "cuü",
            "dia", "dio", "duü",
            "fai", "fao", "fei", "fou", "fui", "fuü",
            "gai", "gei", "gou", "gui", "guü",
            "hai", "hei", "hou", "hui", "huü",
            "jia", "jie", "jin", "jing", "jiong", "jiu", "ju", "juan", "jue", "jun",
            "ka", "ke", "kou", "ku", "kua", "kuai", "kuan", "kuang", "kui", "kun", "kuo",
            "lia", "lie", "lin", "ling", "liu", "lu", "luan", "lue", "lun", "luo", "lü", "lüan", "lüe",
            "mia", "mie", "min", "ming", "miu", "mou", "mu",
            "nia", "nie", "nin", "ning", "niu", "nu", "nuan", "nue", "nun", "nuo", "nü", "nüe",
            "ou", "pa", "pei", "pen", "peng", "pi", "pian", "piao", "pie", "pin", "ping", "po", "pou", "pu"
        )
        
        return !invalidPatterns.contains(syllable) && syllable.isNotEmpty()
    }
    
    fun insert(syllable: String) {
        var node = root
        for (char in syllable.lowercase()) {
            node = node.children.getOrPut(char) { TrieNode() }
        }
        node.isEndOfSyllable = true
    }
    
    fun search(syllable: String): Boolean {
        var node = root
        for (char in syllable.lowercase()) {
            node = node.children[char] ?: return false
        }
        return node.isEndOfSyllable
    }
    
    fun startsWith(prefix: String): Boolean {
        var node = root
        for (char in prefix.lowercase()) {
            node = node.children[char] ?: return false
        }
        return true
    }
    
    fun findSyllableEndings(input: String, startIndex: Int): List<Int> {
        val endings = mutableListOf<Int>()
        var node = root
        var index = startIndex
        
        while (index < input.length) {
            val char = input[index].lowercaseChar()
            node = node.children[char] ?: break
            
            if (node.isEndOfSyllable) {
                endings.add(index + 1)
            }
            index++
        }
        
        return endings
    }
    
    fun findAllSyllables(input: String): List<List<String>> {
        val results = mutableListOf<List<String>>()
        findAllSyllablesHelper(input.lowercase(), 0, emptyList(), results)
        return results
    }
    
    private fun findAllSyllablesHelper(
        input: String,
        startIndex: Int,
        currentPath: List<String>,
        results: MutableList<List<String>>
    ) {
        if (startIndex == input.length) {
            if (currentPath.isNotEmpty()) {
                results.add(currentPath)
            }
            return
        }
        
        val endings = findSyllableEndings(input, startIndex)
        
        if (endings.isEmpty()) {
            return
        }
        
        for (endIndex in endings) {
            val syllable = input.substring(startIndex, endIndex)
            findAllSyllablesHelper(input, endIndex, currentPath + syllable, results)
        }
    }
    
    fun splitWithRemaining(input: String): List<SplitResult> {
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
        
        val endings = findSyllableEndings(remaining, 0)
        
        for (endIndex in endings) {
            val syllable = remaining.substring(0, endIndex)
            splitHelper(remaining.substring(endIndex), current + syllable, results)
        }
    }
}

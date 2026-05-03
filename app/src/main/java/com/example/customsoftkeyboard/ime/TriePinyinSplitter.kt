package com.example.customsoftkeyboard.ime

import android.util.Log

class TriePinyinSplitter : PinyinSplitter {
    
    companion object {
        private const val TAG = "TriePinyinSplitter"
    }
    
    private val trie = PinyinTrie()
    
    override fun split(input: String): List<SplitResult> {
        if (input.isEmpty()) return listOf(SplitResult(emptyList()))
        val results = trie.splitWithRemaining(input)
        Log.d(TAG, "split('$input') -> $results")
        return results
    }
    
    fun isValidSyllable(syllable: String): Boolean {
        return trie.search(syllable)
    }
    
    fun canExtend(prefix: String): Boolean {
        return trie.startsWith(prefix)
    }
    
    fun findAllSplits(input: String): List<List<String>> {
        return trie.findAllSyllables(input)
    }
}

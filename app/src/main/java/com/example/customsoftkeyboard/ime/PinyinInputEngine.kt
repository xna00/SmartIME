package com.example.customsoftkeyboard.ime

import com.example.customsoftkeyboard.data.PinyinDictionary

class PinyinInputEngine(
    private val keyMapping: KeyMapping,
    private val splitter: PinyinSplitter
) {
    private var inputBuffer = StringBuilder()
    private var currentPinyins = listOf<String>()
    private var candidates = listOf<String>()
    private var selectedPinyins = mutableListOf<String>()
    
    fun processKey(key: Char): Boolean {
        val result = keyMapping.mapKey(key)
        
        return when (result) {
            is KeyMappingResult.Single -> {
                inputBuffer.append(result.char)
                updateState()
                true
            }
            is KeyMappingResult.Multiple -> {
                inputBuffer.append(key)
                updateState()
                true
            }
            is KeyMappingResult.Pinyin -> {
                inputBuffer.append(result.pinyin)
                updateState()
                true
            }
            is KeyMappingResult.None -> false
        }
    }
    
    fun deleteLast(): Boolean {
        if (inputBuffer.isNotEmpty()) {
            inputBuffer.deleteCharAt(inputBuffer.length - 1)
            updateState()
            return true
        }
        return false
    }
    
    fun selectSplit(splitIndex: Int): Boolean {
        if (splitIndex in currentPinyins.indices) {
            selectedPinyins.add(currentPinyins[splitIndex])
            inputBuffer = StringBuilder()
            currentPinyins = emptyList()
            candidates = emptyList()
            return true
        }
        return false
    }
    
    fun selectCandidate(index: Int): String? {
        if (index in candidates.indices) {
            val selected = candidates[index]
            clear()
            return selected
        }
        return null
    }
    
    fun getInputBuffer(): String = inputBuffer.toString()
    
    fun getCurrentPinyins(): List<String> = currentPinyins
    
    fun getSelectedPinyins(): List<String> = selectedPinyins.toList()
    
    fun getAllPinyins(): List<String> = selectedPinyins + currentPinyins
    
    fun getCandidates(): List<String> = candidates
    
    fun getFirstCandidate(): String? = candidates.firstOrNull()
    
    fun clear() {
        inputBuffer.clear()
        currentPinyins = emptyList()
        candidates = emptyList()
        selectedPinyins.clear()
    }
    
    fun isActive(): Boolean = inputBuffer.isNotEmpty() || selectedPinyins.isNotEmpty()
    
    private fun updateState() {
        if (inputBuffer.isEmpty()) {
            currentPinyins = emptyList()
            candidates = emptyList()
            return
        }
        
        val splitResults = splitter.split(inputBuffer.toString())
        
        if (splitResults.isNotEmpty()) {
            currentPinyins = splitResults[0].pinyins
            
            val allPinyins = selectedPinyins + currentPinyins
            candidates = generateCandidates(allPinyins)
        } else {
            currentPinyins = emptyList()
            candidates = emptyList()
        }
    }
    
    private fun generateCandidates(pinyins: List<String>): List<String> {
        if (pinyins.isEmpty()) return emptyList()
        
        val firstPinyinCandidates = PinyinDictionary.getCandidates(pinyins[0])
        if (firstPinyinCandidates.isEmpty()) return emptyList()
        
        if (pinyins.size == 1) {
            return firstPinyinCandidates
        }
        
        val restCandidates = generateCandidates(pinyins.drop(1))
        if (restCandidates.isEmpty()) return emptyList()
        
        val result = mutableListOf<String>()
        for (first in firstPinyinCandidates.take(5)) {
            for (rest in restCandidates.take(5)) {
                result.add(first + rest)
            }
        }
        
        return result.distinct().take(20)
    }
}

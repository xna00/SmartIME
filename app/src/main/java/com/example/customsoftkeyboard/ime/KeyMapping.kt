package com.example.customsoftkeyboard.ime

interface KeyMapping {
    fun mapKey(key: Char): KeyMappingResult
}

sealed class KeyMappingResult {
    data class Single(val char: Char) : KeyMappingResult()
    data class Multiple(val chars: List<Char>) : KeyMappingResult()
    data class Pinyin(val pinyin: String) : KeyMappingResult()
    object None : KeyMappingResult()
}

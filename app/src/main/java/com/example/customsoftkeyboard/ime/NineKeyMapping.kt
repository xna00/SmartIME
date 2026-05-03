package com.example.customsoftkeyboard.ime

class NineKeyMapping : KeyMapping {
    
    private val keyMaps = mapOf(
        '2' to listOf('a', 'b', 'c'),
        '3' to listOf('d', 'e', 'f'),
        '4' to listOf('g', 'h', 'i'),
        '5' to listOf('j', 'k', 'l'),
        '6' to listOf('m', 'n', 'o'),
        '7' to listOf('p', 'q', 'r', 's'),
        '8' to listOf('t', 'u', 'v'),
        '9' to listOf('w', 'x', 'y', 'z')
    )
    
    override fun mapKey(key: Char): KeyMappingResult {
        val chars = keyMaps[key]
        return if (chars != null) {
            KeyMappingResult.Multiple(chars)
        } else {
            KeyMappingResult.None
        }
    }
    
    fun getChars(key: Char): List<Char> {
        return keyMaps[key] ?: emptyList()
    }
}

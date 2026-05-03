package com.example.customsoftkeyboard.ime

class DoublePinyinKeyMapping(
    private val scheme: DoublePinyinScheme = DoublePinyinScheme.XIAO_HE
) : KeyMapping {
    
    private val initialMaps = mapOf(
        'q' to "q", 'w' to "w", 'e' to "e", 'r' to "r", 't' to "t",
        'y' to "y", 'u' to "u", 'i' to "i", 'o' to "o", 'p' to "p",
        'a' to "a", 's' to "s", 'd' to "d", 'f' to "f", 'g' to "g",
        'h' to "h", 'j' to "j", 'k' to "k", 'l' to "l",
        'z' to "z", 'x' to "x", 'c' to "c", 'v' to "v", 'b' to "b",
        'n' to "n", 'm' to "m"
    )
    
    private val finalMaps = when (scheme) {
        DoublePinyinScheme.XIAO_HE -> mapOf(
            'q' to "iu", 'w' to "ei", 'e' to "e", 'r' to "uan", 't' to "ve",
            'y' to "un", 'u' to "u", 'i' to "i", 'o' to "uo", 'p' to "ie",
            'a' to "a", 's' to "ong", 'd' to "ai", 'f' to "en", 'g' to "eng",
            'h' to "ang", 'j' to "an", 'k' to "ing", 'l' to "ou",
            'z' to "ua", 'x' to "ia", 'c' to "ao", 'v' to "ui", 'b' to "in",
            'n' to "ian", 'm' to "iao"
        )
        DoublePinyinScheme.MICROSOFT -> mapOf(
            'q' to "iu", 'w' to "ia", 'e' to "e", 'r' to "uan", 't' to "ue",
            'y' to "uai", 'u' to "u", 'i' to "i", 'o' to "o", 'p' to "un",
            'a' to "a", 's' to "ong", 'd' to "uang", 'f' to "en", 'g' to "eng",
            'h' to "ang", 'j' to "an", 'k' to "ing", 'l' to "ou",
            'z' to "ei", 'x' to "ie", 'c' to "iao", 'v' to "ui", 'b' to "in",
            'n' to "ian", 'm' to "ao"
        )
    }
    
    private var isInitialMode = true
    
    fun setInitialMode(initial: Boolean) {
        isInitialMode = initial
    }
    
    override fun mapKey(key: Char): KeyMappingResult {
        if (!key.isLetter()) return KeyMappingResult.None
        
        val lowerKey = key.lowercaseChar()
        
        return if (isInitialMode) {
            val initial = initialMaps[lowerKey]
            if (initial != null) {
                KeyMappingResult.Pinyin(initial)
            } else {
                KeyMappingResult.None
            }
        } else {
            val final = finalMaps[lowerKey]
            if (final != null) {
                KeyMappingResult.Pinyin(final)
            } else {
                KeyMappingResult.None
            }
        }
    }
    
    fun mapInitial(key: Char): KeyMappingResult {
        val lowerKey = key.lowercaseChar()
        val initial = initialMaps[lowerKey]
        return if (initial != null) {
            KeyMappingResult.Pinyin(initial)
        } else {
            KeyMappingResult.None
        }
    }
    
    fun mapFinal(key: Char): KeyMappingResult {
        val lowerKey = key.lowercaseChar()
        val final = finalMaps[lowerKey]
        return if (final != null) {
            KeyMappingResult.Pinyin(final)
        } else {
            KeyMappingResult.None
        }
    }
}

enum class DoublePinyinScheme {
    XIAO_HE,
    MICROSOFT
}

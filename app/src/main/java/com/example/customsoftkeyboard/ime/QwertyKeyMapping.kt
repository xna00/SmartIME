package com.example.customsoftkeyboard.ime

class QwertyKeyMapping : KeyMapping {
    override fun mapKey(key: Char): KeyMappingResult {
        return if (key.isLetter()) {
            KeyMappingResult.Single(key.lowercaseChar())
        } else {
            KeyMappingResult.None
        }
    }
}

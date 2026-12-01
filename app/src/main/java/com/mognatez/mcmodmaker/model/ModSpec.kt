package com.mognatez.mcmodmaker.model

import java.text.Normalizer
import java.util.Locale

enum class ModType(val displayName: String, val defaultPower: Int) {
    WEAPON("Arma leggendaria", 10),
    BLOCK("Blocco personalizzato", 2),
    MOB("Mob personalizzato", 20),
    FOOD("Cibo magico", 8);
}

data class ModSpec(
    val type: ModType,
    val name: String,
    val description: String,
    val power: Int,
    val hostile: Boolean,
    val colorRgb: Int
) {
    val id: String by lazy {
        val norm = Normalizer.normalize(name, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
        var s = norm.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
        if (s.isEmpty()) {
            s = "custom_" + type.name.lowercase(Locale.ROOT)
        } else if (!s[0].isLetter()) {
            s = "mod_$s"
        }
        s.take(24)
    }

    val displayName: String get() = name.trim()
    val hexColor: String get() = String.format("#%06X", colorRgb)
}

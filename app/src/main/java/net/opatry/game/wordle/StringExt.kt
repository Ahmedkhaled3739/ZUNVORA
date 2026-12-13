/*
 * Copyright (c) 2022 Olivier Patry (opatry/wordle-kt, MIT License)
 */
package net.opatry.game.wordle

import java.text.Normalizer

fun String.sanitizeForWordle(): String {
    return Normalizer
        .normalize(this, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .trim()
        .uppercase()
}

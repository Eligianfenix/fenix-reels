package com.fenix.reels.shared.core

/**
 * Normaliza un nombre a slug estable: minúsculas, sin acentos, separado por guiones.
 * Se usa tanto en la app como en el servidor para no duplicar reglas.
 */
fun normalizeSlug(value: String): String {
    val accents = mapOf(
        'á' to 'a', 'à' to 'a', 'ä' to 'a', 'â' to 'a',
        'é' to 'e', 'è' to 'e', 'ë' to 'e', 'ê' to 'e',
        'í' to 'i', 'ì' to 'i', 'ï' to 'i', 'î' to 'i',
        'ó' to 'o', 'ò' to 'o', 'ö' to 'o', 'ô' to 'o',
        'ú' to 'u', 'ù' to 'u', 'ü' to 'u', 'û' to 'u',
        'ñ' to 'n', 'ç' to 'c',
    )
    val out = StringBuilder()
    for (raw in value.trim().lowercase()) {
        val ch = accents[raw] ?: raw
        if (ch.isLetterOrDigit()) {
            out.append(ch)
        } else if (out.isNotEmpty() && out.last() != '-') {
            out.append('-')
        }
    }
    return out.toString().trim('-')
}

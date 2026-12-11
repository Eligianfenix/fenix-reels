package com.fenix.reels.shared.network

import kotlinx.serialization.Serializable

@Serializable
data class ExtractedLink(
    val url: String,
    val finalUrl: String,
    val title: String = "",
    val description: String = "",
    val siteName: String = "",
    val author: String = "",
    val publishedAt: String = "",
    val canonicalUrl: String = "",
    val imageUrl: String = "",
    val videoUrl: String = "",
    val text: String = "",
    val html: String = "",
    val hash: String = "",
)

/**
 * Extracción de contenido sin ejecutar JavaScript.
 * Funciona igual en JVM y Android.
 */
object LinkParser {
    private val titleRegex = Regex("<title[^>]*>(.*?)</title>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val metaRegex = Regex("<meta\\s+[^>]*>", RegexOption.IGNORE_CASE)
    private val attrRegex = Regex("([a-zA-Z:-]+)\\s*=\\s*(\"([^\"]*)\"|'([^']*)')")
    private val canonicalRegex = Regex(
        "<link\\s+[^>]*rel\\s*=\\s*[\"']canonical[\"'][^>]*>",
        RegexOption.IGNORE_CASE,
    )
    private val hrefRegex = Regex("href\\s*=\\s*(\"([^\"]*)\"|'([^']*)')", RegexOption.IGNORE_CASE)
    private val dropBlocks = Regex(
        "<(script|style|noscript|svg|template|iframe)[^>]*>.*?</\\1>",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
    )
    private val lineBreaks = Regex(
        "</?(p|div|section|article|header|footer|li|tr|h[1-6]|blockquote|br)\\b[^>]*>",
        RegexOption.IGNORE_CASE,
    )
    private val tags = Regex("<[^>]+>")
    private val spaces = Regex("[ \\t\\u00a0]+")

    fun extract(url: String, html: String, maxTextChars: Int = 20_000): ExtractedLink {
        val metas = metaRegex.findAll(html).mapNotNull { tag ->
            val attrs = attrRegex.findAll(tag.value).associate { match ->
                match.groupValues[1].lowercase() to (match.groupValues[3].ifEmpty { match.groupValues[4] })
            }
            val key = attrs["property"] ?: attrs["name"] ?: return@mapNotNull null
            key.lowercase() to attrs["content"].orEmpty()
        }.toMap()

        val title = decodeEntities(titleRegex.find(html)?.groupValues?.get(1)?.trim().orEmpty())
            .ifBlank { metas["og:title"].orEmpty() }
        val text = htmlToText(html).take(maxTextChars)

        return ExtractedLink(
            url = url,
            finalUrl = url,
            title = title,
            description = decodeEntities(
                metas["og:description"] ?: metas["description"] ?: metas["twitter:description"].orEmpty(),
            ),
            siteName = decodeEntities(metas["og:site_name"].orEmpty()),
            author = decodeEntities(metas["author"] ?: metas["article:author"].orEmpty()),
            publishedAt = metas["article:published_time"] ?: metas["date"].orEmpty(),
            canonicalUrl = canonicalRegex.find(html)?.let { tag ->
                hrefRegex.find(tag.value)?.groupValues?.let { it[2].ifEmpty { it[3] } }
            }.orEmpty(),
            imageUrl = metas["og:image"] ?: metas["twitter:image"].orEmpty(),
            videoUrl = metas["og:video"] ?: metas["og:video:url"].orEmpty(),
            text = text,
            html = html,
            hash = Sha256.hex(html),
        )
    }

    fun htmlToText(html: String): String {
        val withoutBlocks = dropBlocks.replace(html, " ")
        val withBreaks = lineBreaks.replace(withoutBlocks, "\n")
        val noTags = tags.replace(withBreaks, " ")
        val decoded = decodeEntities(noTags)
        return decoded.lines()
            .map { spaces.replace(it, " ").trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
    }

    fun decodeEntities(value: String): String {
        var result = value
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&mdash;", "—")
            .replace("&ndash;", "–")
            .replace("&hellip;", "…")
            .replace("&laquo;", "«")
            .replace("&raquo;", "»")
        val numeric = Regex("&#(x?)([0-9a-fA-F]+);")
        result = numeric.replace(result) { match ->
            val radix = if (match.groupValues[1].isEmpty()) 10 else 16
            val code = match.groupValues[2].toIntOrNull(radix)
            if (code != null && code > 0) code.toChar().toString() else match.value
        }
        return result
    }
}

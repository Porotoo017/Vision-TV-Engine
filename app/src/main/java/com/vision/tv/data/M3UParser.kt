package com.vision.tv.data

import com.vision.tv.data.model.Channel
import java.io.File
import java.io.InputStream
import java.security.MessageDigest

object M3UParser {
    private val logoRegex = Regex("tvg-logo=\"([^\"]*)\"")
    private val groupRegex = Regex("group-title=\"([^\"]*)\"")
    private val idRegex = Regex("tvg-id=\"([^\"]*)\"")
    private val nameRegex = Regex("tvg-name=\"([^\"]*)\"")
    private val ytEntryRegex = Regex("""<entry>([\s\S]*?)</entry>""")
    private val ytVideoIdRegex = Regex("<yt:videoId>([^<]+)</yt:videoId>")
    private val ytTitleRegex = Regex("""<title>([\s\S]*?)</title>""")

    private val promoNoiseKeywords = listOf(
        "#shorts", "#short", "official trailer", "tráiler oficial", "trailer oficial",
        "teaser oficial", "official teaser", "próximamente en cines"
    )

    fun parse(inputStream: InputStream): List<Channel> =
        inputStream.bufferedReader().use { parse(it.readText()) }

    fun parse(file: File): List<Channel> = parse(file.readText())

    fun parse(content: String): List<Channel> {
        val channels = mutableListOf<Channel>()
        val seenIds = HashSet<String>()
        var name = ""
        var logo: String? = null
        var group: String? = null
        var tvgId: String? = null
        var tvgName: String? = null

        content.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.startsWith("#EXTINF:")) {
                name = line.substringAfter(",", "").trim()
                logo = logoRegex.find(line)?.groupValues?.getOrNull(1)
                group = groupRegex.find(line)?.groupValues?.getOrNull(1)
                tvgId = idRegex.find(line)?.groupValues?.getOrNull(1)
                tvgName = nameRegex.find(line)?.groupValues?.getOrNull(1)
            } else if (line.startsWith("#EXTGRP:")) {
                group = line.substringAfter("#EXTGRP:", "").trim()
            } else if (line.isNotEmpty() && !line.startsWith("#")) {
                val urlPart = line.substringBefore("|")
                if (!urlPart.startsWith("http://") && !urlPart.startsWith("https://")) return@forEach
                val stableId = tvgId?.takeIf { it.isNotBlank() } ?: sha256(urlPart)
                if (!seenIds.add(stableId)) return@forEach
                val rawName = tvgName?.takeIf { it.isNotBlank() }
                    ?: name.takeIf { it.isNotBlank() }
                    ?: urlPart
                val cleanName = rawName.replace("Ⓨ", "").replace("Ⓖ", "").trim()
                channels.add(
                    Channel(
                        id = stableId,
                        name = cleanName,
                        url = urlPart,
                        logoUrl = logo?.takeIf { it.isNotBlank() },
                        group = normalizeGroup(group, cleanName)
                    )
                )
            }
        }
        return channels
    }

    fun parseYouTubeRss(xml: String, groupOverride: String? = null): List<Channel> {
        val items = mutableListOf<Channel>()
        val seen = HashSet<String>()

        for (match in ytEntryRegex.findAll(xml)) {
            val block = match.groupValues[1]
            val videoId = ytVideoIdRegex.find(block)?.groupValues?.getOrNull(1)?.trim() ?: continue
            val rawTitle = ytTitleRegex.find(block)?.groupValues?.getOrNull(1)?.trim() ?: continue
            val title = decodeXml(rawTitle)
            val lower = title.lowercase()

            if (promoNoiseKeywords.any { lower.contains(it) }) continue
            if (!seen.add(videoId)) continue

            val group = groupOverride ?: if (
                lower.contains("episodio") ||
                lower.contains("capítulo") ||
                lower.contains("capitulo") ||
                lower.contains("temporada") ||
                Regex("""t\d+\s*e\d+""").containsMatchIn(lower)
            ) {
                "Series VOD"
            } else {
                "Películas VOD"
            }

            items.add(
                Channel(
                    id = "yt_vod_$videoId",
                    name = title,
                    url = "https://www.youtube.com/watch?v=$videoId",
                    logoUrl = "https://i.ytimg.com/vi/$videoId/maxresdefault.jpg",
                    group = group
                )
            )
        }
        return items
    }

    fun normalizeGroup(rawGroup: String?, channelName: String = ""): String {
        val g = rawGroup?.trim().orEmpty()
        val lower = g.lowercase()
        val nameLower = channelName.lowercase()

        if (lower.contains("anime") ||
            nameLower.contains("anime visión") ||
            nameLower.contains("anime vision") ||
            nameLower.contains("beyblade") ||
            nameLower.contains("naruto") ||
            nameLower.contains("boruto") ||
            nameLower.contains("one piece") ||
            nameLower.contains("death note") ||
            nameLower.contains("inuyasha") ||
            nameLower.contains("captain tsubasa") ||
            nameLower.contains("hunter x hunter") ||
            nameLower.contains("jojo") ||
            nameLower.contains("yu-gi-oh")
        ) {
            return "Animé"
        }

        if (g.isBlank() || g.equals("Undefined", ignoreCase = true)) return "General"

        return when {
            lower.contains("deporte") || lower.contains("sport") || lower.contains("fútbol") || lower.contains("futbol") ||
                nameLower.contains("barça") || nameLower.contains("manchester city") -> "Deportes"
            lower.contains("noticia") || lower.contains("news") -> "Noticias"
            lower.contains("documental") || lower.contains("curiosidad") || lower.contains("investigación") ||
                lower.contains("investigacion") || lower.contains("paranormal") || lower.contains("crimen") ||
                lower.contains("cultura") || lower.contains("historia") || lower.contains("viaje") ||
                lower.contains("cocina") || lower.contains("naturaleza") || nameLower.contains("bbc earth") ||
                nameLower.contains("bbc historia") || nameLower.contains("curiosity") -> "Documentales"
            lower.contains("kid") || lower.contains("infantil") || lower.contains("niño") || lower.contains("nino") ||
                lower.contains("teen") || lower.contains("dibujo") || lower.contains("cartoon") ||
                nameLower.contains("bob esponja") || nameLower.contains("clan") || nameLower.contains("mr bean") -> "Dibujos Animados"
            lower.contains("película") || lower.contains("pelicula") || lower.contains("cine") ||
                lower.contains("movie") || lower.contains("acción") || lower.contains("accion") -> "Películas"
            lower.contains("novela") -> "Novelas"
            lower.contains("comedia") || lower.contains("comedy") -> "Comedia"
            lower.contains("serie") || lower.contains("policiaca") || lower.contains("ciencia ficción") ||
                lower.contains("retro") || lower.contains("south park") || lower.contains("reality") ||
                lower.contains("competencia") || nameLower.contains("bbc series") -> "Series"
            lower.contains("música") || lower.contains("musica") || lower.contains("music") || lower.contains("mtv") -> "Música"
            lower.contains("argentina") -> "Argentina"
            else -> g
        }
    }

    private fun decodeXml(s: String): String = s
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")

    private fun sha256(text: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(text.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

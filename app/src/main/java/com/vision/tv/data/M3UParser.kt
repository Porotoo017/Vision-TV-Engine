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

                val resolvedName = tvgName?.takeIf { it.isNotBlank() }
                    ?: name.takeIf { it.isNotBlank() }
                    ?: urlPart

                channels.add(
                    Channel(
                        id = stableId,
                        name = resolvedName,
                        url = urlPart,
                        logoUrl = logo?.takeIf { it.isNotBlank() },
                        group = group?.takeIf { it.isNotBlank() } ?: "General"
                    )
                )
            }
        }
        return channels
    }

    private fun sha256(text: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(text.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

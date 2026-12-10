package com.autovideocontroller.importer

import com.autovideocontroller.model.*

object CsvParser {
    fun parse(raw: String): ComparisonDocument {
        val rows = raw.trim().lines().filter { it.isNotBlank() }
        require(rows.size >= 5) { "CSV needs a heading plus at least four records." }
        val heading = rows.first().removePrefix("heading:").trim()
        val start = if (rows[1].lowercase().contains("title")) 2 else 1
        val items = rows.drop(start).map { line ->
            val p = line.split(',').map(String::trim)
            require(p.size >= 3) { "Each CSV row requires title,value,unit[,image]." }
            ComparisonItem(p[0], p[1], p[2], p.getOrElse(3) { "" })
        }
        return JsonParser.checked(ComparisonDocument(heading, items))
    }
}

package com.autovideocontroller.importer

import com.autovideocontroller.model.*
import org.json.JSONArray
import org.json.JSONObject

object JsonParser {
    fun parse(raw: String): ComparisonDocument {
        val trimmed = raw.trim()
        val root = if (trimmed.startsWith("{")) JSONObject(trimmed) else null
        val array = root?.getJSONArray("items") ?: JSONArray(trimmed)
        val documentHeading = root?.optString("heading").orEmpty()
        val items = (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            val unit = item.optString("unit").ifBlank { item.optString("heading").ifBlank { documentHeading } }
            ComparisonItem(item.optString("title"), item.optString("value"), unit, item.optString("image"))
        }
        return checked(ComparisonDocument(documentHeading.ifBlank { items.firstOrNull()?.unit.orEmpty() }, items))
    }
    internal fun checked(document: ComparisonDocument): ComparisonDocument {
        require(document.heading.isNotBlank()) { "A heading is required." }
        require(document.items.size in 4..100) { "Provide between 4 and 100 records." }
        require(document.items.all { it.title.isNotBlank() && it.value.isNotBlank() && it.unit.isNotBlank() }) { "Every record needs title, value and unit." }
        return document
    }
}

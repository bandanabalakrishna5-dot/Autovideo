package com.autovideocontroller.importer

import com.autovideocontroller.model.*
import org.json.JSONObject

object JsonParser {
    fun parse(raw: String): ComparisonDocument {
        val root = JSONObject(raw); val array = root.getJSONArray("items")
        val items = (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            ComparisonItem(item.optString("title"), item.optString("value"), item.optString("unit"), item.optString("image"))
        }
        return checked(ComparisonDocument(root.optString("heading"), items))
    }
    internal fun checked(document: ComparisonDocument): ComparisonDocument {
        require(document.heading.isNotBlank()) { "A heading is required." }
        require(document.items.size in 4..100) { "Provide between 4 and 100 records." }
        require(document.items.all { it.title.isNotBlank() && it.value.isNotBlank() && it.unit.isNotBlank() }) { "Every record needs title, value and unit." }
        return document
    }
}

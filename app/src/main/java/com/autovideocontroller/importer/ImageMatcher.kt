package com.autovideocontroller.importer

import android.net.Uri
import com.autovideocontroller.model.ComparisonItem

object ImageMatcher {
    /** Filename match first; unmatched entries use picker order. All results stay in memory. */
    fun match(items: List<ComparisonItem>, icons: List<Uri>): List<ComparisonItem> {
        val byName = icons.associateBy { it.lastPathSegment?.substringAfterLast('/')?.lowercase() }
        return items.mapIndexed { index, item ->
            item.copy(imageUri = byName[item.imageName.lowercase()] ?: icons.getOrNull(index))
        }
    }
}

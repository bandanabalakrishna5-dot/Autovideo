package com.autovideocontroller.model

import android.net.Uri

data class ComparisonItem(val title: String, val value: String, val unit: String, val imageName: String = "", val imageUri: Uri? = null)
data class ComparisonDocument(val heading: String, val items: List<ComparisonItem>)

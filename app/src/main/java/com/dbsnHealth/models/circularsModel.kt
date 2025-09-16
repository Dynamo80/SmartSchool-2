package com.dbsnHealth.models

data class circularsModel(
    val title: String,
    val date: String,
    val content: String,
    var isExpanded: Boolean = false
)

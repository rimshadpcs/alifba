package com.alifba.alifba.data.models

data class Badge(
    val id: String = "",
    val title: String = "",
    val name: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val criteria: Criteria = Criteria(),
    /** "stamp" for a stamp earned in an activity; empty for an ordinary badge */
    val kind: String = ""
) {
    val isStamp: Boolean get() = kind == "stamp"
}

data class Criteria(
    val type: String = "",
    val count: Int? = null
)

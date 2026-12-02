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

/**
 * A child's achievements split for display: stamps (earned in activities) and badges (earned in
 * lessons), each with its heading. A group with nothing in it is left out.
 */
fun achievementGroups(all: List<Badge>): List<Pair<String, List<Badge>>> =
    listOf("Stamps" to all.filter { it.isStamp }, "Badges" to all.filterNot { it.isStamp }).filter { it.second.isNotEmpty() }

data class Criteria(
    val type: String = "",
    val count: Int? = null
)

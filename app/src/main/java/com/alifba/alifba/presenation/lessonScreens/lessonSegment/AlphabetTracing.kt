package com.smarttoolfactory.tutorial1_1basics.chapter6_graphics

import androidx.compose.ui.geometry.Offset

data class PathSegmentInfo(
    val index: Int,
    val position: Offset,
    val distance: Float,
    val tangent: Double,
    val isCompleted: Boolean = false
)

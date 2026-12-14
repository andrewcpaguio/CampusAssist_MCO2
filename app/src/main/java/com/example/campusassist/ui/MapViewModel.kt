package com.example.campusassist.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel

/**
 * ViewModel managing the interactive state of the campus map:
 * - Selected category filter
 * - Selected building for route preview
 * - Zoom scale and Pan offset for interactive Canvas map navigation
 */
class MapViewModel : ViewModel() {
    var selectedCategoryName by mutableStateOf<String?>(null)
        private set

    var routeTargetBuildingCode by mutableStateOf<String?>(null)
        private set

    var zoomScale by mutableFloatStateOf(1f)
        private set

    var panOffset by mutableStateOf(Offset.Zero)
        private set

    fun onSelectCategory(category: String?) {
        selectedCategoryName = category
    }

    fun onSelectBuildingCode(code: String?) {
        routeTargetBuildingCode = code
        resetTransform()
    }

    fun updateTransform(zoomChange: Float, offsetChange: Offset) {
        zoomScale = (zoomScale * zoomChange).coerceIn(1f, 4f)
        panOffset += offsetChange
    }

    fun resetTransform() {
        zoomScale = 1f
        panOffset = Offset.Zero
    }
}

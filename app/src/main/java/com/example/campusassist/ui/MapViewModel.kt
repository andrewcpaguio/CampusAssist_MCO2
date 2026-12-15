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
    // [STATE] Selected map category filter state.
    var selectedCategoryName by mutableStateOf<String?>(null)
        private set

    // [STATE] Target building code selected for route preview.
    var routeTargetBuildingCode by mutableStateOf<String?>(null)
        private set

    // [STATE] Current canvas zoom scale factor.
    var zoomScale by mutableFloatStateOf(1f)
        private set

    // [STATE] Current canvas pan translation offset.
    var panOffset by mutableStateOf(Offset.Zero)
        private set

    /**
     * Updates selected category filter.
     */
    fun onSelectCategory(category: String?) {
        // [DEMO] Tap map category filter -> onSelectCategory() -> state update -> filtered markers displayed.
        selectedCategoryName = category
    }

    /**
     * Sets target building code for route navigation.
     */
    fun onSelectBuildingCode(code: String?) {
        // [DEMO] Tap building marker -> onSelectBuildingCode() -> target set & transform reset -> route preview shown.
        routeTargetBuildingCode = code
        resetTransform()
    }

    /**
     * Updates zoom and pan transform during pinch/drag gestures.
     */
    fun updateTransform(zoomChange: Float, offsetChange: Offset) {
        // [DEMO] Pinch/drag canvas -> updateTransform() -> zoomScale and panOffset updated -> smooth map panning/zooming.
        zoomScale = (zoomScale * zoomChange).coerceIn(1f, 4f)
        panOffset += offsetChange
    }

    /**
     * Resets zoom and pan offsets to default view.
     */
    fun resetTransform() {
        // [DEMO] Click reset view -> resetTransform() -> scale=1f, offset=0 -> map centers.
        zoomScale = 1f
        panOffset = Offset.Zero
    }
}

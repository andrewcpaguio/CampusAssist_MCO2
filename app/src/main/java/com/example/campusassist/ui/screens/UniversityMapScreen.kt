package com.example.campusassist.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsOff
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campusassist.data.CampusData
import com.example.campusassist.ui.MapViewModel
import com.example.campusassist.ui.components.CampusCard
import com.example.campusassist.ui.components.CampusSearchField
import com.example.campusassist.ui.components.ChoiceChipRow

data class MapPoint(val x: Float, val y: Float)
data class MapRect(val x: Float, val y: Float, val w: Float, val h: Float)

data class MapLegendCategory(
    val name: String,
    val color: Color,
    val officeId: String
)

data class CampusBuilding(
    val code: String,
    val name: String,
    val categoryName: String,
    val officeId: String,
    val destinationPoint: MapPoint,
    val waypoints: List<MapPoint>,
    val waypointBuildings: List<String>,
    val landmarksToPass: List<String>
)

val mapLegendCategories = listOf(
    MapLegendCategory("ADMINISTRATION", Color(0xFFD32F2F), "administration"), // Red
    MapLegendCategory("COLLEGE OF MANAGEMENT", Color(0xFF1976D2), "management"), // Blue
    MapLegendCategory("COLLEGE OF ENGINEERING AND ARCHITECTURE", Color(0xFFE65100), "engineering"), // Orange
    MapLegendCategory("COLLEGE OF AGRICULTURE AND TECHNOLOGY", Color(0xFFFBC02D), "agriculture"), // Yellow
    MapLegendCategory("COLLEGE OF COMPUTING AND INFORMATION SCIENCES", Color(0xFF7B1FA2), "computing"), // Purple
    MapLegendCategory("COLLEGE OF EDUCATION", Color(0xFF7CB342), "education"), // Light Green
    MapLegendCategory("COLLEGE OF CRIMINAL JUSTICE AND SCIENCES", Color(0xFF00897B), "criminal_justice"), // Teal
    MapLegendCategory("COLLEGE OF NURSING", Color(0xFF2E7D32), "nursing"), // Dark Green
    MapLegendCategory("GRADUATE SCHOOL", Color(0xFF6D4C41), "graduate_school"), // Brown
    MapLegendCategory("NATIONAL SERVICE TRAINING PROGRAM", Color(0xFFE91E63), "nstp"), // Pink
    MapLegendCategory("MINI PARK / LANDSCAPE", Color(0xFF80CBC4), "mini_park"), // Light Teal
    MapLegendCategory("ATHLETICS AND RECREATIONAL AREA", Color(0xFF4CAF50), "athletics") // Green
)

val MAIN_GATE = MapPoint(0.60f, 0.54f)

val MAP_RECTS: Map<String, MapRect> = mapOf(
    "B" to MapRect(0.48f, 0.18f, 0.04f, 0.03f),
    "C" to MapRect(0.53f, 0.16f, 0.04f, 0.03f),
    "D" to MapRect(0.44f, 0.22f, 0.04f, 0.03f),
    "E" to MapRect(0.56f, 0.25f, 0.05f, 0.05f),
    "F" to MapRect(0.40f, 0.33f, 0.04f, 0.03f),
    "G" to MapRect(0.42f, 0.28f, 0.04f, 0.03f),
    "H" to MapRect(0.45f, 0.35f, 0.04f, 0.03f),
    "I" to MapRect(0.42f, 0.40f, 0.06f, 0.04f),
    "J" to MapRect(0.48f, 0.42f, 0.04f, 0.03f),
    "K" to MapRect(0.51f, 0.38f, 0.04f, 0.03f),
    "L" to MapRect(0.54f, 0.42f, 0.04f, 0.04f),
    "A" to MapRect(0.19f, 0.38f, 0.04f, 0.04f),
    "M" to MapRect(0.16f, 0.44f, 0.04f, 0.04f),
    "N" to MapRect(0.14f, 0.50f, 0.04f, 0.05f),
    "O" to MapRect(0.13f, 0.56f, 0.04f, 0.04f),
    "P" to MapRect(0.15f, 0.61f, 0.04f, 0.04f),
    "Q" to MapRect(0.18f, 0.66f, 0.04f, 0.04f),
    "R" to MapRect(0.21f, 0.70f, 0.04f, 0.04f),
    "S" to MapRect(0.33f, 0.62f, 0.04f, 0.06f),
    "T" to MapRect(0.36f, 0.68f, 0.04f, 0.06f),
    "U" to MapRect(0.23f, 0.76f, 0.05f, 0.03f),
    "V" to MapRect(0.30f, 0.78f, 0.05f, 0.03f),
    "W" to MapRect(0.38f, 0.80f, 0.05f, 0.03f),
    "X" to MapRect(0.20f, 0.82f, 0.04f, 0.04f),
    "Y" to MapRect(0.36f, 0.85f, 0.05f, 0.03f)
)

val campusBuildings = listOf(
    CampusBuilding("A", "FOUR STOREY COED BUILDING (BLDG A)", "COLLEGE OF EDUCATION", "education", MapPoint(0.21f, 0.40f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.45f, 0.54f), MapPoint(0.30f, 0.45f)), listOf("I"), listOf(" ")),
    CampusBuilding("B", "COM BUILDING BUSINESS STALLS (BLDG B)", "COLLEGE OF MANAGEMENT", "management", MapPoint(0.50f, 0.19f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.55f, 0.40f), MapPoint(0.48f, 0.25f)), listOf("I", "H"), listOf(" ")),
    CampusBuilding("C", "FOUR STOREY CCIS BUILDING (BLDG C)", "COLLEGE OF COMPUTING AND INFORMATION SCIENCES", "computing", MapPoint(0.55f, 0.17f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.55f, 0.40f), MapPoint(0.52f, 0.25f)), listOf("I", "H"), listOf(" ")),
    CampusBuilding("D", "FOUR STOREY CCIS BUILDING (BLDG D)", "COLLEGE OF COMPUTING AND INFORMATION SCIENCES", "computing", MapPoint(0.46f, 0.23f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.55f, 0.40f), MapPoint(0.46f, 0.28f)), listOf("I", "H"), listOf(" ")),
    CampusBuilding("E", "TWO STOREY RESEARCH AND EXTENSION BUILDING (BLDG E)", "COLLEGE OF ENGINEERING AND ARCHITECTURE", "engineering", MapPoint(0.58f, 0.27f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.58f, 0.40f), MapPoint(0.56f, 0.30f)), listOf("I", "K"), listOf(" ")),
    CampusBuilding("F", "SOCIO CULTURAL CENTER (BLDG F)", "ADMINISTRATION", "administration", MapPoint(0.42f, 0.34f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.48f, 0.45f), MapPoint(0.42f, 0.38f)), listOf("I"), listOf(" ")),
    CampusBuilding("G", "POWERHOUSE & SAFETY BUILDING (BLDG G)", "ADMINISTRATION", "administration", MapPoint(0.44f, 0.29f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.48f, 0.45f), MapPoint(0.44f, 0.34f)), listOf("I"), listOf(" ")),
    CampusBuilding("H", "BUSINESS DEVELOPMENT CENTER (BLDG H)", "ADMINISTRATION", "business_development", MapPoint(0.47f, 0.36f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.50f, 0.45f)), listOf("I"), listOf(" ")),
    CampusBuilding("I", "FOUR STOREY COM BUILDING (BLDG I)", "COLLEGE OF MANAGEMENT", "management", MapPoint(0.45f, 0.42f), listOf(MapPoint(0.60f, 0.54f)), listOf(), listOf(" ")),
    CampusBuilding("J", "ADMINISTRATIVE SUPPORT BUILDING (BLDG J)", "ADMINISTRATION", "administration", MapPoint(0.50f, 0.43f), listOf(MapPoint(0.60f, 0.54f)), listOf(), listOf(" ")),
    CampusBuilding("K", "ADMINISTRATIVE WING (BLDG K)", "ADMINISTRATION", "administration", MapPoint(0.53f, 0.38f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.53f, 0.48f)), listOf(), listOf(" ")),
    CampusBuilding("L", "THREE STOREY CEA BUILDING (BLDG L)", "COLLEGE OF ENGINEERING AND ARCHITECTURE", "engineering", MapPoint(0.56f, 0.44f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.56f, 0.48f)), listOf(), listOf(" ")),
    CampusBuilding("M", "TWO STOREY CAT BUILDING (BLDG M)", "COLLEGE OF AGRICULTURE AND TECHNOLOGY", "agriculture", MapPoint(0.18f, 0.46f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.45f, 0.54f), MapPoint(0.30f, 0.45f), MapPoint(0.18f, 0.46f)), listOf("I", "A"), listOf(" ")),
    CampusBuilding("N", "HRM BUILDING 1 (BLDG N)", "COLLEGE OF MANAGEMENT", "management", MapPoint(0.16f, 0.52f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.45f, 0.54f), MapPoint(0.30f, 0.45f), MapPoint(0.18f, 0.46f), MapPoint(0.16f, 0.52f)), listOf("I", "A", "M"), listOf(" ")),
    CampusBuilding("O", "HRM BUILDING 2 (BLDG O)", "COLLEGE OF MANAGEMENT", "management", MapPoint(0.15f, 0.58f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.45f, 0.54f), MapPoint(0.30f, 0.45f), MapPoint(0.18f, 0.46f), MapPoint(0.16f, 0.52f), MapPoint(0.15f, 0.58f)), listOf("I", "A", "M", "N"), listOf(" ")),
    CampusBuilding("P", "ADMINISTRATION BUILDING 2 (BLDG P)", "ADMINISTRATION", "administration", MapPoint(0.17f, 0.63f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.45f, 0.54f), MapPoint(0.30f, 0.45f), MapPoint(0.18f, 0.46f), MapPoint(0.16f, 0.52f), MapPoint(0.15f, 0.58f), MapPoint(0.17f, 0.63f)), listOf("I", "A", "M", "N", "O"), listOf(" ")),
    CampusBuilding("Q", "OFFICE OF THE UNIVERSITY PRESIDENT (BLDG Q)", "ADMINISTRATION", "administration", MapPoint(0.20f, 0.68f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.45f, 0.54f), MapPoint(0.30f, 0.45f), MapPoint(0.18f, 0.46f), MapPoint(0.16f, 0.52f), MapPoint(0.15f, 0.58f), MapPoint(0.17f, 0.63f), MapPoint(0.20f, 0.68f)), listOf("I", "A", "M", "N", "O", "P"), listOf(" ")),
    CampusBuilding("R", "STUDENT AFFAIRS & SERVICES BUILDING (SAS BLDG R)", "ADMINISTRATION", "administration", MapPoint(0.23f, 0.72f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.45f, 0.54f), MapPoint(0.30f, 0.45f), MapPoint(0.18f, 0.46f), MapPoint(0.16f, 0.52f), MapPoint(0.15f, 0.58f), MapPoint(0.17f, 0.63f), MapPoint(0.20f, 0.68f), MapPoint(0.23f, 0.72f)), listOf("I", "A", "M", "N", "O", "P", "Q"), listOf(" ")),
    CampusBuilding("S", "GRADUATE SCHOOL OFFICE (BLDG S)", "GRADUATE SCHOOL", "graduate_school", MapPoint(0.35f, 0.65f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.50f, 0.50f), MapPoint(0.40f, 0.55f), MapPoint(0.35f, 0.65f)), listOf("I", "H"), listOf(" ")),
    CampusBuilding("T", "ATHLETIC FIELD (BLDG T)", "ATHLETICS AND RECREATIONAL AREA", "athletics", MapPoint(0.38f, 0.71f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.50f, 0.50f), MapPoint(0.40f, 0.55f), MapPoint(0.38f, 0.71f)), listOf("I", "H", "S"), listOf(" ")),
    CampusBuilding("U", "BALAY ALUMNI (BLDG U)", "ADMINISTRATION", "administration", MapPoint(0.23f, 0.76f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.50f, 0.50f), MapPoint(0.40f, 0.55f), MapPoint(0.30f, 0.70f), MapPoint(0.23f, 0.76f)), listOf("I", "H", "S"), listOf(" ")),
    CampusBuilding("V", "THREE STOREY CON BUILDING (BLDG V)", "COLLEGE OF NURSING", "nursing", MapPoint(0.32f, 0.80f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.50f, 0.50f), MapPoint(0.40f, 0.55f), MapPoint(0.32f, 0.80f)), listOf("I", "H", "S"), listOf(" ")),
    CampusBuilding("W", "FOUR STOREY CCJS BUILDING (BLDG W)", "COLLEGE OF CRIMINAL JUSTICE AND SCIENCES", "criminal_justice", MapPoint(0.40f, 0.82f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.50f, 0.50f), MapPoint(0.42f, 0.70f), MapPoint(0.40f, 0.82f)), listOf("I", "H", "S"), listOf(" ")),
    CampusBuilding("X", "PROPOSED CCJS EXPANSION BUILDING (BLDG X)", "COLLEGE OF CRIMINAL JUSTICE AND SCIENCES", "criminal_justice", MapPoint(0.22f, 0.84f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.50f, 0.50f), MapPoint(0.40f, 0.55f), MapPoint(0.30f, 0.70f), MapPoint(0.23f, 0.76f), MapPoint(0.22f, 0.84f)), listOf("I", "H", "S"), listOf(" ")),
    CampusBuilding("Y", "NSTP AREA (BLDG Y)", "NATIONAL SERVICE TRAINING PROGRAM", "nstp", MapPoint(0.38f, 0.87f), listOf(MapPoint(0.60f, 0.54f), MapPoint(0.50f, 0.50f), MapPoint(0.42f, 0.70f), MapPoint(0.38f, 0.87f)), listOf("I", "H", "S"), listOf(" "))
)

/**
 * Screen: University Map screen where users search campus infrastructure, filter buildings by department category, tap building markers to view visual routing from Main Gate, and explore pinch-to-zoom interactive Canvas map navigation.
 * States: Loaded (populated building list and interactive canvas map), Route Preview Sheet (showing visual route and walking directions or "Route Not Available" state).
 * Connects to: Office Detail (Routes.OFFICE_DETAIL).
 * UI track: Stateful screen hoisting selected building (rememberSaveable) and search query (rememberSaveable). Uses Material 3 LazyColumn, ChoiceChipRow, ModalBottomSheet, Canvas drawing, and transformable canvas gestures via MapViewModel.
 * Logic track: ViewModel (MapViewModel) managing zoom scale, pan offset, selected category, and target building code.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversityMapScreen(
    onOpenOffice: (String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    viewModel: MapViewModel = viewModel()
) {
    // [STATE] Saved building code and search query hoisted in rememberSaveable.
    var savedBuildingCode by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val targetCode = viewModel.routeTargetBuildingCode ?: savedBuildingCode

    // [LOGIC] Looks up target campus building for route preview.
    val routeTargetBuilding = remember(targetCode) {
        targetCode?.let { code -> campusBuildings.firstOrNull { it.code == code } }
    }

    // [LOGIC] Derived state filtering buildings by category and search query.
    val filteredBuildings = remember(viewModel.selectedCategoryName, searchQuery) {
        campusBuildings.filter { building ->
            (viewModel.selectedCategoryName == null || building.categoryName == viewModel.selectedCategoryName) &&
            (searchQuery.isBlank() || building.name.contains(searchQuery, ignoreCase = true) || building.code.contains(searchQuery, ignoreCase = true) || building.categoryName.contains(searchQuery, ignoreCase = true))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        BuildingsAndLegendList(
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            selectedCategory = viewModel.selectedCategoryName,
            onCategorySelect = viewModel::onSelectCategory,
            buildings = filteredBuildings,
            onSelectBuilding = { building ->
                // [DEMO] Tap building card -> onSelectBuilding() -> sets route target building in ViewModel -> opens route sheet.
                savedBuildingCode = building.code
                viewModel.onSelectBuildingCode(building.code)
            }
        )
    }

    routeTargetBuilding?.let { building ->
        ModalBottomSheet(
            onDismissRequest = {
                savedBuildingCode = null
                viewModel.onSelectBuildingCode(null)
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            CustomRouteMapSheet(
                building = building,
                viewModel = viewModel,
                onSelectBuilding = { newBuilding ->
                    savedBuildingCode = newBuilding.code
                    viewModel.onSelectBuildingCode(newBuilding.code)
                },
                onOpenOffice = {
                    savedBuildingCode = null
                    viewModel.onSelectBuildingCode(null)
                    onOpenOffice(building.officeId)
                }
            )
        }
    }
}

@Composable
private fun BuildingsAndLegendList(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: String?,
    onCategorySelect: (String?) -> Unit,
    buildings: List<CampusBuilding>,
    onSelectBuilding: (CampusBuilding) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Map, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Campus Navigator", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    "Tap any infrastructure card or map marker to generate a step-by-step visual route from the Main Gate.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            CampusSearchField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = "Search building code or name (e.g., Bldg A, Library)…",
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        item {
            Text("Filter by Department", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            ChoiceChipRow(
                items = listOf(null) + mapLegendCategories.map { it.name },
                selected = selectedCategory,
                onSelected = onCategorySelect,
                label = { name -> name ?: "All Categories" },
                selectedContainer = MaterialTheme.colorScheme.primary,
                selectedContent = MaterialTheme.colorScheme.onPrimary
            )
        }

        items(buildings, key = { it.code }) { building ->
            BuildingCard(
                building = building,
                onClick = { onSelectBuilding(building) }
            )
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun BuildingCard(
    building: CampusBuilding,
    onClick: () -> Unit
) {
    val legendCat = mapLegendCategories.firstOrNull { it.name == building.categoryName }
    val categoryColor = legendCat?.color ?: MaterialTheme.colorScheme.primary

    CampusCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(categoryColor, CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    building.code,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    building.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    building.categoryName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Filled.Navigation, contentDescription = "Show Route", tint = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun CustomRouteMapSheet(
    building: CampusBuilding,
    viewModel: MapViewModel,
    onSelectBuilding: (CampusBuilding) -> Unit,
    onOpenOffice: () -> Unit
) {
    val office = CampusData.office(building.officeId)
    val legendCat = mapLegendCategories.firstOrNull { it.name == building.categoryName }
    val categoryColor = legendCat?.color ?: MaterialTheme.colorScheme.primary
    // [STATE] Transformable state for pinch-to-zoom and pan gestures on Canvas map.
    val transformState = rememberTransformableState { zoomChange, offsetChange, _ ->
        viewModel.updateTransform(zoomChange, offsetChange)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Route to Bldg ${building.code}",
            style = MaterialTheme.typography.headlineSmall,
            color = categoryColor,
            textAlign = TextAlign.Center
        )
        Text(
            building.name,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .clipToBounds()
                .background(Color(0xFFF0F4F0), RoundedCornerShape(16.dp))
                .border(2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                .transformable(state = transformState)
                .graphicsLayer {
                    scaleX = viewModel.zoomScale
                    scaleY = viewModel.zoomScale
                    translationX = viewModel.panOffset.x
                    translationY = viewModel.panOffset.y
                }
                .padding(8.dp)
        ) {
            val w = maxWidth
            val h = maxHeight

            // 1. Draw Background Elements (Oval and Roads via Canvas)
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawOval(
                    color = Color(0xFF4CAF50),
                    topLeft = Offset(w.toPx() * 0.18f, h.toPx() * 0.38f),
                    size = Size(w.toPx() * 0.20f, h.toPx() * 0.35f)
                )

                val roadPath = Path().apply {
                    moveTo(w.toPx() * MAIN_GATE.x, h.toPx() * MAIN_GATE.y)
                    lineTo(w.toPx() * 0.50f, h.toPx() * 0.45f)
                    lineTo(w.toPx() * 0.45f, h.toPx() * 0.30f)
                }
                drawPath(
                    path = roadPath,
                    color = Color.LightGray.copy(alpha = 0.6f),
                    style = Stroke(width = 40f, cap = StrokeCap.Round)
                )

                val bottomRoad = Path().apply {
                    moveTo(w.toPx() * MAIN_GATE.x, h.toPx() * MAIN_GATE.y)
                    lineTo(w.toPx() * 0.40f, h.toPx() * 0.70f)
                }
                drawPath(
                    path = bottomRoad,
                    color = Color.LightGray.copy(alpha = 0.6f),
                    style = Stroke(width = 25f, cap = StrokeCap.Round)
                )
            }

            // 2. Draw Relevant & Tappable Building Nodes
            MAP_RECTS.forEach { (code, rect) ->
                val isDestination = code == building.code
                val isWaypoint = code in building.waypointBuildings

                if (isDestination || isWaypoint) {
                    val legendColor = mapLegendCategories.firstOrNull { it.name == campusBuildings.firstOrNull { b -> b.code == code }?.categoryName }?.color ?: Color.Gray
                    val targetBuilding = campusBuildings.firstOrNull { it.code == code }

                    MapBuildingNode(
                        code = code,
                        color = if (isDestination) categoryColor else legendColor,
                        isHighlighted = isDestination,
                        onClick = targetBuilding?.let { { onSelectBuilding(it) } },
                        modifier = Modifier.offset(
                            x = (w * rect.x),
                            y = (h * rect.y)
                        ),
                        width = (w * rect.w),
                        height = (h * rect.h)
                    )

                    Text(
                        text = if (isDestination) "Point B" else "Pass by: $code",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.offset(
                            x = (w * rect.x) + (w * rect.w) + 4.dp,
                            y = (h * rect.y) + (h * rect.h) / 2 - 8.dp
                        )
                    )
                }
            }

            // 3. Draw Route Dashed Line via Canvas
            if (building.waypoints.isNotEmpty()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val path = Path().apply {
                        moveTo(w.toPx() * MAIN_GATE.x, h.toPx() * MAIN_GATE.y)
                        building.waypoints.forEach { wp ->
                            lineTo(w.toPx() * wp.x, h.toPx() * wp.y)
                        }
                        lineTo(w.toPx() * building.destinationPoint.x, h.toPx() * building.destinationPoint.y)
                    }

                    drawPath(
                        path = path,
                        color = Color(0xFFD32F2F),
                        style = Stroke(
                            width = 6f,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                        )
                    )
                }
            }

            // 4. Point A Marker (Main Gate)
            Column(
                modifier = Modifier.offset(
                    x = (w * MAIN_GATE.x) - 16.dp,
                    y = (h * MAIN_GATE.y) - 16.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(32.dp).background(Color.Blue, CircleShape).border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("A", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Text("Main Gate", fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }

            // 5. Point B Marker (Destination Pin Overlay)
            Column(
                modifier = Modifier.offset(
                    x = (w * building.destinationPoint.x) - 16.dp,
                    y = (h * building.destinationPoint.y) - 16.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(categoryColor, CircleShape)
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("B", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // [EDGE] "Route Not Available" state displayed when detailed walking directions are absent.
        if (building.landmarksToPass.isEmpty()) {
            CampusCard(color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.DirectionsOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Route Not Available",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "Detailed walking directions for this building are currently unavailable.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            CampusCard(color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                Text("Walking Directions:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))

                building.landmarksToPass.forEachIndexed { index, instruction ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(categoryColor.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = categoryColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            instruction,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (office != null) {
            Button(onClick = onOpenOffice, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Domain, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("View Office Information")
            }
        }
    }
}

@Composable
private fun MapBuildingNode(
    code: String,
    color: Color,
    isHighlighted: Boolean,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .background(if (isHighlighted) color else color.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
            .border(if (isHighlighted) 2.dp else 0.5.dp, Color.White, RoundedCornerShape(2.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = code,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

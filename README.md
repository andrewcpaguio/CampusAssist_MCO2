# CampusAssist (Android · Kotlin · Jetpack Compose)

Android Studio conversion of the **CampusAssist** layout design (`LayoutDesignPAel.docx`).
It is an offline campus guide with seven screens: Dashboard, Offices Directory, Office Details,
Services & Procedures, University Map & Campus Navigator, Search Results, and Emergency & Safety.
The code follows the IT 303 learning plan (Lessons 1–7).

## Open & run
1. Android Studio Ladybug (2024.2) or newer → **File ▸ Open** → pick this folder.
2. Let Gradle sync (AGP 8.7.3, Kotlin 2.0.21, JDK 17 bundled with Android Studio).
3. Run the `app` configuration on an emulator or device (minSdk 26, targetSdk 35).

Tests:
- Unit tests: `./gradlew testDebugUnitTest` (`app/src/test/.../CampusDataTest.kt`)
- Room database & migration tests (needs an emulator/device): `./gradlew connectedDebugAndroidTest` (`app/src/androidTest/.../CampusDaoTest.kt` & `NavigationTest.kt`)

## Project structure
```
app/src/main/java/com/example/campusassist/
├── MainActivity.kt                 single activity, enableEdgeToEdge + setContent
├── CampusAssistApplication.kt      creates the AppContainer (manual DI)
├── data/
│   ├── Models.kt                   data classes / enums (Office, CampusRoom, CampusService, Requirement, Hotline, HotlineGroup…)
│   ├── CampusData.kt               bundled offline campus content (offices, room lists, services, hotlines, forms, protocols)
│   ├── CampusRepository.kt         user data: pins, checklist, recent searches (Flow, atomic toggles, stale data pruning)
│   ├── AppContainer.kt
│   └── local/                      Room: Entities.kt, CampusDao.kt, CampusDatabase.kt (MIGRATION_1_2, exportSchema = true)
├── navigation/
│   ├── CampusDestinations.kt       routes + bottom-nav destinations
│   └── CampusNavHost.kt            NavHost / navigation graph with launchSingleTop & arguments
├── ui/
│   ├── CampusAssistApp.kt          Scaffold, TopAppBar, NavigationBar, ModalNavigationDrawer, SnackbarHost
│   ├── CampusViewModel.kt          app-wide StateFlow (pins + checklist) with SharedFlow user messages
│   ├── HomeViewModel.kt            dashboard chip & persona state in SavedStateHandle
│   ├── SearchViewModel.kt          search state in SavedStateHandle, debounced background flow
│   ├── MapViewModel.kt             interactive map zoom, pan, & building route selection
│   ├── components/CommonComponents.kt   reusable composables
│   ├── screens/                    Home, Offices, OfficeDetail, Services, Map, Search, Emergency
│   └── theme/                      Color.kt, Type.kt (Public Sans), Shape.kt, Theme.kt
└── util/                           Intents (dial/email/share with dialer availability checks), AppClock (shared Asia/Manila ticker)
```

## Syllabus (learning plan) → where it is in the code
| Lesson / topic | Where |
|---|---|
| **L1 Kotlin basics** – data classes, enums, `when`, collections, extension functions, null safety | `data/Models.kt`, `data/CampusData.kt`, `util/StateSavers.kt` (`Set.toggle`), precomputed search terms |
| **L2 Compose fundamentals** – composable functions, `remember`, `rememberSaveable`, `mutableStateOf`, recomposition, user input | Every screen; e.g. `HomeScreen` (chips, persona, search text), `OfficesScreen` (query + category), `UniversityMapScreen` (`rememberSaveable` building targets) |
| **L2 Material 3 basics / accessibility** | `ui/theme/*` (design's navy/teal palette, Public Sans), `res/values/strings.xml` localized strings, content descriptions on icons, 48dp touch targets, `toggleable` checklist rows with `Role.Checkbox` |
| **L3 Layouts** – Column, Row, Box, Modifiers, Alignment/Arrangement, Shapes/Elevation/Surface | `CommonComponents.kt` (`CampusCard`, `IconBox`, `TagPill`), all screens |
| **L3 Material 3 components** – Card, Scaffold, FAB, Dialog, App bars, SnackbarHost | `CampusAssistApp.kt` (Scaffold, TopAppBar, NavigationBar, SnackbarHost), `EmergencyScreen` (ExtendedFloatingActionButton “SOS Security”), AlertDialogs (floor diagram, form guide, multi-stop map), ModalBottomSheet (office profile, custom route sheet, campus guide), SegmentedButton, FilterChip, Checkbox, LinearProgressIndicator |
| **L3 Reusable / stateless vs stateful / state hoisting** | `CampusSearchField`, `ChoiceChipRow<T>`, `NumberedStep`, `EmptyState` are stateless – state is hoisted to the screen or ViewModel |
| **L3 Lists** – LazyColumn, LazyRow, FlowRow | Every screen is a `LazyColumn`; chip rows use `LazyRow`; tags use `FlowRow` |
| **L4 Navigation** – single activity, NavController/NavHost, back stack, passing data, bottom nav, drawer, overflow menu | `navigation/CampusNavHost.kt` (`office/{officeId}`, `services?serviceId=`, `search?q=`), `navigateToTab()` (save/restore back stack), `ModalNavigationDrawer` + profile overflow `DropdownMenu` in `CampusAssistApp.kt` |
| **L5 Lifecycle & side effects** – lifecycle observer, configuration changes, `LaunchedEffect`, `DisposableEffect`, `rememberCoroutineScope` | `util/LifecycleUtils.kt` (`AppClock` – shared `Asia/Manila` ticker + `DisposableEffect` ON_RESUME), `ServicesScreen` (`LaunchedEffect` auto-scroll), drawer open/close via `rememberCoroutineScope`, `rememberSaveable` for rotation |
| **L6 Architecture (UI layer)** – MVVM, ViewModel, UI state, StateFlow, `collectAsState` | `CampusViewModel`, `HomeViewModel`, `SearchViewModel`, `MapViewModel` (`StateFlow`, `stateIn`, `combine`, `SavedStateHandle`, `flowOn(Dispatchers.Default)`), collected with `collectAsStateWithLifecycle()` |
| **L7 Persistence** – Room entities, DAO, database, coroutines, `suspend`, Flow, DB testing | `data/local/*` (Room v2, `MIGRATION_1_2`, `@Transaction` atomic toggles, `exportSchema = true`), `CampusRepository`, `CampusDaoTest` (atomic toggle, pruning, and Room migration test), `NavigationTest` (Compose navigation UI tests) |

## Features
- **Dashboard:** offline status, global search (opens Search Results), dynamic category chips derived from `CampusData`, Students/Faculty/Visitors persona spotlight with safe fallback, Explore Hub tiles, Frequently Searched, one-tap hotlines, Campus Guide sheet, `HomeViewModel` state persistence, and `strings.xml` localization.
- **Offices Directory:** search + category chips, bookmark (saved in Room), expandable “Services Provided”, office profile bottom sheet with "Rooms by Floor", empty state, safe TODO placeholder hiding.
- **Office Details:** live “Open Now / Closed” Asia/Manila badge, tap-to-call / tap-to-email with dialer availability checks, "Rooms by Floor" accordion grouped by floor and section (CAT, CCJS, CCIS, CEA, COM, Administration, Business Development Center), landmarks, service accordion, requirements & tips, quick route, floor diagram dialog, share.
- **Services & Procedures:** category chips, expandable service cards, requirement checklist with stable `Requirement` IDs (`serviceId#requirementId`) and progress (saved in Room), step-by-step procedures, multi-office clearance route.
- **University Map & Campus Navigator:** interactive Canvas map with pinch-to-zoom and pan (`MapViewModel` transformable state), department legend filtering, step-by-step visual route from Main Gate to buildings A-Y, persistent target building selection (`rememberSaveable`), walking directions, and "Route Not Available" safety card for incomplete routes.
- **Search Results:** scope chips, services / offices / forms / hotlines sections, debounced (250ms) background search (`Dispatchers.Default`) with precomputed search terms per item, sample form guide, related queries, recent searches with case-insensitive normalization and 5-item pruning (Room).
- **Emergency & Safety:** hotlines grouped into **NWSSU Emergency Hotlines** and **Calbayog City Emergency Hotlines** with multi-number support, individual tap-to-call buttons per number (`dialNumber` with dialer validation), assembly points, accordion protocols, and SOS FAB wired to Security Guard.

All campus content is bundled in `CampusData.kt`, so the app works with no internet connection.
Phone actions check dialer availability and use `ACTION_DIAL` so no `CALL_PHONE` permission is needed.

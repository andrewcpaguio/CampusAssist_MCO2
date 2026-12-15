# CampusAssist - MCO2 Code Walk-Through & Defense Guide

This guide is designed for the team defense and code walk-through of **CampusAssist**, an offline-first Android campus guide application built with Kotlin, Jetpack Compose, Material 3, Room, and StateFlow.

---

## Screen 1: Home Dashboard (`HomeScreen.kt`)
- **Files to open**: `app/src/main/java/com/example/campusassist/ui/screens/HomeScreen.kt` (`HomeScreen`), `app/src/main/java/com/example/campusassist/ui/HomeViewModel.kt` (`HomeViewModel`).
- **What the user sees and does**: The primary dashboard displaying offline readiness status, search shortcut, quick-action hub tiles, pinned offices, recent search history, audience persona spotlight, and frequently searched service filter chips.
- **UI track talking points**:
  - Stateless vs. stateful composables: Stateless sub-components receive data and emit callbacks upward (UDF).
  - State hoisting: Local search query hoisted in `rememberSaveable` to survive configuration rotation.
  - Material 3 components used: `LazyColumn`, `CampusCard`, `SegmentedButton`, `ModalBottomSheet`, and `AssistChip`.
  - Responsive design with edge-to-edge window insets.
- **Logic track talking points**:
  - State collection via `HomeViewModel` (backed by `SavedStateHandle` surviving process death) and `CampusViewModel`.
  - `stateIn` with `SharingStarted.WhileSubscribed(5_000)` keeps upstream flows active during short configuration changes.
  - Asynchronous data integrity validation runs at startup (`DataValidator`).
- **2 Demo steps & 1 Edge case**:
  - *Step 1*: Tap the "University Map" hub tile to navigate to the map tab.
  - *Step 2*: Tap a pinned office card to jump straight to the office detail view.
  - *Edge case*: If database integrity anomalies are detected at startup, a dismissible warning banner renders automatically.
- **Trace for Demo (Tap Pin -> UI Update)**:
  - User taps pinned office -> `HomeScreen` click listener -> `onOpenOffice(id)` callback -> `CampusNavHost` navigation action -> `OfficeDetailScreen` rendered.
- **3 Likely follow-up questions & short answers**:
  - *Why use SavedStateHandle in HomeViewModel?* To retain user selections (chip filter, persona) across process death.
  - *What happens on rotation?* `rememberSaveable` and `SavedStateHandle` preserve search query and filter state instantly.
  - *Why is the app 100% offline?* All content is bundled locally in `CampusData` and Room, requiring zero internet permissions.

---

## Screen 2: Search Screen (`SearchScreen.kt`)
- **Files to open**: `app/src/main/java/com/example/campusassist/ui/screens/SearchScreen.kt` (`SearchScreen`), `app/src/main/java/com/example/campusassist/ui/SearchViewModel.kt` (`SearchViewModel`).
- **What the user sees and does**: Users search the offline database across all or filtered scopes, view matching services, offices, forms, and hotlines, and access recent search history and related queries.
- **UI track talking points**:
  - Stateless vs. stateful separation with event callbacks.
  - Debounced input (250ms) prevents excessive recompositions and filtering churn while typing.
  - Material 3 components used: `LazyColumn`, `CampusSearchField`, `ChoiceChipRow`, `AssistChip`, and `AlertDialog`.
- **Logic track talking points**:
  - `SearchViewModel` manages query and scope state in `SavedStateHandle`.
  - `flowOn(Dispatchers.Default)` executes search filtering off the main thread.
  - Room repository observes recent searches reactively.
- **2 Demo steps & 1 Edge case**:
  - *Step 1*: Type "transcript" into the search field and observe matching services, offices, and forms.
  - *Step 2*: Tap a recent search suggestion to instantly rerun the query.
  - *Edge case*: Blank search or zero results displays an empty state with a "Clear Search" action.
- **Trace for Demo (Type Query -> Results)**:
  - User types query -> `SearchViewModel.onQueryChange()` -> `SavedStateHandle` -> `debounce(250L)` -> `searchCampus()` -> `SearchUiState` Flow -> UI recomposition.
- **3 Likely follow-up questions & short answers**:
  - *Why use debounce on search?* To throttle filtering calculations until the user stops typing.
  - *Where are recent searches stored?* In the Room database via `RecentSearchEntity`.
  - *Does search require internet?* No, it queries bundled `CampusData` entirely locally.

---

## Screen 3: Offices Directory (`OfficesScreen.kt`)
- **Files to open**: `app/src/main/java/com/example/campusassist/ui/screens/OfficesScreen.kt` (`OfficesScreen`), `app/src/main/java/com/example/campusassist/ui/screens/OfficeCard` (`OfficeCard`).
- **What the user sees and does**: Users browse, search, and filter campus offices and desks by department category, view operating hours, expand room locations by floor, bookmark offices, and open profile bottom sheets.
- **UI track talking points**:
  - Stateful screen hoisting query, category filter, and bottom sheet preview state in `rememberSaveable`.
  - Stateless `OfficeCard` rendering badge pills and expandable rooms.
  - Material 3 components used: `LazyColumn`, `ChoiceChipRow`, `CampusCard`, `AnimatedVisibility`, and `ModalBottomSheet`.
- **Logic track talking points**:
  - Derived state via `remember(query, category)` filtering `CampusData.offices`.
  - Room bookmark toggle callbacks updating persistence reactively.
- **2 Demo steps & 1 Edge case**:
  - *Step 1*: Tap the "Academic" category filter chip to filter offices.
  - *Step 2*: Tap the bookmark icon on an office card to save it as a quick pin.
  - *Edge case*: If no offices match the query/category filter, an empty state with a "Reset Filters" button appears.
- **Trace for Demo (Tap Bookmark -> Room -> UI)**:
  - User taps bookmark -> `OfficeCard` callback -> `onToggleBookmark()` -> `CampusViewModel.toggleBookmark()` -> Room DAO insert/delete -> Flow updates `pinnedOfficeIds` -> UI updates bookmark icon.
- **3 Likely follow-up questions & short answers**:
  - *How are bookmarks persisted?* In Room database using `PinnedOfficeEntity`.
  - *Why use remember for filtering?* To avoid recomputing filter logic on every recomposition unless query or category changes.
  - *What happens when you tap "Details"?* It opens a `ModalBottomSheet` displaying quick office info.

---

## Screen 4: Office Detail Screen (`OfficeDetailScreen.kt`)
- **Files to open**: `app/src/main/java/com/example/campusassist/ui/screens/OfficeDetailScreen.kt` (`OfficeDetailScreen`), `app/src/main/java/com/example/campusassist/util/Intents.kt` (`Intents.kt`).
- **What the user sees and does**: Users view complete office information including direct contacts, operating schedules with open/closed status, rooms by floor, handled services, wayfinding route steps, floor diagrams, and report-wrong-info email generation.
- **UI track talking points**:
  - Stateless/stateful components with hoisted expanded states and dialog toggles.
  - Material 3 components used: `LazyColumn`, `CampusCard`, `ScheduleCard`, `LandmarkCard`, `HandledServiceItem`, and `AlertDialog`.
- **Logic track talking points**:
  - Immutable static office lookup via `CampusData.office(officeId)`.
  - Safe implicit intents (`dialNumber`, `sendEmail`, `shareText`) with package manager activity resolution checks.
- **2 Demo steps & 1 Edge case**:
  - *Step 1*: Tap the "Call" button to launch the phone dialer with the prefilled extension.
  - *Step 2*: Tap "View Floor Diagram" to open the wayfinding dialog.
  - *Edge case*: If the office ID is invalid or missing, an empty state ("Office not found") is displayed.
- **Trace for Demo (Tap Call -> Dialer Intent)**:
  - User taps Call -> `OfficeDetailScreen` click listener -> `context.dialNumber()` -> Intent resolution check (`resolveActivity`) -> `ACTION_DIAL` intent launched.
- **3 Likely follow-up questions & short answers2**:
  - *Does calling require a telephony permission?* No, `ACTION_DIAL` passes the number to the dialer app without requiring runtime permissions.
  - *What is "Report wrong information"?* An email draft intent prefilled with a correction template.
  - *Why hide the report button if no email app exists?* `canResolveEmail()` checks package manager to prevent crashes.

---

## Screen 5: Services & Checklist Screen (`ServicesScreen.kt`)
- **Files to open**: `app/src/main/java/com/example/campusassist/ui/screens/ServicesScreen.kt` (`ServicesScreen`), `app/src/main/java/com/example/campusassist/ui/screens/SingleOfficeContent` (`SingleOfficeContent`).
- **What the user sees and does**: Users explore campus services, track document requirements with a live progress bar, check off items stored in Room database, and view multi-stop clearance routes.
- **UI track talking points**:
  - Stateful screen hoisting query, category filter, expanded service IDs, and auto-scroll target.
  - Material 3 components used: `LazyColumn`, `ChoiceChipRow`, `Checkbox`, `LinearProgressIndicator`, and `AlertDialog`.
- **Logic track talking points**:
  - Room Flow queries observing `checkedRequirements` set.
  - `LaunchedEffect(initialServiceId)` auto-scrolls the list to the selected service when opened from the dashboard.
- **2 Demo steps & 1 Edge case**:
  - *Step 1*: Tap a service category filter chip (e.g. "Registry").
  - *Step 2*: Tap a document requirement checkbox and observe the live progress bar update.
  - *Edge case*: When opened from dashboard with an invalid service ID, auto-scrolling is skipped safely.
- **Trace for Demo (Check Requirement -> Room -> Progress Bar)**:
  - User taps checkbox -> `onToggleRequirement()` -> `CampusViewModel.toggleRequirement()` -> Room DAO insert/delete -> Flow updates `checkedRequirements` -> UI progress bar updates.
- **3 Likely follow-up questions & short answers**:
  - *How are checklist items keyed in Room?* As `"serviceId#requirementId"`.
  - *What does the progress bar reflect?* The ratio of checked requirements to total requirements for that service.
  - *Why use LaunchedEffect for scrolling?* To trigger side-effect animations (`animateScrollToItem`) when navigation arguments change.

---

## Screen 6: University Map Screen (`UniversityMapScreen.kt`)
- **Files to open**: `app/src/main/java/com/example/campusassist/ui/screens/UniversityMapScreen.kt` (`UniversityMapScreen`), `app/src/main/java/com/example/campusassist/ui/MapViewModel.kt` (`MapViewModel`).
- **What the user sees and does**: Users search campus infrastructure, filter buildings by department category, tap building markers to view visual routing from Main Gate (Point A to Point B), and explore pinch-to-zoom interactive Canvas map navigation.
- **UI track talking points**:
  - Stateful screen hoisting selected building and search query via `rememberSaveable`.
  - Material 3 components used: `LazyColumn`, `ChoiceChipRow`, `ModalBottomSheet`, `Canvas` drawing, and transformable canvas gestures.
- **Logic track talking points**:
  - `MapViewModel` managing zoom scale (`zoomScale`), pan offset (`panOffset`), selected category, and target building code.
- **2 Demo steps & 1 Edge case**:
  - *Step 1*: Type "Library" or tap Building I in the list to open its route preview sheet.
  - *Step 2*: Pinch or drag inside the map canvas to zoom and pan the visual route.
  - *Edge case*: If detailed walking directions are absent for a building, the sheet displays a "Route Not Available" card.
- **Trace for Demo (Tap Building -> Route Sheet)**:
  - User taps building card -> `onSelectBuilding()` -> `MapViewModel.onSelectBuildingCode()` -> `ModalBottomSheet` renders `CustomRouteMapSheet` -> Canvas draws route path.
- **3 Likely follow-up questions & short answers**:
  - *How is the map rendered?* Custom Compose `Canvas` drawing roads, oval fields, and building nodes with transformable gestures.
  - *What ViewModel manages map state?* `MapViewModel`, holding zoom scale and pan offset.
  - *What does Point A and Point B represent?* Point A is the Main Gate and Point B is the destination building.

---

## Screen 7: Emergency & SOS Screen (`EmergencyScreen.kt`)
- **Files to open**: `app/src/main/java/com/example/campusassist/ui/screens/EmergencyScreen.kt` (`EmergencyScreen`), `app/src/main/java/com/example/campusassist/util/Intents.kt` (`Intents.kt`).
- **What the user sees and does**: Users access instant offline campus hotlines sorted by urgency, a one-tap SOS security call Floating Action Button, evacuation assembly points, collapsible safety tips, and step-by-step emergency action protocols.
- **UI track talking points**:
  - Stateful emergency screen hoisting expanded protocol state and safety tips collapse state.
  - Material 3 components used: `LazyColumn`, `ExtendedFloatingActionButton`, `CampusCard`, and `AnimatedVisibility`.
- **Logic track talking points**:
  - Immutable static `CampusData` hotlines and protocols sorted by urgency (`sortedByUrgency`).
  - One-touch dialing via `ACTION_DIAL` intent requiring zero runtime telephony permissions.
- **2 Demo steps & 1 Edge case**:
  - *Step 1*: Tap the "SOS Security" Floating Action Button for an immediate one-tap security call.
  - *Step 2*: Tap a protocol accordion to expand step-by-step emergency instructions.
  - *Edge case*: If emergency hotlines are unavailable in the local database, an empty state is shown.
- **Trace for Demo (Tap SOS FAB -> Dialer)**:
  - User taps SOS FAB -> `ExtendedFloatingActionButton` click listener -> finds security hotline number -> `context.dialNumber()` -> `ACTION_DIAL` intent launched.
- **3 Likely follow-up questions & short answers**:
  - *Does the SOS button need internet?* No, all hotlines are stored offline in `CampusData`.
  - *Why use ExtendedFloatingActionButton?* For high visibility during critical emergencies.
  - *Do call actions require permissions?* No, `ACTION_DIAL` hands off to the system phone dialer without needing `CALL_PHONE` permission.

---

## Screen 8: Settings & Privacy Screen (`SettingsScreen.kt`)
- **Files to open**: `app/src/main/java/com/example/campusassist/ui/screens/SettingsScreen.kt` (`SettingsScreen`), `app/src/main/java/com/example/campusassist/ui/SettingsViewModel.kt` (`SettingsViewModel`).
- **What the user sees and does**: Users view the privacy statement, manage offline data controls (clearing searches, pinned offices, checklist progress, or all data), and perform backup data export and import operations via Storage Access Framework.
- **UI track talking points**:
  - Stateful settings screen hoisting confirmation dialog states (`rememberSaveable`) and pending import JSON state.
  - Material 3 components used: `LazyColumn`, `Card`, `ListItem`, and `AlertDialog`.
- **Logic track talking points**:
  - ViewModel (`SettingsViewModel`) handling database clear operations and backup export/importing.
  - Storage Access Framework (`CreateDocument` and `OpenDocument`) file pickers.
- **2 Demo steps & 1 Edge case**:
  - *Step 1*: Tap "Export my data" to save a secure offline JSON backup using Storage Access Framework.
  - *Step 2*: Tap "Clear recent searches" and confirm in the alert dialog.
  - *Edge case*: If an imported backup file is corrupted, exceeds the 100 KB size limit, or contains unknown IDs, it is rejected safely with a snackbar message.
- **Trace for Demo (Tap Clear All -> Dialog -> Room)**:
  - User taps Clear All -> `SettingsScreen` dialog prompt -> user confirms -> `SettingsViewModel.clearAllData()` -> Room transaction delete -> SharedFlow emits success message -> Snackbar appears.
- **3 Likely follow-up questions & short answers**:
  - *Why use Storage Access Framework?* To let users export and import backup files securely without requesting broad storage permissions.
  - *What validation is applied to backups?* Max 100 KB size check, version check, and filtering against valid `CampusData` IDs.
  - *Does the app allow cloud backups?* No, `allowBackup="false"` and explicit extraction rules prevent cloud syncing.

---

## Screen 9: Staff Authentication & Editing (`StaffLoginScreen.kt`, `StaffEditScreen.kt`)
- **Files to open**: `app/src/main/java/com/example/campusassist/ui/screens/StaffLoginScreen.kt` (`StaffLoginScreen`), `app/src/main/java/com/example/campusassist/security/StaffAuth.kt` (`StaffAuth.kt`).
- **What the user sees and does**: Verified staff set up their initial 6-digit PIN or log in, handling PBKDF2 hashing, failed attempt lockout countdowns, and editing office operating hours or hotline numbers.
- **UI track talking points**:
  - Stateful screens hoisting PIN input text (`rememberSaveable`) and editing fields.
  - Material 3 components used: `Column`, `Card`, `OutlinedTextField`, and `Button`.
- **Logic track talking points**:
  - PBKDF2WithHmacSHA256 salted hashing (120,000+ iterations) and constant-time verification (`MessageDigest.isEqual`).
  - 5-minute lockout timer after 5 consecutive failed attempts.
- **2 Demo steps & 1 Edge case**:
  - *Step 1*: Enter the correct 6-digit staff PIN on the login screen.
  - *Step 2*: Open an office detail screen in staff mode, tap "Edit", update operating hours, and save.
  - *Edge case*: Entering 5 consecutive incorrect PINs triggers a 5-minute lockout, disabling login inputs.
- **Trace for Demo (Enter PIN -> PBKDF2 Verify -> Login)**:
  - User types PIN -> `StaffLoginScreen` button -> `StaffModeViewModel.login()` -> `StaffAuth.verifyPin()` (PBKDF2 hash comparison) -> session starts -> navigates to Dashboard.
- **3 Likely follow-up questions & short answers**:
  - *Are PINs stored in plain text?* Never. PBKDF2 hashes with random salts are stored in DataStore.
  - *What prevents brute-force attacks?* A 5-minute lockout enforced after 5 failed attempts.
  - *How long does a staff session last?* 2 minutes of inactivity in the background before auto-expiring.

---

## Screen 10: Audit Log Screen (`AuditLogScreen.kt`)
- **Files to open**: `app/src/main/java/com/example/campusassist/ui/screens/AuditLogScreen.kt` (`AuditLogScreen`), `app/src/main/java/com/example/campusassist/data/local/AuditLogEntity.kt` (`Entities.kt`).
- **What the user sees and does**: Verified staff view an immutable, tamper-evident record of all staff edits, logins, failures, and lockouts, with options to revert overrides back to default `CampusData`.
- **UI track talking points**:
  - Stateful screen collecting audit log reactive Flow from Room via `collectAsStateWithLifecycle`.
  - Material 3 components used: `LazyColumn`, `CampusCard`, and `OutlinedButton`.
- **Logic track talking points**:
  - Room Flow query observing `audit_log` table ordered by timestamp descending.
  - Revert action triggering override deletion and writing a revert audit log entry.
- **2 Demo steps & 1 Edge case**:
  - *Step 1*: Navigate to the Audit Log screen from the Staff Dashboard.
  - *Step 2*: Tap "Revert" on an office hours override card to restore default hours.
  - *Edge case*: When no audit log entries exist, an empty state ("No audit log entries recorded yet") is shown.
- **Trace for Demo (Tap Revert -> Room -> Audit Log)**:
  - User taps Revert -> `AuditLogScreen` callback -> `CampusViewModel.revertOfficeHours()` -> Room DAO delete override & insert audit log -> Flow updates `auditLogsFlow` -> UI updates list.
- **3 Likely follow-up questions & short answers**:
  - *What events are logged in the audit trail?* Staff logins, login failures, lockouts, hours edits, hotline edits, and reverts.
  - *Where is the audit log stored?* In Room database table `audit_log`.
  - *Can staff edit logs?* No, logs are insert-only and tamper-evident.

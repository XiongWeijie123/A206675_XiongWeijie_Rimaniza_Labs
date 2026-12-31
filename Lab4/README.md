# EcoTrack - Lab 4 (Navigation and ViewModel)

**Course:** TM2213 / TK2323 Mobile Application Programming, UKM FTSM
**Project / app name:** `A206675_Rimaniza_Lab4`
**Package:** `com.example.ecotrack` - same package as Lab 3, so this is an upgrade of that app.

---

## 1. What changed from Lab 3

Lab 3 was one screen (`MainActivity.kt`, about 760 lines) with all state hoisted inside
`EcoTrackApp()` and a bottom bar that only changed an `Int`.

Lab 4 keeps the design system **unchanged** and splits the app in two dimensions:

| | Lab 3 | Lab 4 |
| --- | --- | --- |
| Theme | `Color.kt` / `Type.kt` / `Shape.kt` / `Theme.kt` | **identical files, copied over untouched** |
| Top bar / bottom bar | `EcoTrackTopBar`, `EcoTrackBottomBar` | same look, bottom bar now navigates with `NavController` |
| Cards | `EcoCard`, `Eyebrow`, `cardContainer()` | moved to `ui/components/EcoComponents.kt`, reused by every screen |
| Screens | 1 | **5** (Home, Goals, Stats, Entry detail, Profile) |
| State | `remember` inside one composable | `EcoViewModel` + `StateFlow`, shared by all screens |

## 2. Lab 4 requirements and where they live

| Requirement | Where |
| --- | --- |
| Task 1: at least 3 distinct screens | 5 destinations in `navigation/EcoNavHost.kt` |
| Task 1: clear routes + NavController | `navigation/EcoDestinations.kt` (`home`, `goals`, `stats`, `entry/{entryId}`, `profile`) |
| Task 2: data class, at least 2 fields | `data/EcoEntry.kt` -> `id`, `activity`, `litres`, `note`, `dateLabel` |
| Task 2: ViewModel holds the object, feeds several screens | `viewmodel/EcoViewModel.kt` - one instance, read by Home, Goals, Stats, Detail, Profile |
| Task 3: keep the Lab 3 Material theme | `ui/theme/*` copied from Lab 3 (37 colour roles x light/dark, 15 type roles, 5 shapes) |
| Naming `NoMatrik_Nama_Instructor_LabXX` | folder, `rootProject.name`, `app_name`, APK label = `A206675_Rimaniza_Lab4` |

## 3. Routes and data flow

```
home --log action--> EcoViewModel --totalLitres--> goals
 |                        ^  |
 |                        |  +--entryById(id)--> entry/3  (detail)
 v                        |
stats --navigate("entry/3")+
```

* Route constants: `EcoDestinations.HOME / GOALS / STATS / PROFILE / ENTRY_DETAIL`.
* Detail pattern: `entry/{entryId}` with `navArgument("entryId") { type = NavType.IntType }`.
* Building the route: `navController.navigate(EcoDestinations.entryDetail(entry.id))` -> `"entry/3"`.
* Reading the argument: `backStackEntry.arguments?.getInt("entryId")`, then
  `viewModel.entryById(id)`. The route carries only an `Int`; the object stays in the ViewModel
  (single source of truth, no serialising, nothing to keep in sync).
* Tab switching uses `navigateToTopLevel()`: `popUpTo(startDestination) { saveState = true }`
  + `launchSingleTop` + `restoreState`, so each tab keeps its own state and the back stack
  never piles up duplicates.
* ViewModel lifetime: `viewModel()` is called once in `EcoTrackApp`, scoped to the Activity,
  so rotation recreates the Activity but not the data.

## 4. Files

```
app/src/main/java/com/example/ecotrack/
|-- MainActivity.kt                 # enableEdgeToEdge + EcoTrackTheme { EcoTrackApp() }
|-- EcoTrackApp.kt                  # Scaffold, themed top bar, bottom bar (routes), NavHost host
|-- data/EcoEntry.kt                # the data class
|-- data/EcoChallenge.kt            # three daily challenges, shared by Home and Goals
|-- viewmodel/EcoViewModel.kt       # StateFlows + logEntry / resetToday / entryById
|-- navigation/EcoDestinations.kt   # route constants + entryDetail(id)
|-- navigation/EcoNavHost.kt        # NavHost, navArgument, transitions, navigateToTopLevel()
`-- ui/
    |-- theme/{Color,Type,Shape,Theme}.kt   # copied from Lab 3, untouched
    |-- components/EcoComponents.kt         # EcoCard, Eyebrow, SectionHeader, buttons, cards
    `-- screens/{Home,Goals,Stats,EntryDetail,Profile}Screen.kt
```

## 5. Build / run

```powershell
.\gradlew.bat assembleDebug     # -> app\build\outputs\apk\debug\app-debug.apk
.\gradlew.bat installDebug      # install on the running emulator
```

Environment used: JDK 25 (`D:\Android Studio\jbr`), SDK `D:\AndroidSDK`
(platform android-37.0, build-tools 36.0.0), Gradle 9.6.0, AGP 9.4.1, Kotlin 2.2.10,
Compose BOM 2026.02.01, Navigation Compose 2.10.2. `local.properties` points at `D:\AndroidSDK`.

Screenshots (`Lab4\shots\`):

| File | Shows |
| --- | --- |
| `01_home.png` | Home, empty state |
| `02_greeting.png` | name stored in the ViewModel, greeting rendered |
| `03_filled.png` | 8 L typed, LOG ACTION enabled |
| `04_stats.png` | after logging: Stats already has the entry (ViewModel, not the Home screen) |
| `05_detail.png` | `entry/1` detail screen, route argument in the top bar |
| `06_goals.png` | Goals reading the same `totalLitres` |
| `07_profile.png` | Profile totals + badge |
| `08_landscape.png` | rotated: data survives (ViewModel) |
| `09_profile_reset.png` | RESET clears every screen at once |
| `10_home_progress.png` | 12 L / 20 L progress bar |
| `11_app_running_from_ide.png` | installed and launched from Android Studio |
| `partA_*.png` | Part A Cupcake app (5 screenshots) |

## 6. Demo script for the 60-90 s VSR

1. **Home** - type a name, **SAY HELLO** (stored in the ViewModel), pick *Save water*, enter `8`, **LOG ACTION**.
2. The app lands on **Stats** - the new card is already there: proof the entry went to the ViewModel.
3. Tap the card -> **Entry #1** screen: the top bar shows `ROUTE: entry/1`; the body says the id came from the route and the rest from `entryById(1)`.
4. **Goals** tab - progress reads `8 L / 20 L`.
5. Rotate the device - the numbers stay (ViewModel, not `remember`).
6. **Profile** - totals and badge; **RESET TODAY'S LOG** and the numbers drop on every screen at once.

## 7. Likely live Q&A

| Question | Answer |
| --- | --- |
| Where are the routes defined? | `EcoDestinations` - five `const val`s plus `entryDetail(id)` |
| How does the id reach the detail screen? | declared in `navArgument("entryId") { type = NavType.IntType }`, read from `backStackEntry.arguments`, then `entryById(id)` |
| Why not pass the whole object in the route? | routes are `String`s; you would serialise the object and end up with two copies of the truth |
| Where is the ViewModel created? | once in `EcoTrackApp` via `viewModel()`, Activity-scoped, so all destinations share it |
| Why does rotation not reset the data? | `ViewModel` survives configuration changes; `remember` would not |
| How is the theme still Lab 3? | the four theme files were copied over unchanged and `MainActivity` still wraps everything in `EcoTrackTheme { }` |
| Add a sixth screen live? | add a `const val` to `EcoDestinations`, a `composable(route)` block in `EcoNavHost`, and a `NavigationBarItem` if it is a tab |

## 8. Part A - Cupcake navigation practice

`C:\AndroidProjects\Cupcake_PartA_A206675` (package `com.example.cupcake`) is the
"Navigate between screens with Compose" codelab, built and verified on the emulator:

| Route | Screen | Writes to `OrderViewModel` |
| --- | --- | --- |
| `start` | quantity input | `quantity` |
| `flavor` | single-choice flavours | `flavor`, recalculates `price` |
| `pickup` | single-choice pickup slots | `date` |
| `summary` | order summary + **Send order to another app** | read-only |

* `CupcakeApp.kt` - one `NavHost`, `START_ROUTE` start destination, back arrow only on pushed screens.
* `OrderViewModel.kt` - `OrderUiState(quantity, flavor, date, price)` + `StateFlow`; `resetOrder()` + `popBackStack(START_ROUTE)` on cancel.
* `sendOrder()` - implicit `Intent(ACTION_SEND)` with `EXTRA_TEXT`, wrapped in `Intent.createChooser(...)`; the share sheet is what `partA_05_intent_chooser.png` shows.

Details: `Lab4\Lab4_PartA_Cupcake_Notes.docx`.

## 9. Submission checklist

| Item | Status |
| --- | --- |
| Part A codelab app | done, runs on emulator |
| Part B five screens + NavController + ViewModel + data class | done |
| Lab 3 theme kept | done |
| Naming `A206675_Rimaniza_Lab4` | done |
| Debug APK | `Lab4\EcoTrack-Lab4-debug.apk` |
| Screenshots | `Lab4\shots\` (11 + 5 Part A) |
| VSR script (60-90 s) | `Lab4\A206675_Rimaniza_Lab4_VSR_script.docx` |
| 60-90 s video recording | **you record it** (script + shot list are ready) |
| Upload to YouTube / Drive (Unlisted) | **you** |
| UKMFolio entry (Assignment Type: Lab 4, App Name: `EcoTrack - SDG 12`) | **you** |
| Live Q&A drill | 8 edits listed in the VSR docx, section 4 |

# EcoTrack — Lab 5: Room Integration (SDG 12)

**A206675_Rimaniza_Lab5**
TM2213 Mobile Application Programming · Individual work

EcoTrack is a water-saving tracker for SDG 12 (Responsible Consumption).
Lab 5 keeps the 7 screens from Project 1 and replaces the in-memory
`mutableStateOf` lists with a **Room database**, so every logged litre,
the user name and the daily goal now survive a full app restart.

---

## 1. What changed in Lab 5

| Before (Project 1) | After (Lab 5) |
|---|---|
| Entries lived in `EcoViewModel` memory only | Entries are rows in the Room table `entries` |
| Name + goal lived in `mutableStateOf` | One row in the Room table `profile` |
| Data lost on app restart | Data restored from `ecotrack.db` on every launch |
| Screens read `mutableStateOf` | Screens collect `StateFlow` from Room via `collectAsStateWithLifecycle()` |

The navigation and the UI are unchanged on purpose — the storage swap stays
inside the ViewModel / Repository layer (that is the point of MVVM).

## 2. Required architecture: Entity + DAO + Database + Repository + ViewModel

```
UI (screens)  ──collects──>  EcoViewModel  ──calls──>  EcoRepository
                                                          │        │
                                                   suspend│        │Flow
                                                          ▼        ▼
                                                    EcoEntryDao / ProfileDao   (interface, annotations)
                                                          │
                                                          ▼
                                                    EcoTrackDatabase  (Room singleton: ecotrack.db)
```

| Component | File | What it does |
|---|---|---|
| **Entity** | `data/local/EcoEntryEntity.kt` | `@Entity(tableName = "entries")`, `@PrimaryKey(autoGenerate = true)`; `toDomain()` maps the row to `EcoEntry` |
| **Entity** | `data/local/ProfileEntity.kt` | `@Entity(tableName = "profile")`, single row with fixed id `0` |
| **DAO** | `data/local/EcoEntryDao.kt` | `insert()` (suspend), `observeAll(): Flow<List<EcoEntryEntity>>`, `deleteById()`, `clear()`, `findById()` |
| **DAO** | `data/local/ProfileDao.kt` | `observe(): Flow<ProfileEntity?>`, `get()`, `upsert()` (`@Upsert`) |
| **Database** | `data/local/EcoTrackDatabase.kt` | `@Database(version = 1)`, singleton `getInstance(context)`, holds both DAOs |
| **Repository** | `repository/EcoRepository.kt` | Exposes `entries` and `profile` as Flows; hides SQL behind `addEntry`, `deleteEntry`, `updateName`, `updateDailyGoal`, `clearEntries` |
| **ViewModel** | `viewmodel/EcoViewModel.kt` | `AndroidViewModel`; `entries` / `profile` are `StateFlow` (`stateIn(viewModelScope, SharingStarted.Eagerly, …)`); writes run in `viewModelScope.launch { repository… }` |
| **Application** | `EcoTrackApplication.kt` | Creates the database + repository once (`by lazy`), registered in `AndroidManifest.xml` as `android:name=".EcoTrackApplication"` |

### Why `Flow`?

`observeAll()` returns a `Flow<List<EcoEntryEntity>>`. Room re-emits the whole
list every time a row is inserted or deleted — the screens never call
"refresh". `collectAsStateWithLifecycle()` turns that Flow into Compose state,
so the UI recomposes only while the screen is on screen.

### Why `suspend`?

Every insert/update/delete is a `suspend` function. Room executes it on its own
background executor, so the main thread never touches SQLite.

## 3. Build and run

```bash
./gradlew :app:assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Verified with:

* AGP 9.4.1, Kotlin 2.2.10, Compose BOM 2026.02.01
* Room 2.8.5, KSP 2.2.10-2.0.2 (`com.google.devtools.ksp`)
* `compileSdk`/`targetSdk` 37, `minSdk` 24
* `./gradlew :app:assembleDebug` → **BUILD SUCCESSFUL**

Notes:

* `gradle.properties` contains `android.disallowKotlinSourceSets=false` — under
  AGP 9's built-in Kotlin, KSP 2.2.10 adds its generated sources through
  `kotlin.sourceSets`; the flag lets that compile.
* `local.properties` contains a machine-specific `sdk.dir`; Android Studio
  rewrites it on another machine.

## 4. Demo: proving the data is really in Room

1. Run the app on the emulator (`Medium_Phone`).
2. **Log** → Save water, 12 L → `SAVE ENTRY`. History shows the entry.
3. **View → Tool Windows → App Inspection → Database Inspector** →
   expand `ecotrack.db` → `entries` → you see the row `(id=1, activity="Save water", litres=12, …)`.
   Double-click `entries` or run `SELECT * FROM entries ORDER BY id;`.
4. **Force stop the app** (or swipe it away) and reopen it.
5. Home still shows `12 / 20 L` and History still lists the entry — it was read
   back from SQLite, not from memory.
6. Same for `profile`: change the name on Profile / the goal on Goals, restart,
   and the rows in `profile` are still there.

> Emulator tip: if the Database Inspector shows no process, start the app,
> select `com.example.ecotrack` in the process dropdown, then reopen Inspector.

## 5. File map

```
app/src/main/java/com/example/ecotrack/
├── EcoTrackApplication.kt          database + repository singletons
├── EcoTrackApp.kt                  Scaffold: top bar, 5 tabs, NavHost
├── MainActivity.kt
├── data/
│   ├── EcoEntry.kt                 domain model used by screens
│   ├── EcoChallenge.kt             three suggested activities
│   ├── LogDraft.kt                 form draft + validation rule
│   ├── ActivityTotal.kt            derived row for the breakdown bars
│   ├── ProfileSettings.kt          name + daily goal defaults
│   └── local/
│       ├── EcoEntryEntity.kt       Room @Entity (entries)
│       ├── ProfileEntity.kt        Room @Entity (profile)
│       ├── EcoEntryDao.kt          Room @Dao
│       ├── ProfileDao.kt           Room @Dao
│       └── EcoTrackDatabase.kt     Room @Database singleton
├── repository/
│   └── EcoRepository.kt            Connect ViewModel <-> DAO
├── navigation/
│   ├── EcoDestinations.kt
│   └── EcoNavHost.kt
├── ui/
│   ├── components/EcoComponents.kt
│   ├── screens/  Home / LogEntry / Entries / EntryDetail / Stats / Goals / Profile
│   └── theme/
└── viewmodel/
    └── EcoViewModel.kt             StateFlow from Room + intent functions
```

## 6. Ten questions the marker can ask

1. **What is a Room Entity?** A class annotated `@Entity` that Room maps to a
   table; `EcoEntryEntity` → table `entries`.
2. **What is a DAO?** An interface whose annotated methods are implemented by
   Room at compile time; the only code that writes SQL.
3. **Where is the database created?** `EcoTrackDatabase.getInstance()`,
   singleton, file `ecotrack.db`.
4. **Why a Repository?** ViewModel talks only to the repository; the repository
   maps entities to domain models and hides Room, so the ViewModel/screens
   don't change if storage changes.
5. **Why Flow instead of a list?** Room re-emits automatically on every
   insert/delete; the UI observes instead of polling.
6. **Why `suspend` on DAO methods?** So SQLite runs off the main thread.
7. **Why `autoGenerate = true`?** SQLite assigns the id on insert;
   `entryDetail(entryId)` routes keep working across restarts.
8. **Why does the data survive restart?** It is in SQLite (`ecotrack.db`), and
   `ViewModel`/`StateFlow` just read it back.
9. **What happens if the schema changes?** `version` must increase; a migration
   (or, for a demo, destructive migration) is required. Lab 5 keeps `version = 1`.
10. **Is `profile` really Room, not SharedPreferences?** Yes — table `profile`,
    one row `id = 0`, `@Upsert` on save.

## 7. Typical live Q&A edits

* "Show me the SQL": open `EcoEntryDao.kt`, point at `@Query("SELECT * FROM entries ORDER BY id ASC")`.
* "Newest first": change `ORDER BY id ASC` → `ORDER BY id DESC`; rebuild.
* "Count the entries": add `@Query("SELECT COUNT(*) FROM entries") suspend fun count(): Int`.
* "What if I delete everything": `clear()` / `deleteById()` in the DAO; the Flow
  re-emits the empty list and every screen shows `0 L`.

## 8. AI assistance

Code scaffolding and explanations were produced with AI assistance during
development; the student can explain and modify every part (Room components,
repository, ViewModel flows, navigation) live in the lab session.

# StudySprint v3.0 — Technical Audit (Phase 1)

Snapshot audited: `main` at Assignment 4 state (v3.0, versionCode 3):
23 Java files (~3,050 LOC) in one flat package, 13 Activities, 1 Fragment,
21 layouts, 6 menus, SQLite DB version 1. This document records the
architecture as found, before any 4.0 changes.

## 1. Architecture as-is

Single module (`:app`), single package `com.example.studysprint`.
"Activity-as-controller": no MVVM/MVP/repository/DI, no ViewModel/Room.

| Concern | Where it lives |
|---|---|
| UI + business logic + validation + navigation | 13 Activities + `TaskListFragment` (findViewById, anonymous listeners, no ViewBinding) |
| Tasks/notes persistence | `StudySprintDbHelper` (243 LOC) — raw `SQLiteOpenHelper` doubling as DAO |
| Auth/session/profile | `UserManager` (120 LOC) — all-static, SharedPreferences-backed |
| Network | `ApiClient` (122 LOC) — static `HttpURLConnection`, executor + main-thread callbacks; only caller `CloudSyncActivity` |
| Avatars | `AvatarHelper` (116 LOC) — presets + downsampled file uploads |
| Adapters | `TaskAdapter` (RecyclerView), `NoteAdapter` (BaseAdapter/GridView), `TaskPagerAdapter` (ViewPager2), framework `ArrayAdapter`s |

Every screen re-implements toolbar setup and back handling (no base
Activity). Feedback is Toast-only; there is no logging.

## 2. Data model

SQLite `studysprint.db`, **DB_VERSION 1**. Singleton helper (application
context), never closed.

| Table | Columns |
|---|---|
| `tasks` | `_id` PK, `title`, `subject`, `priority`, `status`, `due_date` (all TEXT NOT NULL) |
| `notes` | `_id` PK, `title`, `subject`, `content` (all TEXT NOT NULL) |

No foreign keys, indexes, UNIQUE or CHECK constraints. `status`
(todo/doing/done), `priority` (High/Medium/Low — English display strings
stored as data) and `due_date` (free text) are unconstrained.
Seeded on create: 10 tasks + 6 notes (Dec 2026 sample data), not tied to
any user.

**`onUpgrade` is destructive**: it drops `tasks`/`notes` and re-seeds.
Bumping the DB version without replacing this would erase all user data.
There is no `onDowngrade` (downgrade crashes).

SharedPreferences: `StudySprintPrefs` (session + per-user
`user_<email>_name/_password/_avatar`) and `cloud_sync_prefs`
(`last_sync_at`).

**Scoping fact:** accounts are per-email in prefs, but `tasks`/`notes`
have no user column — every account on the device shares one dataset.

## 3. Navigation

`SplashActivity` (only exported/launcher) → after 2 s, `MainActivity` if
logged in else `LoginActivity`. That splash check is the only auth gate.
Auth flow: Login ↔ Register, Forgot → Reset → Login. Dashboard
(`MainActivity`) has a navigation drawer + 8 module cards duplicating the
same 7 destinations (Tasks, Notes, Analytics, Resources, Profile, Cloud
Sync, Browser); the Sprint Timer card is a Toast stub. All navigation is
explicit Intents; the only extra in the app is the reset-password email.

## 4. Per-screen summary

| Class | LOC | Purpose | Data |
|---|---|---|---|
| SplashActivity | 32 | Splash + auth routing | UserManager |
| Login/Register/Forgot/Reset | 71–99 | Auth screens with validation | UserManager |
| MainActivity | 361 | Dashboard, drawer, cards, search/sort/about dialogs, logout | UserManager, AvatarHelper, DbHelper |
| ProfileActivity | 224 | Avatar picker/upload, change password, logout | UserManager, AvatarHelper |
| TasksActivity + TaskListFragment | 211 + 276 | 3 status tabs, add/edit dialog, popup/context menus | DbHelper |
| NotesActivity | 95 | GridView notes, details, long-press delete | DbHelper |
| ResourcesActivity | 84 | Static string-array list, Toast-only actions | R.array |
| AnalyticsActivity | 79 | Status counts, completion % | DbHelper |
| CloudSyncActivity | 275 | JSONPlaceholder GET/POST/PUT/DELETE demo + log | ApiClient, DbHelper, prefs |
| BrowserActivity | 149 | WebView mini-browser, bundled site home | Assets |

## 5. Strengths

- Activities never write SQL or open sockets directly; data/auth/network/
  avatar concerns are separated into helper classes.
- All SQL is parameterized; cursors closed on every path; priority
  ordering done in SQL.
- `ApiClient` runs network off the main thread with timeouts and
  main-thread callbacks — the pattern 4.0 repositories follow.
- Consistent form validation; 170 externalized strings; DayNight theme
  with night colors; RTL support; content descriptions on images;
  empty states on list screens.
- Manifest hygiene: only `INTERNET` permission, non-launcher activities
  `exported=false`. Version catalog used for dependencies.
- Avatar uploads are downsampled instead of decoded full-size.

## 6. Risks / tech debt

### Security (highest severity)
- **Plaintext passwords** in SharedPreferences, compared with
  `String.equals`; a hardcoded default admin account is seeded by
  `ensureDefaultAdmin()` on nearly every `UserManager` call and can never
  be deleted.
- **Forgot-password is an account-takeover hole**: knowing an email is
  enough to reset its password (no token/OTP/old-password proof), and it
  enumerates registered emails.
- `allowBackup=true` with empty backup/data-extraction rules → prefs
  (including passwords) are backup-eligible.
- `getLoggedInUserEmail()` defaults to the admin email when logged out —
  future code trusting it would act as admin.
- `BrowserActivity`: JavaScript + DOM storage on, arbitrary/`file:///`
  URLs allowed, no SSL/error handling (an error string exists, unused).

### Threading
- **All DB access is on the UI thread** (search, task/note lists,
  analytics, cloud-import inserts). Fine at seed scale; jank/ANR risk as
  data grows. Avatar decode/crop also happens on the main thread.
- `ApiClient` has no cancellation; callbacks capture the Activity, so
  rotating/leaving mid-request leaks it and updates a dead view hierarchy.

### Structure / duplication
- `MainActivity` (361 LOC) and `activity_dashboard.xml` (497 lines, 8
  hand-duplicated cards) are god objects; toolbar boilerplate is copied
  into 7 activities.
- Dead/stub code: `insertNote` (notes have no add UI), Sprint Timer card,
  Resources actions, unused strings; `web/` duplicates
  `assets/web/` byte-for-byte (drift risk).

### Concrete bugs
- Dashboard search dialog creates a `TextView`, not an `EditText` —
  search cannot be typed into.
- "Sort by priority" does not sort; it lists tasks in id order.
- Drawer header identity is set only in `onCreate` (stale after profile
  edits). Splash `Handler` is never removed (rotation can double-launch).
- `TasksActivity` retains destroyed fragments after rotation; cloud GET
  import is not idempotent (duplicates on every pull, no transaction).
- No `onSaveInstanceState`/ViewModel anywhere: rotation loses dialogs,
  the cloud log and the browser page. Deprecated `onBackPressed`.

### Error handling, i18n, a11y
- DB exceptions crash; failed inserts/updates still Toast success.
- Mostly externalized strings, with hardcoded leaks; no locale folders,
  no plurals, `toLowerCase()` without `Locale`, priority/status persisted
  as English words (localizing UI arrays would corrupt DB matching).
- No `dimens`/`styles`; hundreds of dp/sp literals; some hardcoded hex
  that will not adapt to night mode.

### Toolchain / tests
- compile/target SDK 37, minSdk 24, Java 11, AGP 9.5.3, Gradle 9.6.
  Version catalog carries unused Compose/Kotlin leftovers; test sources
  are Kotlin with no Kotlin plugin declared.
- **Tests are template-only** (2+2=4, package name). No coverage of DB,
  auth, network, navigation or migrations.

## 7. Target architecture for 4.0

Evolve incrementally; do not rewrite working screens.

```
UI layer        Activities / Fragments / Adapters (XML layouts)
                    │  observes results via callbacks
Repository      data/repository/*Repository — background executor,
layer           main-thread callbacks, transactions, validation
                    │
Data layer      StudySprintDbHelper (SQLite, additive migrations)
                ApiClient / future backend client
                SharedPreferences (session only)
Models          data/model/* — plain Java, pure-logic classes unit-tested
```

Rules for new code:

1. Activities never touch SQLite or sockets directly; repositories own
   threading (single-thread executor per repository, main-thread
   callbacks — the `ApiClient` pattern) and error translation.
2. **Additive migrations only**, version-gated (`if (oldVersion < N)`),
   shared `create…Tables(db)` helpers called from both `onCreate` and
   `onUpgrade`, foreign keys on, indexes + UNIQUE/CHECK constraints on
   new tables. Existing tables/data are never dropped.
3. Per-user data is keyed by the logged-in email (the only stable user
   key the app has), with the admin-default trap documented wherever it
   is read.
4. Pure logic (validation, catalogue data, calculators, quiz scoring,
   spaced repetition) lives in Android-free classes with JVM unit tests.
5. No backend until accounts/sync genuinely need one; repositories are
   the seam where it will slot in. No API keys in the APK.
6. Design system (4.0): rounded cards/buttons, soft pastel accents with
   a real dark theme, friendly type hierarchy, short smooth transitions
   and micro-interactions, accessible contrast in both themes.

Phase 2 applies this first: academic profiles + subject catalogue behind
`AcademicRepository`, DB v2 additive migration, dashboard/drawer entry
points, unit tests. See `docs/ROADMAP_4.0.md` for phases 3–10.

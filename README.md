<p align="center">
  <img src="docs/assets/studysprint-logo.svg" alt="StudySprint Page-S logo — two turning pages forming an S" width="180" />
</p>

<h1 align="center">StudySprint</h1>
<p align="center"><strong>Turn the page. Sprint ahead.</strong></p>

**StudySprint** is a modern Android application designed to help students organize their academic life, track study sessions, manage tasks, and optimize learning productivity.

---

## StudySprint 4.0 - Academic Platform for CS & BBA (Complete)

StudySprint is being upgraded from the v3.0 assignment build into an academic
learning platform for **Computer Science** and **BBA** students, in phases
(see `docs/ROADMAP_4.0.md`). App version is now **4.0** (`versionCode 4`).
All Assignment 2-4 screens remain fully functional and existing data is
preserved.

### Phase 1 - Audit
`docs/AUDIT_v3.md` documents the v3.0 architecture, data model, navigation,
strengths, risks/tech debt, and the target layered architecture
(UI -> repository -> data) that 4.0 features follow.

### Phase 2 - Academic Profile, Degree/Semester/Subject System
- **Academic profile onboarding** (`AcademicProfileActivity`): choose degree
  (**Computer Science** or **BBA** only), university (free text with
  suggestions), current semester (1-8), academic year and study goals.
- **Subject selection**: tick your subjects from a built-in curriculum
  catalogue covering **CS semesters 1-8 and BBA semesters 1-8** (standard
  HEC-style subject names). The catalogue is an editable template: deselect
  subjects your university does not offer and **add custom subjects** (with
  optional course codes) where it differs. Duplicate subjects are rejected
  with a clear message; custom subjects can be removed.
- **Change anytime**: degree/semester can be changed later from the dashboard
  card or the navigation drawer; selections for other semesters are kept.
- **Non-blocking for existing users**: a dismissible dashboard card prompts
  setup; all v3.0 features keep working without a profile.
- **Database**: SQLite schema bumped to **version 2** with an additive
  migration (`academic_profiles`, `subjects`, `profile_subjects` tables,
  indexes, foreign keys). Existing tasks, notes and accounts are untouched.
- **Architecture**: new code follows UI -> `AcademicRepository` -> SQLite,
  with background execution and main-thread callbacks (same pattern as
  `ApiClient`). Models and validation are pure Java and unit-tested
  (`CurriculumCatalogueTest`, `AcademicValidatorTest`).

### How to use
1. Log in and tap **Set up your academic profile** on the dashboard
   (or **Academic Profile** in the navigation drawer).
2. Pick CS or BBA, enter your university, semester and academic year.
3. Tick this semester's subjects, add any custom subjects, and save.
4. The dashboard card then shows your degree/semester; tap it to edit.

---

### Phases 3-5 - Academic Library, Teachers, Video Learning, Free Courses
- **Learn hub** with Academic Library (degree -> semester -> subject ->
  verified resources), Teacher Directory, a dedicated **Gate Smashers**
  section, Video Learning, Free Courses, Bookmarks and Recently Watched.
- The starter catalogue contains **81 verified resources** (43 CS, 36 BBA,
  2 for both) and **22 teacher/channel entries**, all checked on
  **2027-01-01**. It includes 23 playlists, 18 channels, 29 courses and
  11 websites; the dedicated Gate Smashers section has 22 entries,
  including 19 subject playlists. Provider, type, difficulty, language,
  specific free/paid-certificate label and last-verified date are stored in
  the DB. No fabricated links; broken links can be reported in-app. See
  `docs/RESOURCE_VERIFICATION.md`.
- Videos play through the **official YouTube IFrame embed** (fullscreen,
  external YouTube fallback, watch history, bookmarks). No API keys in the
  APK, no scraping, no offline/background playback promises.
- Course progress tracking (Not started / In progress / Completed) is kept
  locally and never pretends to know provider-side completion.

### Phase 6 - Student Toolkit + Exam Preparation
- Calculators (GPA, CGPA, attendance + target planner, percentage, unit
  converter, financial ratios, break-even, margin/markup, simple+compound
  interest, PV/FV, business statistics, marketing KPIs) — validated inputs,
  unit-tested maths.
- Templates/planners: SWOT, Business Model Canvas, citation generator,
  assignment/presentation planners, exam countdown, timetable generator,
  code snippets, project ideas, programming roadmaps, DSA checklist.
- **Exam Preparation**: subject-wise MCQ practice, mixed quizzes, timed
  mock exams, explanations, score history, weak-topic reports, question
  bookmarks, and add-your-own questions. Built-in bank: 40 original
  CS/BBA questions with explanations (not copied exam papers).

### Phase 7 - Flashcards & Smart Revision
- Flashcard decks with flip animation, Hard/Good/Easy grading and a
  transparent SM-2-style spaced-repetition schedule (ordinary scheduling
  logic, no fake AI claims), daily due queue and mastery percentages.
- Daily streaks from real activity (quizzes, reviews, Pomodoro, courses).

### Phase 8 - Career Development Center
- 23 career roadmaps (12 CS + 11 BBA): skills, courses, projects,
  portfolio, interview prep, tools, milestones.
- Internship/job application tracker, CV builder (copy/share, academic
  profile auto-filled), LinkedIn/portfolio/interview checklists.
- No employment promises and no fabricated job listings.

### Phase 9 - Connected Ecosystem + Global Search
- Subject pages connect to tasks, notes, flashcards and quizzes; notes can
  now be created in-app; the Sprint Timer is a real Pomodoro timer.
- **Global search** across subjects, resources, teachers, courses,
  flashcards, questions and career roadmaps.

### Phase 10 - QA, Security, Design
- Page-S brand design system (see `docs/BRAND.md`): ink, paper, coral and
  lemon — no green — rounded cards/buttons, deep-ink dark theme, smooth
  activity transitions, staggered list animations, card press
  micro-interactions, flip animation.
- Passwords are now stored as **salted SHA-256 hashes** (legacy plaintext
  upgraded on login); credential prefs are excluded from backup/transfer.
- Database is at **version 3** with additive migrations only — v3.0 tasks,
  notes and accounts survive upgrading.
- 31 JVM unit tests cover the curriculum and resource catalogues,
  validation, calculators, spaced repetition, quiz scoring and
  question-bank integrity.

### Known limitations (honest)
- No backend yet: accounts are local to the device, so there is no
  cross-device sync and password reset cannot verify identity by email.
  The repository layer is the seam where a backend will slot in.
- Resource catalogue is intentionally a verified starter set, not an
  exhaustive library. Links and course runs can change after verification;
  broken-link reports are stored locally, and a future content service is
  the right place for refreshes without an APK update.
- YouTube search inside the app searches the verified catalogue; full
  YouTube API search needs a server-side key and is not faked.
- There is no dedicated past-paper upload library, calendar/reminder system,
  accent picker or separate theme selector yet. Dark mode follows the
  system DayNight setting, and streaks/activity tracking are implemented.
- Local authentication is improved but not equivalent to backend auth: the
  seeded local admin account and tokenless forgot-password flow remain
  known limitations, and legacy tasks/notes are still shared across local
  accounts on the same device.

---

## Assignment 4 - Web Services, Cloud Sync and WebView

This release adds public REST API integration, cloud synchronisation with offline last-sync persistence, and a WebView mini browser that embeds the bundled StudySprint website. App version is bumped to **3.0** (`versionCode 3`). All Assignment 3 screens remain fully functional.

### Newly Implemented Features

#### 1. Web Services (JSONPlaceholder REST API)
- **`ApiClient`** - lightweight `HttpURLConnection` client with `GET` / `POST` / `PUT` / `DELETE` helpers, JSON request/response handling, and a `Callback` interface. Network calls run on an `ExecutorService` and results are delivered on the main thread via `Handler(Looper.getMainLooper())`.
- **`INTERNET` permission** declared in `AndroidManifest.xml`.
- Public endpoint: `https://jsonplaceholder.typicode.com`.

#### 2. Cloud Sync screen (`CloudSyncActivity`)
- **GET** - pulls `/todos?_limit=5` from the cloud and imports them into the local SQLite `tasks` table via `StudySprintDbHelper.insertTask`.
- **POST** - pushes a sample task to `/todos` (returns `201 Created`).
- **PUT** - updates `/todos/1` (returns `200 OK`).
- **DELETE** - deletes `/todos/5` (returns `200 OK`).
- Request log shows method, path, HTTP status and imported titles.
- **Last successful sync** timestamp is saved in `SharedPreferences` (`cloud_sync_prefs` / `last_sync_at`) so it survives app restarts.

#### 3. WebView Mini Browser (`BrowserActivity`)
- URL bar + **GO** button for arbitrary URLs (requires `INTERNET`).
- **STUDYSPRINT SITE** button loads the bundled site from `app/src/main/assets/web/` (`index.html`, `styles.css`, `app.js`, `sw.js`, `manifest.webmanifest`, `icon.svg`).
- Back button walks the WebView history before leaving the screen.

#### 4. Dashboard and Navigation wiring
- New dashboard cards: **Cloud Sync** and **Web Browser**.
- New drawer entries: **Cloud Sync** and **Web Browser**.
- New vector icons: `ic_cloud.xml`, `ic_web.xml`.
- About message and version bumped to **StudySprint v3.0**.

### Postman API Testing Evidence

| Method | Endpoint | Status | Screenshot |
|---|---|---|---|
| GET | `/todos/1` | 200 OK (631 ms) | `Submission/screenshots/a4_postman_get.png` |
| POST | `/todos` | 201 Created (1.09 s) | `Submission/screenshots/a4_postman_post.png` |
| PUT | `/todos/1` | 200 OK (1.38 s) | `Submission/screenshots/a4_postman_put.png` |
| DELETE | `/todos/5` | 200 OK (853 ms) | `Submission/screenshots/a4_postman_delete.png` |

### Device Screenshots

| Screen | File |
|---|---|
| Dashboard with Cloud Sync + Web Browser cards | `Submission/screenshots/a4_dashboard.png` |
| Cloud Sync (GET imported 5 tasks, last-sync saved) | `Submission/screenshots/a4_cloud_sync.png` |
| Web Browser loading bundled StudySprint site | `Submission/screenshots/a4_browser.png` |

### Navigation Flow (Assignment 4 additions)

```
MainActivity (Dashboard + Drawer)
   |-- card / drawer --> CloudSyncActivity  (GET | POST | PUT | DELETE + SharedPreferences)
   |-- card / drawer --> BrowserActivity    (URL bar + GO | STUDYSPRINT SITE -> assets/web)
   |-- all Assignment 3 modules unchanged
```

---

## Assignment 3 - Adapters, Data Integration, Menus and Navigation

This release extends Assignment 2 with data display, a real data source, three menu types, and two navigation mechanisms. All Assignment 2 screens (auth, dashboard, profile) remain fully functional.

### Newly Implemented Features

#### 1. Adapters (data display)
- **`TaskAdapter` (custom, RecyclerView)** - binds task rows from SQLite onto the Task Planner lists; shows priority chips (High/Medium/Low), subject, due date, and strike-through for completed tasks.
- **`NoteAdapter` (custom, BaseAdapter)** - binds note rows onto the 2-column Study Notes **GridView**.
- **`ArrayAdapter` (default framework adapter)** - populates the Resource Hub **ListView** from an internal string-array (`res/values/strings.xml` -> `resource_items`).

#### 2. Data Source Integration (internal - SQLite)
- **`StudySprintDbHelper` (`SQLiteOpenHelper`)** creates `studysprint.db` with two tables:
  - `tasks` (`_id`, `title`, `subject`, `priority`, `status`, `due_date`) - seeded with 10 sample tasks across To Do / In Progress / Done.
  - `notes` (`_id`, `title`, `subject`, `content`) - seeded with 6 revision notes.
- Full CRUD: insert, update (fields + status), delete, status-filtered queries (ordered by priority), and aggregate counts (`getTaskCounts()`, `getNoteCount()`).
- Consumers: Task Planner tabs, Study Notes grid, Analytics statistics, and the dashboard Search action.

#### 3. Menus
- **Options menu** (dashboard toolbar): Search (live SQLite query over tasks + notes), Refresh, Sort by priority, About (app/student info).
- **Context menu** (long-press a task): Edit task, Mark as done / Move back to To Do, Delete task.
- **Popup menu** (tap a task): View details, Move to next stage, Edit task, Delete task.
- **Popup menu** (tap a resource): Open resource, Bookmark resource, Share resource.

#### 4. Navigation
- **Tab navigation:** Task Planner uses `TabLayout` + `ViewPager2` with three tabs - **To Do / In Progress / Done** - each backed by a `TaskListFragment` (status argument) sharing one adapter class.
- **Navigation drawer:** `DrawerLayout` + `NavigationView` on the dashboard with an avatar header (name, email, tagline) and menu entries: Dashboard, Task Planner, Study Notes, Resource Hub, Analytics, Profile, Log Out. Module cards open the same modules.

### New Screens
| Screen | Activity | UI component | Data |
|---|---|---|---|
| Task Planner | `TasksActivity` | Tabs + RecyclerView + FAB + add/edit dialog | SQLite `tasks` |
| Study Notes | `NotesActivity` | GridView (2 columns) | SQLite `notes` |
| Resource Hub | `ResourcesActivity` | ListView | Internal string-array |
| Analytics | `AnalyticsActivity` | Stat cards + progress bar | SQLite aggregates |

### Navigation Flow (Assignment 3 additions)

```
MainActivity (Dashboard + Drawer + Options Menu)
   |-- drawer / cards --> TasksActivity   (Tabs: To Do | In Progress | Done)
   |                          |-- tap item --> Popup Menu (details / move / edit / delete)
   |                          |-- long press --> Context Menu (edit / mark done / delete)
   |                          |-- FAB (+) --> Add / Edit Task dialog --> SQLite
   |-- drawer / cards --> NotesActivity   (GridView, tap = details dialog)
   |-- drawer / cards --> ResourcesActivity (ListView + ArrayAdapter, tap = popup menu)
   |-- drawer / cards --> AnalyticsActivity (live SQLite counts)
   |-- drawer / cards --> ProfileActivity  (unchanged from Assignment 2)
   |-- options menu --> Search (SQLite query) | Refresh | Sort | About
```

---

## Assignment 2 - Android Application with Common Screens

This project was developed for **Assignment 2 (Android Application Development - Java + XML)**. It implements all required screens, mandatory technical requirements, and submission deliverables.

### Required Screens

1. **Splash Screen (`SplashActivity`)**
   - Displays the app logo, name, and tagline.
   - Automatically navigates to **Login** (or **Dashboard** if a session is active).

2. **Login Screen (`LoginActivity`)**
   - Accepts email/username and password.
   - Validation for empty fields and valid email formats.
   - Local authentication using `SharedPreferences`.
   - Links to **Registration** and **Forgot Password** screens.

3. **Registration Screen (`RegisterActivity`)**
   - Captures Full Name, Email, Password, and Confirm Password.
   - Validates email format, password minimum length (6+ chars), and password matching.
   - Saves the user profile locally and redirects to Login.

4. **Forgot Password Screen (`ForgotPasswordActivity`)**
   - Accepts an email and validates its format.
   - Simulated recovery: verifies the account exists locally, then navigates to **Reset Password** with the email passed via an Intent extra.

5. **Reset Password Screen (`ResetPasswordActivity`)**
   - Accepts a new password and confirmation.
   - Validates length and matching, updates stored credentials, and redirects to Login.

6. **Home / Dashboard (`MainActivity`)**
   - Personalized welcome header with the logged-in student's name.
   - 2-column **GridLayout** of module cards, each with an icon and text:
     - Sprint Timer (Pomodoro timer)
     - Task Planner (Assignment management)
     - Study Notes (Quick revision notes)
     - Analytics (Study streak and progress)
     - Resource Hub (Course books and materials)
     - Profile and Settings
   - Quick header action for Profile access.

7. **Profile Screen (`ProfileActivity`)**
   - Displays user avatar, full name, email, and member status.
   - Confirmation dialog before logout (`AlertDialog`).
   - Clears the session on logout and returns to Login.

### Mandatory Technical Requirements

- **Default and alternative resources:** `res/values/strings.xml`, `res/values/colors.xml`, and night-mode overrides in `res/values-night/colors.xml` and `res/values-night/themes.xml`.
- **Layouts demonstrated:**
  - `LinearLayout` - Splash, Forgot Password, Reset Password, Profile, dialogs
  - `GridLayout` - Dashboard module cards (`androidx.gridlayout.widget.GridLayout`)
  - `ConstraintLayout` - Login, Register, Dashboard structure
- **Input controls:** `textEmailAddress`, `textPassword`, and `textPersonName` input types with `TextInputLayout` fields.
- **Button clicks and validation:** every button/link has a click handler; email format, password length, password matching, and duplicate-email checks are implemented.
- **Explicit Intents:** all navigation between Activities uses explicit `Intent`s (with task flags where needed).
- **Consistent interface:** Material Day/Night theme, shared color palette, rounded cards and buttons, consistent spacing and typography.
- **Simulated authentication:** no backend; credentials and password recovery are handled locally in `SharedPreferences`.

### Navigation Flow

```
SplashActivity
   |  (2 seconds)
   v
LoginActivity -----> RegisterActivity ----> (back to Login)
   |
   +-----> ForgotPasswordActivity --(email via Intent extra)----> ResetPasswordActivity
   |                                                                          |
   +--------------------------------------------------------------------------+
   |  (valid credentials)                                                     |
   v                                                                          |
MainActivity (Dashboard)                                                     |
   |                                                                         |
   +-----> ProfileActivity --(Logout, clears session)----> LoginActivity <----+
```

- Splash -> Login (or Dashboard if already logged in)
- Login -> Register / Forgot Password / Dashboard
- Forgot Password -> Reset Password -> Login
- Dashboard -> Profile -> Logout -> Login

### How to Run

1. Open the project in **Android Studio**.
2. Sync the project with Gradle files (`File -> Sync Project with Gradle Files`).
3. Select an Android Virtual Device (Emulator) or physical Android device (API 24+).
4. Click **Run** (`Shift + F10`) to build and launch **StudySprint**.

### Web Preview (optional)

The web/PWA version (`web/`, mirrored byte-for-byte in `app/src/main/assets/web/`)
carries the full StudySprint 4.0 feature set: academic profile, Academic Library,
Teacher Directory, Gate Smashers, in-app YouTube video learning, Free Courses,
bookmarks/history, global search, Student Toolkit calculators/templates, Exam Prep
quizzes + timed mocks, SM-2 flashcards, Career Center, Pomodoro timer, tasks,
notes and analytics — all state in `localStorage`. Its catalogue data
(`web/data.js`: 95 subjects, 22 teachers, 81 verified resources, 40 questions,
23 roadmaps) is generated from the Android Java catalogues; regenerate after
catalogue changes with `python3 web/generate-data.py`, then re-copy `web/` into
`app/src/main/assets/web/`.

A browser-based preview of the app is available for quick viewing:

1. Run `./serve-web.sh` from the project root.
2. Open `http://localhost:8080` on this computer, or `http://<your-LAN-IP>:8080` on an iPhone connected to the **same Wi-Fi network**.

Note: on iPhone Safari the server must be running at the same time, the phone must be on the same Wi-Fi (not cellular data), and any previously cached version can be cleared by reloading the page.

### Default Test Account

- Email: `admin@gmail.com`
- Password: `admin123`

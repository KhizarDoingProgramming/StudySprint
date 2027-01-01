# StudySprint 4.0 — Roadmap

StudySprint is evolving from the v3.0 assignment build into an academic
learning platform for **Computer Science** and **BBA** students only,
from first semester to graduation and career preparation.

Ground rules for every phase:

- Java + XML layouts. Never migrate to Kotlin.
- Preserve existing functionality and user data; additive DB migrations only.
- Layered architecture for new code: UI (Activities/Adapters) →
  repository → data (SQLite / network). Activities do not talk to SQLite
  directly for new features.
- Real functionality only. No fabricated links, teachers, courses or
  resources; every external resource is verified before it ships.
- Compile, run tests, check regressions, and report modified files and
  unfinished work after each phase.

## Phase 1 — Audit ✅ (this run)

`docs/AUDIT_v3.md`: architecture as-is, data model, navigation, strengths,
risks/tech debt, and the target layered architecture with an incremental
evolution path.

## Phase 2 — Academic profile, degree/semester/subject system ✅ (this run)

- DB v2 additive migration: `academic_profiles`, `subjects`,
  `profile_subjects`; existing tasks/notes/users preserved.
- Built-in curriculum catalogue: CS semesters 1–8 and BBA semesters 1–8
  (standard HEC-style subject names, editable template, no course codes
  invented — codes differ by university).
- `AcademicRepository` + models + pure-Java validation; background DB work
  with main-thread callbacks.
- `AcademicProfileActivity`: degree (CS/BBA), university (free text with
  suggestions), semester 1–8, academic year, study goals, subject
  selection with checkboxes, custom subjects (add/remove, duplicate
  checks), change semester/degree later without losing other semesters'
  selections.
- Entry points: dashboard setup/summary card (dismissible, non-blocking)
  and navigation drawer.
- JVM unit tests for catalogue integrity and validation.
- Version bumped to 4.0 (versionCode 4).

## Phase 3 — Academic Library + resource catalogue ✅ implemented

- `AcademicLibraryActivity`: Degree → Semester → Subject → resources,
  driven by the Phase 2 profile/subjects.
- DB v3 tables include `teachers`, `educational_resources`,
  `resource_bookmarks`, `video_history` and `course_progress`, with stable
  catalogue keys, indexes, provider/type/difficulty/language/cost fields,
  last-verified date and availability.
- Subject detail shows verified resources for the exact curriculum subject
  and connects to task, note, flashcard and quiz actions.
- Seeded catalogue: 81 resources and 22 teacher/channel entries verified
  on 2027-01-01. See `docs/RESOURCE_VERIFICATION.md` for counts, method,
  exclusions and refresh rules.

## Phase 4 — Teacher Directory, Gate Smashers, YouTube learning ✅ implemented

- `TeacherDirectoryActivity`: 22 verified CS/BBA/both-degree teacher and
  channel entries with degree filter, search, details and provider-resource
  navigation. No affiliation is claimed.
- Dedicated Gate Smashers section: channel, website, free learning library
  and 19 verified subject playlists.
- Video Learning includes playlists, videos and channels. Playback uses
  the official YouTube IFrame embed with fullscreen, loading state,
  external fallback, history and bookmarks. No scraping, downloads or API
  keys in the APK. Catalogue search is local; live YouTube API search is
  not faked without a server-side key.

## Phase 5 — Free Course Directory ✅ implemented

- Free Courses is a mode of `ResourceListActivity` with 29 verified course
  entries from providers including CS50, MIT OCW, NPTEL, OpenLearn,
  freeCodeCamp, Khan Academy, Cisco, Microsoft Learn and Google.
- Cost labels distinguish free learning, paid certificates/exams, optional
  verified certificates, free samples and mixed free/paid catalogues.
  Progress is self-reported locally and never presented as provider-side
  completion. AWS Skill Builder was excluded because its exact HTTPS course
  URL was not verified in this pass.

## Phase 6 — Student Toolkit + Exam Preparation Center ✅ implemented

- CS tools: snippet library, DSA checklist, complexity reference, SQL
  practice links, Git/GitHub resources, project ideas, interview prep,
  roadmaps, skill tracker.
- BBA tools: financial ratio, break-even, margin, interest, PV/FV,
  business statistics and marketing KPI calculators; SWOT and business
  model canvas templates; case studies; Excel resources.
- Shared: GPA/CGPA, attendance, percentage, unit converter, citation
  generator, assignment/presentation planners, exam countdown, timetable.
- `ExamPreparationActivity`: 40 original CS/BBA MCQs with explanations,
  subject and mixed quizzes, timed mocks, score history, weak-topic
  detection, question bookmarks and custom questions. No invented official
  papers. A dedicated past-paper upload library is not implemented yet.
- Every calculator mathematically correct with input validation and tests.

## Phase 7 — Flashcards, spaced repetition, analytics ✅ implemented

- Flashcards with flip animation, Hard/Good/Easy grading, transparent
  SM-2-style scheduling (no fake "AI" claims), daily due queue and mastery.
- Activity log and daily streak connect quizzes, reviews, Pomodoro,
  calculators, courses, resources and applications. Dedicated reminders
  and a separate analytics dashboard are not implemented yet.

## Phase 8 — Career Development Center ✅ implemented

- CS and BBA career roadmaps (skills, courses, projects, portfolio,
  interview prep, tools, milestones).
- CV builder, internship tracker, job application tracker, interview
  preparation, LinkedIn/portfolio checklists, certification tracker.
- No employment promises, no fabricated job listings.

## Phase 9 — Connect the ecosystem ✅ implemented

- Subject pages link resources to tasks, notes, flashcards and quizzes;
  notes can be created in-app; Sprint Timer is a real Pomodoro timer;
  bookmarks, watch history, course progress and streaks persist locally.
- Global search covers subjects, resources, teachers, flashcards, quiz
  questions and career roadmaps. A calendar, notification/reminder system
  and achievements beyond streak/session counts remain future work.

## Phase 10 — QA, security, performance, release ⚠️ implemented; device QA pending

- Page-S brand design system (ink/paper/coral/lemon, no green; see
  `docs/BRAND.md`), rounded shapes, DayNight dark theme and smooth
  transitions/list/card/flip animations.
- Salted SHA-256 password storage with legacy upgrade on login; credential
  preferences excluded from backup and device transfer.
- JVM tests, static resource/reference review, aapt2 resource compilation
  and stub-classpath Java compilation are used when the VM cannot run the
  full Gradle/Android build. A real-device pass in Android Studio is still
  required before release.
- Known security/product limits: local-only auth, seeded admin account,
  tokenless forgot-password flow, legacy tasks/notes shared across local
  accounts, and no accent picker or separate theme selector.

## Cross-cutting (when justified, not before)

- A real backend only when accounts/cross-device sync genuinely need it;
  the repository layer is the seam where it will slot in.
- Resource quality control: URL validation, broken-link reporting,
  duplicate detection, catalogue versioning.

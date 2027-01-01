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

## Phase 3 — Academic Library + resource catalogue

- `AcademicLibraryActivity`: Degree → Semester → Subject → resources,
  driven by the Phase 2 profile/subjects.
- New tables: `teachers`, `educational_resources`, `playlists`,
  `bookmarked_resources` with stable IDs, indexes, verification fields
  (provider, type, difficulty, language, free/paid, last-verified date,
  availability) and a catalogue format that can later be refreshed from a
  remote content service without an APK update.
- Subject detail screen: overview, videos, teachers, playlists, courses,
  notes/PDFs, practice, quizzes, important topics, exam prep, books,
  websites, career relevance.
- Searchable resource database; **only verified real URLs**, each checked
  before inclusion. Start with a small, high-quality verified set per
  subject rather than a large unverified one.

## Phase 4 — Teacher Directory, Gate Smashers, YouTube learning

- `TeacherDirectoryActivity`: verified channels/teachers for CS and BBA,
  organised by degree/subject/topic/language/level; follow/bookmark,
  subject playlists, search. No false affiliation claims.
- Dedicated Gate Smashers section for CS subjects with verified playlists
  and topic search.
- Video learning via the official YouTube IFrame Player API in a properly
  configured WebView: fullscreen, controls, loading/error states, external
  YouTube fallback, recently watched, bookmarks, subject playlists.
  No scraping, no downloads, no API keys in the APK; subject-aware search
  uses official APIs only where a key can be kept server-side.

## Phase 5 — Free Course Directory

- `FreeCoursesActivity`: verified courses from CS50, MIT OCW, NPTEL,
  OpenLearn, freeCodeCamp, Khan Academy, Cisco, Microsoft Learn, AWS
  Skill Builder, Google, etc.
- Honest cost classification: completely free / free learning with paid
  certificate / free audit / paid. In-app progress tracking without
  pretending to know provider-side completion.

## Phase 6 — Student Toolkit + Exam Preparation Center

- CS tools: snippet library, DSA checklist, complexity reference, SQL
  practice links, Git/GitHub resources, project ideas, interview prep,
  roadmaps, skill tracker.
- BBA tools: financial ratio, break-even, margin, interest, PV/FV,
  business statistics and marketing KPI calculators; SWOT and business
  model canvas templates; case studies; Excel resources.
- Shared: GPA/CGPA, attendance, percentage, unit converter, citation
  generator, assignment/presentation planners, exam countdown, timetable.
- `ExamPreparationActivity`: subject question banks (MCQ/short/long),
  timed mock exams, explanations, score history, weak-topic detection,
  bookmarks, custom questions, student-uploaded past papers. No invented
  official papers.
- Every calculator mathematically correct with input validation and tests.

## Phase 7 — Flashcards, spaced repetition, analytics

- Flashcard decks (including manual note → flashcard), transparent spaced
  repetition scheduling (no fake "AI" claims), daily revision queue,
  topic mastery, weak-topic identification, reminders.
- Learning analytics connected to subjects, videos, quizzes and revision.

## Phase 8 — Career Development Center

- CS and BBA career roadmaps (skills, courses, projects, portfolio,
  interview prep, tools, milestones).
- CV builder, internship tracker, job application tracker, interview
  preparation, LinkedIn/portfolio checklists, certification tracker.
- No employment promises, no fabricated job listings.

## Phase 9 — Connect the ecosystem

- Tasks, calendar, notes, Pomodoro, goals, notifications, streaks and
  achievements linked to subjects/resources: watch a lecture → bookmark →
  task → notes → flashcards → quiz → scheduled revision → progress.
- Global academic search across subjects, topics, teachers, videos,
  playlists, courses, notes, flashcards, questions and roadmaps, with
  degree/semester/subject/type/teacher/language/difficulty/free-paid filters.

## Phase 10 — QA, security, performance, release

- Full test pass (profiles, search, playback, bookmarks, calculators,
  migrations, offline behaviour, v3 regressions) on real devices.
- Security review — including the known v3 issue of plaintext passwords
  in SharedPreferences (see AUDIT_v3.md) — performance work, accessibility
  and theme polish (light/dark/system, accent), release preparation.

## Cross-cutting (when justified, not before)

- A real backend only when accounts/cross-device sync genuinely need it;
  the repository layer is the seam where it will slot in.
- Resource quality control: URL validation, broken-link reporting,
  duplicate detection, catalogue versioning.

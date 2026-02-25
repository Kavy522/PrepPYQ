# Product Requirements Document (PRD)

## PYQ10 — Class 10 PYQ Practice App

**Version:** 1.0 (v1 — English Only, Free, Monolithic)
**Date:** February 2026
**Status:** ✅ Ready for Development

***

## 1. Executive Summary

**PYQ10** is a **100% free, monolithic, web + mobile app** for Class 10 students (CBSE) to practice Previous Year Questions (PYQs) chapter-wise across all major subjects. It offers two focused learning modes — a **Quiz Mode** (anytime, instant feedback, MCQ only, all chapters mixed) and a **Test Mode** (timed, no pause, answers + analysis only at the end). Version 1.0 is English-only, free forever, and built on a clean modular monolith architecture for fast development and simple deployment.[^1][^2][^3]

***

## 2. Problem Statement

Class 10 students preparing for board exams face three specific problems:

- **No free, chapter-wise PYQ practice tool** — most good apps are paywalled or JEE/NEET focused[^3]
- **No distinction between casual practice and exam simulation** — students either get a full 3-hour mock or nothing; no middle ground quiz experience
- **Descriptive questions ignored** — almost all apps focus on MCQs; board exams have significant short-answer and long-answer marks[^1]

***

## 3. Goals \& Success Metrics

| Goal | Target | Timeline |
| :-- | :-- | :-- |
| Content coverage | All CBSE Class 10 subjects, chapter-wise PYQs | Launch |
| Question types | MCQ + Descriptive (both) | Launch |
| Quiz habit | ≥60% users complete ≥1 quiz/day | 3 months |
| Test usage | ≥30% users take ≥1 test/week | 3 months |
| Performance | App loads in <2s on mid-range Android | Launch |
| Cost to user | Free, forever, no ads in v1 | Launch |


***

## 4. Target Users

**Primary — Class 10 Board Student (CBSE)**

- Age: 15–16
- Needs: Chapter-wise PYQ practice, board exam simulation
- Behaviour: 20–30 min daily practice sessions; heavy usage in Jan–March

**Secondary — Private Tutors / Teachers**

- Use the app to share chapter-wise practice with students
- No admin dashboard in v1 — passive usage only

***

## 5. Exam \& Content Coverage

### 5.1 Supported Board

**CBSE Class 10** — PYQs from **2015–2025**[^4][^3]

### 5.2 Subjects \& Chapters

**Mathematics**[^5]

- Real Numbers
- Polynomials
- Pair of Linear Equations in Two Variables
- Quadratic Equations
- Arithmetic Progressions
- Triangles
- Coordinate Geometry
- Introduction to Trigonometry
- Some Applications of Trigonometry
- Circles
- Areas Related to Circles
- Surface Areas and Volumes
- Statistics
- Probability

**Science**[^1]

- Chemical Reactions and Equations
- Acids, Bases and Salts
- Metals and Non-Metals
- Carbon and its Compounds
- Life Processes
- Control and Coordination
- How do Organisms Reproduce?
- Heredity and Evolution
- Light — Reflection and Refraction
- The Human Eye and the Colourful World
- Electricity
- Magnetic Effects of Electric Current
- Our Environment

**Social Science**[^1]

- *History:* The Rise of Nationalism in Europe, Nationalism in India, The Making of a Global World, The Age of Industrialisation, Print Culture and the Modern World
- *Geography:* Resources and Development, Forest and Wildlife Resources, Water Resources, Agriculture, Minerals and Energy Resources, Manufacturing Industries, Lifelines of National Economy
- *Political Science:* Power Sharing, Federalism, Gender Religion and Caste, Political Parties, Outcomes of Democracy
- *Economics:* Development, Sectors of the Indian Economy, Money and Credit, Globalisation and the Indian Economy, Consumer Rights

**English — Language \& Literature**[^1]

- *First Flight (Literature):* A Letter to God, Nelson Mandela, Two Stories About Flying, From the Diary of Anne Frank, Glimpses of India, Mijbil the Otter, Madam Rides the Bus, The Sermon at Benares, The Proposal (Play), Dust of Snow, Fire and Ice, A Tiger in the Zoo, How to Tell Wild Animals, The Ball Poem, Amanda, Animals, The Trees, Fog, The Tale of Custard the Dragon, For Anne Gregory
- *Footprints Without Feet (Supplementary):* A Triumph of Surgery, The Thief's Story, The Midnight Visitor, A Question of Trust, Footprints Without Feet, The Making of a Scientist, The Necklace, Bholi, The Book That Saved the Earth
- *Grammar \& Writing:* Reading comprehension, Letter writing, Notice/Article, Grammar (tenses, modals, reported speech)


### 5.3 Question Types

| Type | Description | Mode Available |
| :-- | :-- | :-- |
| **MCQ** | 4 options, single correct answer | Quiz Mode + Test Mode |
| **Short Answer (SA)** | 2–3 marks; 2–4 line answer expected | Test Mode only |
| **Long Answer (LA)** | 5 marks; paragraph/point-based answer | Test Mode only |
| **Very Short Answer (VSA)** | 1 mark; one-word or one-line answer | Test Mode only |

> **Design Decision:** Quiz Mode uses **MCQ only** (instant feedback is only feasible for objective questions). Test Mode uses **all question types** (MCQ + VSA + SA + LA) as in the actual board exam.

### 5.4 Content Requirements

- **FR-CONTENT-1:** Every question tagged with: Subject → Chapter → Topic → Year → Question Type → Marks
- **FR-CONTENT-2:** Every MCQ has: 4 options, correct answer, and a text explanation
- **FR-CONTENT-3:** Every descriptive question has: a model answer / key points (for self-evaluation after test)
- **FR-CONTENT-4:** Questions and model answers formatted cleanly — support for **bold**, *italic*, bullet points, simple tables (no LaTeX needed for Class 10 Science/Maths level; use Unicode symbols where needed)
- **FR-CONTENT-5:** Student flag system — "Report this question" button on every question → stored for content team review
- **FR-CONTENT-6:** Total target: **3,000+ MCQs + 2,000+ descriptive questions** across all subjects at launch

***

## 6. Core Feature — Quiz Mode

### 6.1 Philosophy

Quiz Mode is an **anytime, low-pressure, MCQ-only practice session** with instant answer feedback after each question. No timer by default, full pause-and-resume. Designed for daily habit building and chapter revision.

### 6.2 Quiz Configurations

| Quiz Type | Description |
| :-- | :-- |
| **Chapter Quiz** | Student picks one subject → one chapter → starts MCQ quiz from that chapter's PYQs |
| **Subject Mix Quiz** | Student picks a subject → all chapters mixed → random MCQs across the full subject |
| **All Subjects Mix Quiz** | Random MCQs from all subjects and all chapters mixed together |
| **Custom Quiz** | Student picks subject(s), chapter(s), and question count (10/20/30/50) |

### 6.3 Quiz Session Behaviour

- **FR-QUIZ-1:** Questions displayed one at a time in a clean card layout — one question per screen
- **FR-QUIZ-2:** Four option buttons (A/B/C/D) displayed clearly; tap/click to select
- **FR-QUIZ-3:** **Instant feedback after every answer:**
    - If correct → card turns ✅ green, correct option highlighted, "Next" button appears
    - If incorrect → card turns ❌ red, student's choice highlighted in red, correct answer highlighted in green, explanation shown inline below
    - Student reads explanation → taps "Next" to continue
- **FR-QUIZ-4:** No timer in Quiz Mode by default
- **FR-QUIZ-5:** **Pause anytime** — close app mid-quiz, resume exactly from same question on return; session persists for 7 days before auto-discarding
- **FR-QUIZ-6:** "Resume Quiz" card pinned to top of home screen if a session is paused
- **FR-QUIZ-7:** Skip button — student can skip a question and return to it later in the same quiz
- **FR-QUIZ-8:** Questions served in random order each time — no two quiz sessions are identical
- **FR-QUIZ-9:** No negative marking in Quiz Mode


### 6.4 Quiz Completion Screen

After the last question is answered:

- Total score: X / Y correct
- Accuracy %
- Time taken (silently tracked even without visible timer)
- Subject/chapter breakdown (if multi-chapter quiz): accuracy per chapter
- **"Retry Wrong Answers"** button — re-starts a new mini-quiz with only the incorrectly answered questions
- **"Quiz Again"** button — same configuration, fresh random set of questions
- **"Go Home"** button

***

## 7. Core Feature — Test Mode

### 7.1 Philosophy

Test Mode is a **strict board-exam simulation** — all question types (MCQ + VSA + SA + LA), mandatory countdown timer, **no pause**, no answer reveal during the test. Designed to simulate actual CBSE board exam conditions. Answers and full analysis are shown **only after submission**.

### 7.2 Test Configurations

| Test Type | Questions | Duration | Pattern |
| :-- | :-- | :-- | :-- |
| **Full Subject Test** | ~40 questions (MCQ + SA + LA) | 3 hours | CBSE board exam pattern |
| **Chapter Test** | 15–20 questions (MCQ + SA) | 45 minutes | Chapter-focused |
| **Quick Test** | 10 MCQs only | 15 minutes | Fast readiness check |
| **Custom Test** | Student picks subject(s), chapter(s), count | Student-set (15–180 min) | Flexible |

### 7.3 Test Session Behaviour

- **FR-TEST-1:** On starting a test → full-screen confirmation gate: **"You are entering Test Mode. The timer will start immediately and cannot be paused. Are you ready?"** — two buttons: "Start Test" / "Go Back"
- **FR-TEST-2:** Timer displayed prominently at top-right — counts down in HH:MM:SS
- **FR-TEST-3:** **Timer cannot be paused under any circumstance** — even if user navigates away, timer continues in background
- **FR-TEST-4:** If app is closed mid-test → on return, test resumes with reduced remaining time (clock kept running server-side)
- **FR-TEST-5:** Question navigation panel at left/bottom — shows question numbers colour-coded:
    - ⬜ White = Not visited
    - 🟡 Yellow = Visited but not answered
    - 🟢 Green = Answered
    - 🔵 Blue = Answered + Marked for Review
- **FR-TEST-6:** Student can navigate to any question in any order during the test
- **FR-TEST-7:** "Mark for Review" button on each question — student can flag it and return later
- **FR-TEST-8:** For descriptive questions (SA/LA) — a plain text input box is provided; student types their answer
- **FR-TEST-9:** **No answer reveal, no correct/incorrect feedback during the test** — all feedback locked until submission
- **FR-TEST-10:** At timer = 0 → test auto-submits with whatever answers are filled; student shown: "Time up! Test submitted automatically."
- **FR-TEST-11:** "Submit Test" button available at any time (with confirmation dialog: "Are you sure? You cannot change answers after submission.")
- **FR-TEST-12:** No negative marking (CBSE Class 10 pattern)[^3]


### 7.4 Post-Test Analysis Screen

Shown **immediately after submission**:

**Score Summary**

- Total marks scored / Total marks
- Section-wise breakdown: MCQ score, SA score (self-evaluated), LA score (self-evaluated)
- Time taken vs. time available
- Percentage

**Question-by-Question Review**

- All questions listed with student's answer vs. correct answer
- MCQ: ✅ correct / ❌ incorrect highlighted
- Descriptive: Model answer / key points shown alongside student's typed answer (student self-evaluates since auto-grading descriptive is not in v1)
- Explanation shown for every MCQ the student got wrong

**Chapter-wise Performance Table**


| Chapter | Questions Attempted | MCQ Correct | Descriptive Attempted |
| :-- | :-- | :-- | :-- |
| Real Numbers | 4 | 3/4 | 1/1 |
| Polynomials | 3 | 2/3 | 0/1 |

**Recommendations**

- "You scored below 50% in Polynomials and Quadratic Equations — try a Chapter Quiz in these chapters"
- Deep-link buttons: "Quiz Polynomials Now" → opens Quiz Mode prefilled with that chapter

***

## 8. Navigation \& Information Architecture

```
Home Screen
├── 🧩 Quiz Mode
│   ├── By Subject
│   │   ├── Mathematics
│   │   │   ├── By Chapter (Chapter Quiz)
│   │   │   └── All Chapters Mixed (Subject Mix Quiz)
│   │   ├── Science
│   │   ├── Social Science
│   │   └── English
│   ├── All Subjects Mixed Quiz
│   └── Custom Quiz (pick subjects + chapters + count)
│
├── 📝 Test Mode
│   ├── Full Subject Test
│   ├── Chapter Test
│   ├── Quick Test (10 MCQs)
│   └── Custom Test
│
├── 📊 My Progress
│   ├── Quiz History
│   ├── Test History
│   ├── Chapter Accuracy Heatmap
│   └── Retry Wrong Answers
│
└── ⚙️ Settings
    ├── Profile (name, class, school)
    ├── Report a Question
    └── About / App Version
```


***

## 9. Progress \& History

- **FR-PROGRESS-1:** Every completed quiz session saved locally + synced to server — subject, chapter, score, accuracy, date, time taken
- **FR-PROGRESS-2:** Every completed test session saved — subject, test type, score %, date
- **FR-PROGRESS-3:** Chapter Accuracy Heatmap — grid of all chapters across all subjects; colour-coded by avg. accuracy (Red < 40%, Amber 40–70%, Green > 70%)
- **FR-PROGRESS-4:** Global Retry Queue — all MCQs ever answered incorrectly across any quiz or test, accessible as a dedicated quiz mode
- **FR-PROGRESS-5:** "Attempted Questions" count per chapter — shows coverage (how many of total chapter PYQs have been attempted)
- **FR-PROGRESS-6:** No account required for local progress; account required for server sync and cross-device access

***

## 10. Tech Stack — Modular Monolith Architecture

### 10.1 Architecture Decision

A **Modular Monolith** is the right choice for v1 because:[^2][^6]

- Single deployable unit — simple to host, zero inter-service networking overhead
- Faster development for a small team
- Easier debugging — one codebase, one log stream
- Can be split into services later if scale demands it
- Internal module boundaries maintained via package structure — no circular dependencies

```
┌───────────────────────────────────────────┐
│         PYQ10 Monolith Application         │
│                                           │
│  ┌──────────┐  ┌──────────┐  ┌─────────┐ │
│  │   Auth   │  │Questions │  │  Quiz   │ │
│  │  Module  │  │  Module  │  │  Module │ │
│  └──────────┘  └──────────┘  └─────────┘ │
│  ┌──────────┐  ┌──────────┐  ┌─────────┐ │
│  │   Test   │  │Analytics │  │Progress │ │
│  │  Module  │  │  Module  │  │  Module │ │
│  └──────────┘  └──────────┘  └─────────┘ │
│                                           │
│         Single PostgreSQL Database        │
│         Single Deployment Unit            │
└───────────────────────────────────────────┘
         ↑                    ↑
   Flutter App           Next.js Web
```


### 10.2 Backend

**→ Java + Spring Boot 3.x**

Chosen for your Java expertise, strong ecosystem, and Spring Boot's built-in support for modular package structure (bounded contexts without microservices overhead).[^2]


| Concern | Solution |
| :-- | :-- |
| Framework | Spring Boot 3.x |
| Language | Java 21 (LTS) |
| Module Structure | One Java package per domain module (auth, question, quiz, test, analytics, progress) |
| API Style | REST (JSON) — no GraphQL needed at this scale |
| ORM | Spring Data JPA + Hibernate |
| Validation | Jakarta Bean Validation (`@Valid`) |
| Auth | Spring Security + JWT |
| Caching | Spring Cache + Caffeine (in-memory, no Redis needed at v1 scale) |
| Scheduler | Spring `@Scheduled` — daily stats aggregation |
| Testing | JUnit 5 + Mockito + Testcontainers |
| Build Tool | Maven |
| Docs | SpringDoc OpenAPI (Swagger UI auto-generated) |

**Internal Module Breakdown:**


| Module (Java Package) | Responsibility |
| :-- | :-- |
| `auth` | Registration, OTP login, Google OAuth, JWT issue/refresh |
| `question` | Question CRUD, subject/chapter/tag filtering, flag reporting |
| `quiz` | Quiz session creation, pause/resume state, instant feedback logic, XP |
| `test` | Test session creation, timer tracking (server-side), submission, scoring |
| `analytics` | Accuracy calculation, chapter heatmap, retry queue generation |
| `progress` | History storage, attempt records, cross-session stats |
| `common` | Shared DTOs, exceptions, utilities, base entities |

### 10.3 Frontend

#### Mobile App → **Flutter (Dart)**

Single codebase for Android (+ iOS later); consistent UI; excellent offline support.[^7]


| Concern | Solution |
| :-- | :-- |
| State Management | Riverpod |
| Local Storage (Offline) | Isar (quiz session persistence, cached questions) |
| HTTP Client | Dio |
| Auth | `google_sign_in` + JWT stored in Flutter Secure Storage |
| Navigation | GoRouter |
| UI Kit | Material 3 (clean, familiar to students) |
| Fonts | Google Fonts — `Nunito` (readable, student-friendly) |

#### Web App → **Next.js 15 (React + TypeScript)**

For students on laptops/desktops (common during board prep).[^8]


| Concern | Solution |
| :-- | :-- |
| Styling | Tailwind CSS |
| State | Zustand + TanStack Query |
| Auth | NextAuth.js (Google + Email OTP) |
| Charts (Progress) | Recharts |

### 10.4 Database — Single PostgreSQL Instance

No polyglot persistence in v1 — one PostgreSQL database, well-indexed, covers all needs.[^2]

**Core Tables:**

```sql
-- Users
users (id, name, email, phone, google_id, created_at)

-- Content
subjects (id, name, display_order)
chapters (id, subject_id, name, display_order)
questions (id, chapter_id, year, type [MCQ/VSA/SA/LA],
           question_text, marks, difficulty)
mcq_options (id, question_id, option_text, is_correct)
question_explanations (id, question_id, explanation_text)
model_answers (id, question_id, answer_text, key_points)

-- Quiz
quiz_sessions (id, user_id, config_json, status
               [active/paused/completed], started_at, completed_at)
quiz_attempts (id, session_id, question_id, selected_option_id,
               is_correct, time_taken_sec)

-- Test
test_sessions (id, user_id, config_json, duration_sec,
               started_at, submitted_at, auto_submitted)
test_attempts (id, session_id, question_id,
               typed_answer [for descriptive],
               selected_option_id [for MCQ], submitted_at)

-- Progress
chapter_stats (id, user_id, chapter_id, total_attempted,
               correct_count, last_attempted_at)
retry_queue (id, user_id, question_id, source [quiz/test], added_at)
flagged_questions (id, user_id, question_id, reason, created_at)
```

**Key Indexes:**

- `questions(chapter_id, type)` — fast chapter-wise MCQ fetch
- `quiz_sessions(user_id, status)` — fast "resume paused session" lookup
- `chapter_stats(user_id, chapter_id)` — fast heatmap query


### 10.5 Authentication

| Method | Tech |
| :-- | :-- |
| **Google OAuth 2.0** | `spring-security-oauth2-client` + Flutter `google_sign_in` |
| **Mobile OTP** | MSG91 SMS OTP → verified by backend → JWT issued |
| **Email + Password** | Spring Security + BCrypt |

- JWT Access Token: 15-minute expiry
- Refresh Token: 30-day expiry, stored in HTTP-only cookie (web) / Flutter Secure Storage (mobile)
- Guest Mode: students can use Quiz Mode without login; progress saved locally; prompted to create account before Test Mode


### 10.6 Hosting \& Deployment

Monolith = single server deployment — no Kubernetes needed at v1:[^6]


| Component | Service | Cost Estimate |
| :-- | :-- | :-- |
| **App Server** | Google Cloud Run (auto-scales, pay-per-use) or single GCE VM (e2-medium) | ~₹800–2,500/month |
| **Database** | Cloud SQL (PostgreSQL) — 1 vCPU, 3.75GB | ~₹1,500/month |
| **File Storage** | Google Cloud Storage (question images if any) | ~₹100/month |
| **CDN** | Cloudflare Free tier — static assets + app JS bundles | Free |
| **Flutter App** | Google Play Store | ₹1,750 one-time |
| **Domain** | GoDaddy / Google Domains | ~₹800/year |

**Total infra cost: ~₹3,000–5,000/month** — lean for a free app.

***

## 11. UI/UX Requirements

- **UX-1:** Home screen shows two big cards: "🧩 Quiz Mode" and "📝 Test Mode" — above the fold, no scrolling needed to start
- **UX-2:** "Resume Quiz" card appears at the very top of the home screen if a session is paused — one tap to continue
- **UX-3:** Subject selector uses colour-coded cards (each subject has a distinct colour — Mathematics: blue, Science: green, Social Science: orange, English: purple)
- **UX-4:** Chapter list shows a small accuracy badge (if previously attempted) — e.g., "74% ✅" next to chapter name
- **UX-5:** Quiz feedback is inline — no new screen/page navigation; answer reveal expands within the same card
- **UX-6:** Test Mode opens in a **dedicated full-screen view** — bottom nav bar hidden, home button disabled, back button shows "Exit test?" confirmation
- **UX-7:** Test timer turns 🔴 red when < 5 minutes remaining
- **UX-8:** Descriptive answer text box in test mode has a word-count indicator and expands vertically as student types
- **UX-9:** Post-test analysis scrollable page — score summary at top, chapter table in middle, full question review at bottom
- **UX-10:** Progress heatmap uses a simple grid — rows = subjects, columns = chapters; tap a red cell to jump directly to that chapter's Quiz

***

## 12. Non-Functional Requirements

| Category | Requirement |
| :-- | :-- |
| **Performance** | App cold start <2s on mid-range Android (4GB RAM); question load <300ms |
| **Availability** | 99.5% uptime (acceptable for v1 free app) |
| **Offline** | Quiz Mode questions cached locally — works fully offline after first load; Test Mode requires internet (server-side timer) |
| **Scalability** | Monolith handles up to 10,000 concurrent users comfortably on Cloud Run with 2 instances; revisit for v2 |
| **Security** | HTTPS everywhere; JWT in secure storage; no plaintext passwords; SQL injection prevented by JPA parameterised queries |
| **Data Privacy** | No third-party analytics SDKs in v1; no data sold; student data stored only in Cloud SQL (India region) |
| **Accessibility** | Font size adjustable in Settings; high-contrast mode support; all tappable targets min 44×44dp |
| **Test Integrity** | Test timer tracked server-side — client-side manipulation doesn't affect actual time; auto-submit on expiry |


***

## 13. DevOps \& CI/CD

Simple pipeline matching monolith simplicity:[^9][^2]

```
Code Push (GitHub)
    → GitHub Actions
        → Run JUnit tests (Spring Boot)
        → Run Flutter widget tests
        → Run ESLint + TypeScript check (Next.js)
    → Build Docker image (Spring Boot JAR → Docker)
    → Push to Google Container Registry
    → Deploy to Cloud Run (staging)
    → Manual approval
    → Deploy to Cloud Run (production)
    → Health check ping
```

| Tool | Usage |
| :-- | :-- |
| **GitHub Actions** | Full CI/CD pipeline (no Jenkins needed at this scale) |
| **Docker** | Single `Dockerfile` for Spring Boot monolith |
| **Google Cloud Run** | Serverless container hosting — auto-scales to zero when no traffic |
| **Cloud SQL** | Managed PostgreSQL with daily automated backups |
| **Flyway** | Database migration versioning (safe schema changes) |
| **Sentry** | Error tracking for Flutter app + Spring Boot backend |
| **Uptime Robot** | Free uptime monitoring — alerts on downtime |


***

## 14. Feature Roadmap

| Phase | Features |
| :-- | :-- |
| **v1.0 (This PRD)** | CBSE Class 10 PYQs (2015–2025), MCQ + Descriptive, Quiz Mode (instant feedback), Test Mode (no-pause timer, end analysis), Chapter-wise navigation, English only, Free, Monolith |
| **v1.1** | Streak tracking, basic gamification (XP per quiz), "Retry Wrong Answers" queue polish, bug fixes |
| **v2.0** | ICSE Class 10 support, Hindi language support, In-app admin Q\&A (1 question/day), Leaderboard |
| **v2.1** | 8 regional languages, State board support (GSEB, MH Board, etc.) |
| **v3.0** | Premium tier (Pro), AI weak chapter detection, Rank predictor, Friend quiz challenges |
| **v4.0** | Class 9 content, Microservices migration (if scale demands), iOS App Store launch |


***

## 15. Risks \& Mitigations

| Risk | Impact | Mitigation |
| :-- | :-- | :-- |
| Descriptive question auto-grading not possible | Medium | Show model answer + key points for self-evaluation; clearly labelled "Self Check" in UI |
| Test timer manipulation by closing app | High | Timer tracked server-side; client sync on reconnect; auto-submit on expiry |
| CBSE syllabus revision mid-year | Medium | Questions tagged by year; deprecated questions marked, not deleted |
| Low quiz completion rate (students give up) | Medium | Short default quiz length (10 questions); pause-and-resume removes pressure |
| Monolith becomes a bottleneck at scale | Low (v1) | Modular package structure from day one allows clean extraction to services in v4 |
| Content quality errors in PYQs | High | Student flag system; content team review queue; weekly audit |


***

## 16. Open Questions

1. Should **guest mode** (no login) allow Test Mode, or require login so test history can be saved?
2. Should descriptive answers in Test Mode have a **minimum word count warning** (e.g., "SA answer should be at least 30 words")?
3. Should the **Quick Test (10 MCQ, 15 min)** allow pause once, since it's not a "full board simulation"?
4. Should **chapter accuracy badge** on the chapter list show accuracy from quizzes only, tests only, or combined?
5. Should v1 include **ICSE Class 10** alongside CBSE, or strictly CBSE-only to keep content effort manageable?

***

*This is a living document. All scope changes and resolved open questions should be logged as versioned amendments before development begins.*
<span style="display:none">[^10][^11][^12][^13][^14][^15][^16][^17]</span>

<div align="center">⁂</div>

[^1]: https://allen.in/cbse/class-10-exam-pattern

[^2]: https://www.shadecoder.com/topics/a-monolithic-architecture-a-comprehensive-guide-for-2025

[^3]: https://www.pw.live/school-prep/exams/cbse-class-10-previous-year-question-papers

[^4]: https://www.vedantu.com/previous-year-question-paper/cbse-previous-year-question-papers-class-10

[^5]: https://www.selfstudys.com/books/cbse-prev-paper/english/class-10-chapter-wise

[^6]: https://dmwebsoft.com/why-monoliths-are-back-in-2025-and-when-you-should-actually-use-one

[^7]: https://www.ideamagix.com/blog/flutter-vs-react-native-for-mobile-apps/

[^8]: https://wearebrain.com/blog/best-tech-stack-edtech-2026/

[^9]: https://www.scalosoft.com/blog/monolithic-vs-microservices-architecture-pros-and-cons-for-2025/

[^10]: https://byjus.com/icse-class-10-previous-year-question-papers/

[^11]: https://www.oswaal360.com/pages/icse-class-10-previous-year-question-papers-with-solution-free-pdf-download

[^12]: https://questplus.in/icse-10th-board-question-paper-for-examination/

[^13]: https://www.vedantu.com/syllabus/cbse-class-10-syllabus

[^14]: https://learn.microsoft.com/en-us/dotnet/architecture/modern-web-apps-azure/common-web-application-architectures

[^15]: https://www.learncbse.in/chapterwise-previous-years-questions-pyqs-solutions/

[^16]: https://strapi.io/blog/monolithic-architecture-pros-cons-evolution-guide

[^17]: https://dzone.com/articles/post-monolith-architecture-2025


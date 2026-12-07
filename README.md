**English** | [한국어](README.ko.md)

<div align="center">

<img src="docs/assets/readme/tiger.png" width="120" alt="Jeolssu, the Eolssu mascot">

# Eolssu (얼쑤)

**An app that lets beginners practice Korean traditional wind instruments on their own, with AI performance evaluation built on jeongganbo (traditional Korean notation)**

🌐 **Live web app: [eolssu.site](https://eolssu.site)**

`Danso` · `Sogeum` · `Jeongak daegeum` · `Sanjo daegeum` &nbsp;|&nbsp; `Android` · `iOS` · `Web (Kotlin/Wasm)`

</div>

---

## At a glance

- **What it is:** Eolssu, built by Team Edo (E102), puts the whole learning loop for Korean traditional wind instruments into one app: 🎼 **read → 🎧 listen → 🎶 play → 📊 get evaluated**.
- **The problem it solves:** Eolssu is built so that even a beginner can practice a Korean traditional instrument alone. It explains the traditional score format, *jeongganbo*, from scratch, shows it with Hangul labels and fingering charts, plays a model performance, and scores your own recording note by note, so you know what to fix without someone listening next to you.
- **How the AI works:** You record a piece in the app; the server estimates pitch with pYIN, aligns your playing to the reference score with DTW, and scores each note on pitch, rhythm and duration. A separate OMR pipeline turns uploaded jeongganbo or Western staff-notation PDFs and photos into editable scores.
- **Demo:** the production web app runs at [eolssu.site](https://eolssu.site); screenshots of every feature are [below](#-feature-tour).
- **Tech stack:** Kotlin Multiplatform + Compose Multiplatform (Android, iOS, Web/Wasm) · Kotlin + Spring Boot · Python + FastAPI (librosa pYIN, DTW, PyTorch OMR) · MySQL 8.4 · Cloudflare R2 · Docker Compose, Nginx, Prometheus/Grafana. [Full table](#-tech-stack).
- **My role:** [@thisis-joe](https://github.com/thisis-joe) is the top contributor to this repository (1,220 commits on GitHub), with work spanning the frontend, backend, infrastructure and documentation.

<table>
  <tr>
    <td align="center"><img src="docs/assets/readme/home-hero.png" width="200" alt="Home screen"></td>
    <td align="center"><img src="docs/assets/readme/practice-play.gif" width="200" alt="Model performance playing while the current note is highlighted"></td>
    <td align="center"><img src="docs/assets/readme/eval-result.png" width="200" alt="Evaluation result for Doraji Taryeong: 89 points"></td>
    <td align="center"><img src="docs/assets/readme/eval-compare.png" width="200" alt="Comparison with a previous performance: 87 to 96 points"></td>
  </tr>
  <tr>
    <td align="center">Home</td>
    <td align="center">Follow the model performance</td>
    <td align="center">AI evaluation result</td>
    <td align="center">Compare with a past take</td>
  </tr>
</table>

Product scope and priorities follow the [project plan](https://app.notion.com/p/3ffa0252aa4580a5a16cc55beadea3ba) (Korean). The confirmed behavior of each feature is defined in the specs listed in the [document index](docs/README.md), and how to build and run each area is in that folder's README.

## 📑 Contents

- [📦 Submission deliverables](#-submission-deliverables)
- [✨ Feature tour](#-feature-tour)
- [🔄 Performance evaluation flow](#-performance-evaluation-flow)
- [🛠 Tech stack](#-tech-stack)
- [🖥 Production setup](#-production-setup)
- [🗂 Repository layout](#-repository-layout)
- [🌿 Branches](#-branches)
- [✅ Running and verification](#-running-and-verification)
- [🤝 Collaboration rules](#-collaboration-rules)
- [🤖 AI tooling](#-ai-tooling)
- [🔐 Environment variables and secrets](#-environment-variables-and-secrets)
- [🔗 Related documents](#-related-documents)

## 📦 Submission deliverables

The final submission documents live only in [`exec/`](https://github.com/team-edo/eolssu/tree/main/exec) on the `main` branch; they are not on `develop`. If you want to build and deploy from source, start with the porting manual.

| Deliverable | File (`main` branch) |
| --- | --- |
| 📘 Porting manual (build and deployment steps, product versions, environment variables, deployment notes) | [exec/1-porting-manual.md](https://github.com/team-edo/eolssu/blob/main/exec/1-porting-manual.md) |
| 🔌 External services (social login, R2, SMTP, app stores, etc.) | [exec/2-external-services.md](https://github.com/team-edo/eolssu/blob/main/exec/2-external-services.md) |
| 🗄 Latest DB dump (full schema and reference data, personal-data rows excluded) | [exec/3-eolssu-db-dump.sql](https://github.com/team-edo/eolssu/blob/main/exec/3-eolssu-db-dump.sql) |
| 🎬 Demo scenario | [exec/4-demo-scenario.md](https://github.com/team-edo/eolssu/blob/main/exec/4-demo-scenario.md) |

## ✨ Feature tour

> 📷 The screenshots below were taken on 2026-11-25 from a debug build of `develop` (`9191c23c6`) installed on an Android emulator (Pixel 7, API 35), signed in to the production server. The app UI is in Korean.

### 🏠 Home

**AI performance evaluation** starts right from the first screen. Scroll down for cards that lead to learning, practice and records.

<table>
  <tr>
    <td align="center"><img src="docs/assets/readme/home-hero.png" width="220" alt="Home first screen"></td>
    <td align="center"><img src="docs/assets/readme/home-menu.png" width="220" alt="Home feature cards"></td>
  </tr>
  <tr>
    <td align="center">First screen</td>
    <td align="center">Feature cards</td>
  </tr>
</table>

### 🐾 Basics course

A **7-step course** for people picking up the instrument for the first time: getting to know and listening to the instrument → posture and breathing → first sound → basic notes → connecting notes → extending the range → tonguing. Each step has tasks you check off one at a time before moving on.

<table>
  <tr>
    <td align="center"><img src="docs/assets/readme/learn-steps.png" width="220" alt="Basics course step map"></td>
    <td align="center"><img src="docs/assets/readme/learn-stage.png" width="220" alt="Tasks for step 1 of the basics course"></td>
  </tr>
  <tr>
    <td align="center">7 stepping stones</td>
    <td align="center">Tasks per step</td>
  </tr>
</table>

### 🎼 Practice: easy jeongganbo and model performances

Pick a piece from the built-in songs or your own scores and practice while reading the jeongganbo. Pieces are grouped by difficulty (beginner, elementary, intermediate) and by *jangdan* (rhythmic cycle).

- 🔤 **Hangul labels:** Hangul names sit next to the Chinese-character pitch names (*yulmyeong*) so the score is easier to read.
- 🪈 **Fingering:** A fingering chart for the instrument appears beside the score, and the next two notes after the current page are shown in advance.
- ▶️ **Model performance:** Plays along with the score and highlights the note being played in red.
- 🎯 **One note at a time:** Listen to the example note for the current cell (*jeonggan*), blow it yourself, and get an on-device judgment right away. On devices that cannot judge, you advance manually ([judgment criteria](docs/specs/note-practice-criteria.md)).

<table>
  <tr>
    <td align="center"><img src="docs/assets/readme/song-list.png" width="200" alt="Choosing a practice piece"></td>
    <td align="center"><img src="docs/assets/readme/practice-hangul.png" width="200" alt="Doraji Taryeong jeongganbo with Hangul labels"></td>
    <td align="center"><img src="docs/assets/readme/practice-fingering.png" width="200" alt="Doraji Taryeong with fingering shown"></td>
  </tr>
  <tr>
    <td align="center">Choosing a piece</td>
    <td align="center">Hangul labels</td>
    <td align="center">Fingering</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/assets/readme/practice-play.gif" width="200" alt="Model performance playing while the current note is highlighted"></td>
    <td align="center"><img src="docs/assets/readme/practice-one-note.png" width="200" alt="Arirang one-note-at-a-time practice"></td>
    <td></td>
  </tr>
  <tr>
    <td align="center">Following the model performance</td>
    <td align="center">One note at a time</td>
    <td></td>
  </tr>
</table>

### 🥁 Jangdan metronome

Shows the piece's jangdan as spoken drum syllables (*gueum*) cell by cell, and lets you preview how it sounds. While practicing you can toggle the jangdan sound and the janggu-drum beat indicator, and change the tempo.

<table>
  <tr>
    <td align="center"><img src="docs/assets/readme/jangdan.png" width="220" alt="Semachi jangdan settings"></td>
    <td align="center"><img src="docs/assets/readme/jangdan-play.gif" width="300" alt="Beat moving during a Semachi jangdan preview"></td>
  </tr>
  <tr>
    <td align="center">Jangdan settings</td>
    <td align="center">Jangdan preview</td>
  </tr>
</table>

### 🎙 AI performance evaluation

Pick a piece and record yourself playing it; the server compares the recording with the reference score and scores it ([evaluation flow](#-performance-evaluation-flow)).

- 📊 **Total and per-category scores:** Pitch, rhythm and note duration are scored separately.
- ❌ **Mistakes:** Marked on the jeongganbo, split into pitch, rhythm, duration and not detected. In a saved record, tap a cell to replay your recording from that point.
- 🔁 **Section practice:** Repeat a suggested weak section or one you choose, re-evaluate just that section, and see how the number of wrong notes changes.
- 📈 **Compare with past takes:** Pick an earlier record to see the score change, the per-category differences, and where you went wrong in both takes.

<table>
  <tr>
    <td align="center"><img src="docs/assets/readme/eval-song.png" width="200" alt="Arirang piece info"></td>
    <td align="center"><img src="docs/assets/readme/eval-ready.png" width="200" alt="Getting ready to evaluate Arirang"></td>
    <td align="center"><img src="docs/assets/readme/eval-result.png" width="200" alt="Evaluation result for Doraji Taryeong: 89 points"></td>
    <td align="center"><img src="docs/assets/readme/eval-compare.png" width="200" alt="Comparison with a previous performance: 87 to 96 points"></td>
  </tr>
  <tr>
    <td align="center">Piece info</td>
    <td align="center">Ready to record</td>
    <td align="center">Evaluation result</td>
    <td align="center">Compare with a past take</td>
  </tr>
</table>

### 📈 Practice records

See your performance records grouped by piece, and use the **practice log** to check weekly and monthly practice time and session counts along with a practice calendar by date ([practice records](docs/specs/practice-records.md)).

<table>
  <tr>
    <td align="center"><img src="docs/assets/readme/records-list.png" width="220" alt="Practice records by piece"></td>
    <td align="center"><img src="docs/assets/readme/records-growth.png" width="220" alt="Practice log weekly chart and calendar"></td>
  </tr>
  <tr>
    <td align="center">Records by piece</td>
    <td align="center">Practice log</td>
  </tr>
</table>

### 🪈 Fingering charts

For each instrument, shows which holes to cover, leave open or half-cover for every pitch name in the low (*jeochwi*), middle (*pyeongchwi*) and high (*yeokchwi*) registers, and plays the basic note and its *yoseong* (vibrato) sound.

<img src="docs/assets/readme/fingering.png" width="220" alt="Danso fingering chart, middle register">

### 📖 How to read jeongganbo

For people seeing jeongganbo for the first time, a page-by-page guide with pictures and sound explains what jeongganbo is, the reading order, note length, pitch, and *sigimsae* (ornamentation).

<table>
  <tr>
    <td align="center"><img src="docs/assets/readme/reading-intro.png" width="200" alt="What is jeongganbo"></td>
    <td align="center"><img src="docs/assets/readme/reading-order.png" width="200" alt="Jeongganbo reading order"></td>
    <td align="center"><img src="docs/assets/readme/reading-sigimsae.png" width="200" alt="Sigimsae explanation"></td>
  </tr>
  <tr>
    <td align="center">What is jeongganbo</td>
    <td align="center">Reading order</td>
    <td align="center">Sigimsae</td>
  </tr>
</table>

### 📝 Adding and editing scores

Upload a jeongganbo or staff-notation score you already have and the app turns it into an editable jeongganbo draft; you can also copy a built-in piece into your own scores and edit it. For every saved score, the server generates a model-performance audio track used for practice and evaluation.

- 📥 **Score import:** Recognizes jeongganbo PDFs (text layer) and scanned photos, as well as staff-notation PDFs and images. Choose the score type and the instrument (plus the jangdan for jeongganbo), then upload the file ([score recognition](docs/specs/score-recognition.md), [jeongganbo scan](docs/specs/jeongganbo-scan-recognition.md)).
- ✏️ **Editing:** Transpose to fit the instrument's range, and edit pitch names and symbols, sigimsae, splitting and merging cells, jangdan, and tempo ([my scores](docs/specs/user-sheets.md), [section tempo](docs/specs/jeonggan-tempo-edit.md)).
- 🔊 **Audio for your scores:** Generate a model-performance track from a saved score, preview it, and practice with it ([audio flow](docs/specs/sheet-audio-app-flow.md)).

<table>
  <tr>
    <td align="center"><img src="docs/assets/readme/sheet-import.png" width="200" alt="Uploading a score"></td>
    <td align="center"><img src="docs/assets/readme/sheet-editor.png" width="200" alt="Score editor: transposing"></td>
    <td align="center"><img src="docs/assets/readme/sheet-editor-sigimsae.png" width="200" alt="Score editor: sigimsae"></td>
  </tr>
  <tr>
    <td align="center">Uploading a score</td>
    <td align="center">Transposing</td>
    <td align="center">Editing sigimsae</td>
  </tr>
</table>

> 💡 Detailed behavior and change history for other features are in the feature specs listed in the [document index](docs/README.md). The order of instrument expansion and the second-phase scope follow the project plan.

## 🔄 Performance evaluation flow

```text
Reference:  shared score data (jeongganbo) → note sequence
After play: app uploads the recording → backend validates and stores it (R2) → ai analysis API (pYIN pitch estimation → DTW alignment → per-note scoring)
            → backend stores the result → app polls the status and shows the score and per-note judgments
```

Requests, failure codes and limits are defined in the [analysis failure handling spec](docs/specs/practice-analysis-failure.md) and the [ai README](ai/README.md).

## 🛠 Tech stack

| Area | Technologies | Details |
| --- | --- | --- |
| 📱 Frontend | Kotlin Multiplatform, Compose Multiplatform, Ktor, Koin (Android · iOS · Web Wasm) | [frontend](frontend/README.md) |
| ⚙️ Backend | Kotlin, Spring Boot, Spring Security (OAuth2 Resource Server), MyBatis, Flyway, springdoc | [backend](backend/README.md) |
| 🧠 AI | Python 3.12, FastAPI, librosa (pYIN), DTW scoring / score recognition (OMR): Audiveris for staff notation, jeongganbo-generator for jeongganbo text layers, MALerLab jeongganbo-omr model for jeongganbo scans (PyTorch CPU · OpenCV) | [ai](ai/README.md) |
| 📊 Data | Shared score data, reference audio and catalog building, practice aggregation mart | [data](data/README.md) |
| 🗄 DB · storage | MySQL 8.4, Cloudflare R2 (recordings, audio, original score files) | [DB schema](docs/contracts/db-schema.md) |
| 🐳 Infra | Docker Compose, Nginx (TLS), Jenkins, Prometheus · Grafana, Mattermost health checks and alerts | [infra](infra/README.md) |
| 🤝 Collaboration | GitLab, Jira, Notion, Mattermost | [AGENTS.md](AGENTS.md) |
| ✍️ Tech blog | Hugo, GitHub Pages, automated Jenkins deployment (a separate `blog` branch, independent of `develop`) | https://team-edo.github.io |

## 🖥 Production setup

| Server | Role | Details |
| --- | --- | --- |
| edo1 | Production services: Nginx (web, API, TLS) → backend (blue-green) · ai · omr · playback · MySQL. Jenkins, Prometheus · Grafana | [production server docs](infra/runtime/README.md) |
| edo2 | Encrypted DB and config backups with isolated restore, MySQL read-only replica and standby environment, Mattermost health-check relay and status-change alerts | [infra docs guide](infra/README.md) |

- 🚀 Deployment: when changes are merged into `develop`, Jenkins deploys the backend automatically with blue-green; the web app is deployed with a manual job. For ai, omr and playback, Jenkins builds, checks and deploys the image automatically when that image's inputs change.
- 🏁 Merging into `main`, tagging and the demo freeze for the final presentation follow the [release procedure](infra/release/README.md); failing over from edo1 to edo2 follows the [failover runbook](infra/standby/failover-runbook.md).
- 📐 How the components connect, plus measured figures, are documented in the [system architecture](docs/knowledge/infra/system-architecture.md) and the [operations and quality evidence](docs/knowledge/infra/ops-quality-evidence.md).

## 🗂 Repository layout

```text
S15P31E102/
├── AGENTS.md     # Shared instructions for AI coding agents
├── CLAUDE.md     # Loads the shared instructions in Claude Code
├── frontend/     # KMP app (Android · iOS · Web)
├── backend/      # Song, score, practice, evaluation and account APIs
├── ai/           # Performance analysis API, score recognition (OMR) service
├── data/         # Score and audio data building, audio generator (playback), aggregation mart
├── infra/        # Production Compose · Nginx · Jenkins · backups · health checks · releases
├── docs/         # Specs, contracts, knowledge, decisions, work logs, README screenshots (assets/readme)
├── docker-compose.dev.yml · docker-compose.prod.yml   # Early backend · Nginx examples (production uses infra/runtime/compose.yml)
├── .env.dev.example · .env.prod.example               # Variable names and purposes for the examples above
└── .github/      # PR template
```

## 🌿 Branches

| Branch | Role |
| --- | --- |
| `develop` | Default and integration branch. Work branches are created from it and merged back into it, and it is the source for automatic production deployment. |
| `main` | Submission branch that reflects `develop` at presentation time. It also holds the `exec/` submission deliverables that are not on `develop`. |
| `blog` | Tech blog posts and settings. Because it is not service code, it shares no history with `develop`; see the README on the `blog` branch for how to write posts. |

Each work folder has its own `AGENTS.md` and a `CLAUDE.md` that loads it. `data/raw/`, `data/processed/`, `ai/data/` and `ai/models/` are excluded from Git; source files and small verification samples live in separate tracked paths.

## ✅ Running and verification

Run and verification commands, and the environments they need, are documented in each area's README.

- During development, run the tests related to the area you changed; when you finish, run the required checks and regression tests for every affected area.
- Model inference, real-device and large-audio verification are kept separate from the fast default checks and their run conditions. Any verification a change requires is done before merging.
- The pipeline sources run by the production Jenkins jobs are in `infra/jenkins/` ([production server docs](infra/runtime/README.md#jenkins)).
- Relative links in the docs are checked with `python3 -B infra/scripts/check-markdown-links.py`.

## 🤝 Collaboration rules

Jira tasks, branches and merge requests follow the `Jira·Git·MR` section of the [root AGENTS.md](AGENTS.md). The `Task 단위` (task scope) and `커밋 규칙` (commit rules) sections, which define how work is split and the shared branch and commit types, are maintained as drafts pending team agreement.

## 🤖 AI tooling

- Jira work goes through the connected MCP server. Per-member setup and example requests are in the [Jira MCP guide](docs/knowledge/tooling/jira-mcp.md).
- COCO is used at the release pinned in the `COCO` section of the [root AGENTS.md](AGENTS.md).
- By team default, members pick the skill they need and run it as a command; no fixed sequence of steps is enforced.
- Automatic skill selection from natural language applies only when an individual has explicitly enabled it.
- Each tool has its own command syntax, for example `$coco-build` in Codex and `/coco-build` in Claude Code.
- COCO update notifications, QA app downloads and server connections use the [Eolssu Updates app](infra/tool-updates/README.md).
- Shared rules are in the [root AGENTS.md](AGENTS.md) and area rules are in each folder's `AGENTS.md`; `CLAUDE.md` loads the same instructions.
- Even research or learning without code changes is recorded as knowledge, experiments or decisions under the [recording guidelines](docs/README.md) when it produces results the team can reuse.

## 🔐 Environment variables and secrets

Credentials, private keys and real environment variable values are never committed. Example files contain only names and purposes; production values are injected from the server's environment files and Jenkins Credentials ([production server docs](infra/runtime/README.md)).

## 🔗 Related documents

- [Repository document index](docs/README.md)
- [Infra run and operations guide](infra/README.md)
- [Project plan](https://app.notion.com/p/3ffa0252aa4580a5a16cc55beadea3ba) (Korean)
- [Team Jira and Git rules](https://app.notion.com/p/Jira-Git-af8a0252aa45823e9cbf8131a9ac7734) (Korean)

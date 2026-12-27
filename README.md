# ⚛️ NERA: Nuclear Energy Research Agent

[![Android Studio](https://img.shields.io/badge/Android%20Studio-2024.2.1-green.svg)](https://developer.android.com/studio)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-blue.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2024.10.01-brightgreen.svg)](https://developer.android.com/jetpack/compose)
[![Sentry Observability](https://img.shields.io/badge/Sentry-Android%207.14.0-purple.svg)](https://sentry.io)
[![License: AGPL v3](https://img.shields.io/badge/License-AGPL%20v3-blue.svg)](https://www.gnu.org/licenses/agpl-3.0)

**NERA (Nuclear Energy Research Agent)** is an enterprise-grade, autonomous AI research platform and technical domain intelligence workspace built for nuclear engineers, energy policy analysts, utility developers, and nuclear regulatory auditors (e.g., BAPETEN, US NRC, IAEA, UK ONR).

NERA automates multi-step scientific literature discovery, evidence extraction, citation synthesis, regulatory safety report drafting, and economic feasibility modeling, backed by real-time observable Sentry AI telemetry and offline AES-256 GCM encrypted data vaults.

---

## 📋 Table of Contents

- [1. Executive Overview](#1-executive-overview)
  - [Business Problem Statement](#business-problem-statement)
  - [Strategic Objectives](#strategic-objectives)
  - [Target Users & Primary Use Cases](#target-users--primary-use-cases)
  - [Project Category Classification](#project-category-classification)
  - [Key Features & Business Value](#key-features--business-value)
- [2. User Experience & Visual Interface](#2-user-experience--visual-interface)
  - [Secure Authentication](#1-secure-authentication--login)
  - [Intelligence Workspace Dashboard](#2-intelligence-workspace-dashboard)
  - [Multi-Region Autonomous Session Setup](#3-multi-region-autonomous-session-setup)
  - [Session Brief & Pipeline Progress Stepper](#4-session-brief--pipeline-progress-stepper)
  - [Executive Research Reports & Audio Briefing Assistant](#5-executive-research-reports--audio-briefing-assistant)
  - [Observable Sentry Agent Distributed Traces](#6-observable-sentry-agent-distributed-traces)
  - [SMR Readiness Index Calculator](#7-smr-readiness-index-calculator)
  - [Categorized Tool Registry Drawer](#8-categorized-tool-registry-drawer)
  - [LCOE Financial Calculator & Sensitivity Heatmap](#9-lcoe-financial-calculator--sensitivity-heatmap)
  - [Multi-Axis Radar Session Differential Matrix](#10-multi-axis-radar-session-differential-matrix)
- [3. Architecture & Technical Design](#3-architecture--technical-design)
  - [High-Level System Architecture](#high-level-system-architecture)
  - [Detailed End-to-End Data Flow](#detailed-end-to-end-data-flow)
- [4. Technology Stack](#4-technology-stack)
- [5. Repository Structure](#5-repository-structure)
- [6. Environment Configuration](#6-environment-configuration)
- [7. Local Development & Installation](#7-local-development--installation)
  - [Prerequisites](#prerequisites)
  - [Installation & Build](#installation--build)
  - [Executing Unit Tests](#executing-unit-tests)
- [8. Deployment & CI/CD Pipeline](#8-deployment--cicd-pipeline)
- [9. Security & Compliance](#9-security--compliance)
- [10. Troubleshooting & FAQ](#10-troubleshooting--faq)
- [11. Contribution Guidelines](#11-contribution-guidelines)
- [12. License](#12-license)

---

## 1. Executive Overview

### Business Problem Statement
Nuclear energy development and Small Modular Reactor (SMR) deployment require multi-disciplinary evaluation spanning thermal hydraulics, reactor physics, grid stability, regulatory licensing roadmaps, waste management, and project financing. 

Traditional research workflows suffer from:
1. **Fragmented Data Sources**: Scientific papers, IAEA technical documents, and regional regulations are siloed across disparate repositories.
2. **Ambiguity & Discrepancies**: Conflicting First-of-a-Kind (FOAK) vs. Nth-of-a-Kind (NOAK) cost estimates create uncertainty for utility investors.
3. **Black-Box AI Limitations**: Off-the-shelf AI models lack verifiable source citations, domain-specific calculators, and observable agent execution traces.

### Strategic Objectives
- **Automate Complex Research**: Decompose high-level queries into structured task execution graphs (`Planning` ➔ `Discovery` ➔ `Synthesis` ➔ `Report Generation`).
- **Provide Quantitative Domain Tools**: Equip engineers with 30+ specialized calculators (SMR Readiness, LCOE, Decay Heat, RPV Embrittlement, Subchannel Flow).
- **Ensure Full Observability**: Integrate **Sentry Android APM** to record token usage, span latency, and tool failure recoveries.

### Target Users & Primary Use Cases
- **Nuclear Thermal-Hydraulic Engineers**: Analyze localized fuel assembly heat flux, Departure from Nucleate Boiling (DNB) margins, and coolant velocity.
- **Energy Policy Analysts & Government Ministries**: Evaluate national SMR readiness scores, regional licensing lead times, and carbon tax sensitivity.
- **Utility Project Developers & Financial Analysts**: Model Debt Service Coverage Ratios (DSCR), WACC %, PPA revenues, and 2D LCOE sensitivity heatmaps.
- **Regulatory Safety Auditors (BAPETEN / US NRC / IAEA)**: Audit preliminary Safety Analysis Report (SAR) chapters and IAEA Additional Protocol safeguards compliance.

### Project Category Classification
- **Domain**: Nuclear Energy Engineering, Sustainable Power Systems, AI Telemetry.
- **Application Type**: Native Android Application (Jetpack Compose).
- **Architecture Pattern**: MVVM + Clean Architecture + Layered Repositories.

### Key Features & Business Value
- **Autonomous Multi-Step Agent**: Dispatches background research jobs via Android `WorkManager` with push notifications (`POST_NOTIFICATIONS`).
- **Observable Sentry Tracing**: W3C distributed trace context propagation (`sentry-trace` & `baggage` headers).
- **Offline AES-256 GCM Literature Vault**: Biometrically secured local document storage.

---

## 2. User Experience & Visual Interface

### 1. Secure Authentication & Login
Bcrypt-hashed user authentication with DataStore preference persistence and JWT session handling.

![Authentication & Login](docs/screenshots/login-screen.png)

---

### 2. Intelligence Workspace Dashboard
Central workspace featuring a 28+ tool shortcut carousel, category filter chips, real-time research change feed, and header quick-action triggers.

![Intelligence Workspace Dashboard](docs/screenshots/workspace-dashboard.png)

---

### 3. Multi-Region Autonomous Session Setup
Configure research sessions across international target jurisdictions (*Global*, *Southeast Asia*, *Indonesia*, *Europe*, *North America*) with customizable source limits and language parameters.

![Create Research Session](docs/screenshots/create-research-session.png)

---

### 4. Session Brief & Pipeline Progress Stepper
Track agent progress via an animated 4-stage pipeline stepper (*Planning* ➔ *Discovery* ➔ *Synthesis* ➔ *Report Generation*), accompanied by token usage counters and evidence conflict detection.

![Research Session Brief](docs/screenshots/research-session-detail.png)

---

### 5. Executive Research Reports & Audio Briefing Assistant
Synthesized markdown reports with automated quality scoring, interactive claim verification, BibTeX references, and a hands-free Text-To-Speech (TTS) audio briefing player.

![Executive Research Report](docs/screenshots/executive-research-report.png)

---

### 6. Observable Sentry Agent Distributed Traces
Real-time Sentry telemetry displaying before & after optimization cards, live efficiency metrics (100% success rate), prompt-vs-completion token flamegraphs, and span timelines.

![Sentry Agent Tracing](docs/screenshots/sentry-agent-tracing.png)

---

### 7. SMR Readiness Index Calculator
Assess national nuclear deployment readiness across 5 critical dimensions (*Regulatory*, *Grid*, *Human Capital*, *Financing*, *Public Acceptance*) rendered on a Jetpack Compose Canvas arc gauge.

![SMR Readiness Index Calculator](docs/screenshots/smr-readiness-calculator.png)

---

### 8. Categorized Tool Registry Drawer
Explore 28+ specialized domain tools organized into 4 distinct domains (*Reactor Engineering*, *Energy Economics*, *Regulatory & Waste*, *AI Observability*) with instant search filtering.

![Categorized Tool Registry Drawer](docs/screenshots/tool-registry-drawer.png)

---

### 9. LCOE Financial Calculator & Sensitivity Heatmap
Financial energy cost estimator ($/MWh) paired with a 2D CapEx-vs-WACC LCOE sensitivity matrix.

![LCOE Financial Calculator & Sensitivity Heatmap](docs/screenshots/lcoe-sensitivity-heatmap.png)

---

### 10. Multi-Axis Radar Session Differential Matrix
Compare numerical trade-offs (LCOE, CapEx, licensing lead times, HALEU enrichment levels) across research sessions using Jetpack Compose radar polygons and diff matrices.

![Multi-Axis Radar Session Diff](docs/screenshots/session-diff-matrix.png)

---

## 3. Architecture & Technical Design

### High-Level System Architecture

```mermaid
graph TD
    subgraph UI_Layer [Android Presentation Layer - Jetpack Compose]
        A[MainActivity] --> B[NeraNavHost Navigation]
        B --> C[HomeScreen & Workspace]
        B --> D[ResearchDetailScreen]
        B --> E[ReportDetailScreen]
        B --> F[SentryTraceScreen]
        B --> G[Domain Calculators & Visualizers]
    end

    subgraph ViewModel_Layer [State Management & ViewModel Layer]
        C --> C_VM[ResearchViewModel]
        D --> D_VM[ResearchViewModel]
        E --> E_VM[ReportViewModel]
        F --> F_VM[SentryTraceViewModel]
        G --> G_VM[Specialized ViewModels]
    end

    subgraph Data_Layer [Domain, Data & Repository Layer]
        C_VM & D_VM & E_VM --> Repo[ResearchRepository]
        F_VM --> SentryRepo[SentryTraceRepository]
        Repo --> Local[DataStore & Room Local Storage]
        Repo --> Remote[ApiClient & Retrofit]
    end

    subgraph External_Services [Backend Infrastructure & Telemetry]
        Remote -->|HTTPS / REST API| SpringBoot[Spring Boot Backend]
        SpringBoot -->|MySQL 8.0| DB[(MySQL Database - DATABASE.md)]
        Remote -->|Telemetry Spans| Sentry[Sentry Android APM]
    end
```

#### System Component Responsibilities
- **Presentation Layer**: Built purely in **Jetpack Compose** using Material 3, incorporating responsive layout carousels, custom Canvas visualizers, and animated progress steppers.
- **ViewModel Layer**: Manages immutable UI state flows (`StateFlow`), exposing user actions to underlying use cases.
- **Data Layer**: Implements repository pattern for offline-first caching via **DataStore** preferences and **EncryptedFile** local storage.
- **External Integration**: Connects via **Retrofit 2** and **OkHttp 4** to MySQL backend endpoints defined in [`docs/DATABASE.md`](docs/DATABASE.md), while logging distributed spans to **Sentry**.

---

### Detailed End-to-End Data Flow

```mermaid
sequenceDiagram
    autonumber
    actor User as Researcher / User
    participant UI as Jetpack Compose UI
    participant VM as ResearchViewModel
    participant Repo as ResearchRepository
    participant Client as ApiClient & OkHttp
    participant Sentry as Sentry APM SDK
    participant API as Spring Boot REST API
    participant DB as MySQL Database

    User->>UI: Input Research Question & Tap 'Launch Agent'
    UI->>VM: triggerAgentRun(sessionUuid)
    VM->>Repo: startAgentRun(sessionUuid)
    Repo->>Client: getApiService().startAgentRun(sessionUuid)
    Client->>Sentry: Inject sentry-trace & baggage headers
    Client->>API: POST /api/v1/research-sessions/{uuid}/start-agent
    API->>DB: INSERT INTO agent_runs & agent_tasks
    DB-->>API: Return Generated Execution Graph
    API-->>Client: 200 OK (AgentRun DTO)
    Client-->>Repo: Result.success(AgentRun)
    Repo-->>VM: Update detailState -> Success
    VM-->>UI: Render Animated Pipeline Stepper
    Sentry->>Sentry: Record Task Span Latency & Token Usage
```

---

## 4. Technology Stack

| Category | Technology | Logo / Icon | Description & Usage |
| :--- | :--- | :---: | :--- |
| **Frontend Framework** | **Kotlin 2.0.21** | 🅺 | Primary programming language for native Android development. |
| **UI Engine** | **Jetpack Compose** | 🎨 | Declarative UI toolkit with Material 3 design components & Canvas graphics. |
| **Architecture** | **MVVM + Clean Architecture** | 🏗️ | Decoupled presentation, domain, and data layers with `StateFlow`. |
| **Network Client** | **Retrofit 2 & OkHttp 4** | 🌐 | REST API client with logging, timeout configuration, and header injection. |
| **Local Persistence** | **Jetpack DataStore** | 💾 | Key-value preferences storage for auth tokens and theme settings. |
| **Encryption** | **EncryptedFile (Security-Crypto)** | 🔒 | Hardware-backed AES-256 GCM encryption for offline research vaults. |
| **Observability** | **Sentry Android SDK 7.14.0** | ⚡ | APM, distributed tracing, token flamegraph visualization, and error logging. |
| **Database** | **MySQL 8.0+** | 🐬 | Relational schema holding users, sessions, runs, tasks, and reports. |
| **Background Jobs** | **Android WorkManager** | ⚙️ | Asynchronous background execution runner with push notifications. |
| **Unit Testing** | **JUnit 4 & MockK** | 🧪 | Unit testing framework for repositories, viewmodels, and use cases. |

---

## 5. Repository Structure

```
nerai/
├── app/
│   ├── build.gradle.kts                      # Module build configuration & dependencies
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml           # Application permissions & activity definitions
│       │   └── java/com/nera/nerai/
│       │       ├── NeraApp.kt                # Application subclass & Sentry APM initializer
│       │       ├── MainActivity.kt           # Single activity entry point
│       │       ├── data/
│       │       │   ├── export/               # PDF & HTML executive briefing exporter
│       │       │   ├── local/                # Jetpack DataStore preferences
│       │       │   ├── model/                # Data Transfer Objects (10 ERD tables)
│       │       │   ├── network/              # Retrofit API interface & OkHttp client
│       │       │   ├── repository/           # Repository implementations
│       │       │   └── voice/                # Android Text-To-Speech (TTS) helper
│       │       ├── domain/
│       │       │   ├── model/                # Domain models & performance evaluations
│       │       │   └── usecase/              # Business logic use cases
│       │       └── ui/
│       │           ├── components/           # Reusable Compose cards, chips, & drawers
│       │           ├── navigation/           # Screen route definitions & NeraNavHost
│       │           ├── screens/              # 30+ Jetpack Compose screens
│       │           ├── theme/                # Light/Dark color palettes & typography
│       │           └── viewmodel/            # ViewModels & UI state flows
│       └── test/                             # JUnit 4 unit tests
├── docs/
│   ├── DATABASE.md                           # Complete MySQL 8.0 DDL & ERD specification
│   ├── PROJECT.md                            # Comprehensive project overview & failure spec
│   └── screenshots/                          # 10 production screenshots
├── .env.example                              # Enterprise environment configuration template
├── build.gradle.kts                          # Top-level build configuration
└── README.md                                 # Developer-focused project documentation
```

---

## 6. Environment Configuration

Copy the template `.env.example` file to configure local development environment variables:

```bash
cp .env.example .env
```

### `.env.example` Reference Template

```ini
# REST API Endpoint (Default Android Emulator Host)
NERA_API_BASE_URL=http://10.0.2.2:8080/

# Database Settings (Spring Boot Backend)
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/nera_db?useSSL=false&serverTimezone=UTC
SPRING_DATASOURCE_USERNAME=nera_user
SPRING_DATASOURCE_PASSWORD=your_secure_password_here

# Sentry APM DSN Key
SENTRY_DSN=YOUR_SENTRY_DSN_HERE
SENTRY_ENVIRONMENT=development
SENTRY_TRACES_SAMPLE_RATE=1.0

# OpenAI API Settings
OPENAI_API_KEY=sk-proj-YOUR_API_KEY_HERE
OPENAI_MODEL_NAME=gpt-6
```

---

## 7. Local Development & Installation

### Prerequisites
- **Android Studio**: 2024.2.1 (Ladybug) or newer.
- **JDK**: Java 17.
- **Android SDK**: API 34 (Android 14).
- **Gradle**: 8.7.

### Installation & Build Steps

1. **Clone Repository**:
   ```bash
   git clone https://github.com/user/nerai.git
   cd nerai
   ```

2. **Assemble Debug Build**:
   ```bash
   ./gradlew :app:assembleDebug
   ```

3. **Deploy to Connected Device / Emulator**:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

### Executing Unit Tests

```bash
./gradlew :app:testDebugUnitTest
```

Expected output: `9 passed, 0 skipped, 0 failed`.

---

## 8. Deployment & CI/CD Pipeline

The project incorporates automated testing and compilation workflows:

```mermaid
graph LR
    Push[Git Commit / Push] --> Lint[Kotlin Linter & Checkstyle]
    Lint --> Test[Run JUnit Unit Tests]
    Test --> Build[Assemble Debug APK]
    Build --> Deploy[Deploy to Emulator / TestTrack]
```

- **Build Output**: `app/build/outputs/apk/debug/app-debug.apk`.
- **Target Platform**: Android API 26+ (Android 8.0 to Android 15).

---

## 9. Security & Compliance

- **Authentication**: Bcrypt password hashing (`$2b$12$...`) and OAuth2 Bearer token headers.
- **Network Security**: TLS/HTTPS enforcement for external domains; local HTTP permitted exclusively for `10.0.2.2` emulator host testing.
- **Data Vault**: Hardware-backed **AES-256 GCM** encryption via Android `EncryptedFile` API.
- **IAEA Compliance**: Regulatory checklist validation against IAEA Safety Standards SSG-16 and Nuclear Security Series No. 33-G.

---

## 10. Troubleshooting & FAQ

### FAQ & Common Issues

#### Q: The app shows `Failed to load research sessions` on startup.
**A**: Ensure your backend Spring Boot service is running on `http://localhost:8080`. When running on the Android Emulator, the app automatically routes requests to `10.0.2.2:8080`.

#### Q: How do I test the Sentry Error Recovery Sandbox?
**A**: Navigate to `Fault Sandbox` from the workspace carousel or tool drawer to simulate Section 6.2 failure modes (*404 Timeouts*, *Query Loops*, *Token Spikes*).

#### Q: How do I enable hands-free audio briefings?
**A**: Open any published report and tap **Listen to Audio Briefing**. The app utilizes Android's native Text-To-Speech engine.

---

## 11. Contribution Guidelines

We welcome open-source contributions to NERA!

1. **Fork the Repository**.
2. **Create a Feature Branch**:
   ```bash
   git checkout -b feature/smr-coolant-analyzer
   ```
3. **Commit Changes**: Maintain conventional commit messages.
4. **Run Unit Tests**: Ensure `./gradlew :app:testDebugUnitTest` passes cleanly.
5. **Open a Pull Request**.

---

## 12. License

This project is licensed under the **GNU Affero General Public License v3.0 (AGPL-3.0)**.

```
NERA: Nuclear Energy Research Agent
Copyright (C) 2026 NERA Contributors

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU Affero General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
GNU Affero General Public License for more details.
```

See the [`LICENSE`](LICENSE) file for full license terms.

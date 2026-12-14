# NextZenOrbit Android Application

Native Android client for **NextZenOrbit**, built in **Java** using **XML layouts**, **Clean Architecture**, and **MVVM**.

---

## Current Project Baseline

- **Package / Application ID:** `com.nextzenorbit.app`
- **Language:** Java (`sourceCompatibility` & `targetCompatibility` = Java 11)
- **UI Toolkit:** Android XML Layouts + Material Components (no Jetpack Compose)
- **Build System:** Gradle Kotlin DSL (`build.gradle.kts`, `gradle/libs.versions.toml`)
- **Android Gradle Plugin (AGP):** `9.5.3`
- **Gradle Wrapper:** `9.6.0`
- **SDK Levels:** `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`
- **Release Optimization:** R8 enabled via `optimization { enable = true }` and `app/src/main/keepRules/rules.keep`

---

## Architecture Overview

The codebase follows **Clean Architecture + MVVM** with a **feature-first** presentation layout designed for future Gradle multi-module extraction.

### Dependency Direction

```text
feature/*  ──▶  domain  ◀──  data
    │             ▲           │
    ▼             │           ▼
  shared          └──────── core
```

- **`domain`** is the inner core of business logic. It contains pure Java domain models, repository interfaces (contracts), and single-responsibility use cases. It must remain independent of Android framework classes (`Context`, `View`, `Bundle`, etc.) and data-layer implementation details.
- **`data`** implements `domain/repository` contracts, coordinates remote APIs and local persistence, and maps DTOs/entities to domain models. Nothing outside `data` (except DI bindings) should reference DTOs or Room entities directly.
- **`feature`** holds presentation screens organized by user feature (`splash`, `auth`, `dashboard`, `resume`, `jobs`, `profile`, `settings`). Each feature uses XML + View Binding (`ui`), `ViewModel` + `LiveData` (`viewmodel`), explicit UI state (`state` with loading/success/empty/error), and `RecyclerView` adapters (`adapter`) where applicable. Business logic is never placed inside Activities or Fragments.
- **`shared`** contains reusable UI components, dialogs, adapters, and common UI state wrappers shared across features.
- **`core`** provides cross-cutting infrastructure (networking, security, session management, database setup, DI modules, navigation helpers, logging, configuration, and utilities).

---

## Package Responsibilities

### `app/src/main/java/com/nextzenorbit/app/`

| Package | Responsibility |
| :--- | :--- |
| `core/base` | Thin shared base abstractions (prefer composition over inheritance) |
| `core/common` | Cross-layer result/resource wrappers and shared primitives |
| `core/constants` | Compile-time constants, bundle/preference keys (never secrets) |
| `core/config` | Environment & `BuildConfig` accessors (API base URLs, timeouts, flags) |
| `core/di` | Hilt dependency injection modules |
| `core/network/interceptor` | OkHttp interceptors (auth headers, safe logging, connectivity/headers) |
| `core/network/authenticator` | OkHttp token refresh `Authenticator` |
| `core/network/error` | Centralized HTTP/network exception and error-body mapping |
| `core/database/dao` | Room Data Access Objects |
| `core/database/entity` | Room database `@Entity` definitions |
| `core/security` | Android Keystore-backed encryption and secure storage helpers |
| `core/session` | Active user session state and token lifecycle coordination |
| `core/navigation` | Navigation Component helpers and deep-link routing abstractions |
| `core/logging` | Release-safe logger (redacts tokens, passwords, and PII) |
| `core/utils` | Stateless pure-Java and Android utility helpers |
| `data/remote/api` | Retrofit service interfaces |
| `data/remote/dto/request` | Outgoing API request payloads |
| `data/remote/dto/response` | Incoming API response payloads |
| `data/remote/datasource` | Remote data source wrappers around Retrofit services |
| `data/local/datasource` | Local data source wrappers around Room DAOs |
| `data/local/preferences` | Preferences / encrypted settings wrappers |
| `data/mapper` | Mappers converting DTOs & Room entities to/from domain models |
| `data/repository` | Implementations of `domain/repository` interfaces |
| `domain/model` | Pure Java business models |
| `domain/repository` | Repository contracts (interfaces) |
| `domain/usecase/*` | Feature-scoped use cases (`auth`, `resume`, `jobs`, `profile`) |
| `feature/splash/*` | App launch routing (`ui`, `viewmodel`) |
| `feature/auth/*` | Authentication & Credential Manager flows (`ui`, `viewmodel`, `state`) |
| `feature/dashboard/*` | Home overview (`ui`, `viewmodel`, `adapter`, `state`) |
| `feature/resume/*` | AI Resume Builder (`ui`, `viewmodel`, `adapter`, `state`) |
| `feature/jobs/*` | Job Tracking (`ui`, `viewmodel`, `adapter`, `state`) |
| `feature/profile/*` | User Profile (`ui`, `viewmodel`, `state`) |
| `feature/settings/*` | App Settings (`ui`, `viewmodel`) |
| `shared/ui/*` | Reusable `components`, `dialog`, and `adapter` implementations |
| `shared/state` | Shared UI state representations (Loading, Success, Empty, Error) |

---

## Android Resource Structure (`app/src/main/res/`)

- `anim/` — View tween animations
- `animator/` — Property animators
- `color/` — Color state lists
- `drawable/` — Vector drawables, shapes, icons
- `font/` — Custom font families
- `layout/` — Activity, Fragment, Dialog, and item row XML layouts
- `menu/` — Toolbar and bottom navigation menus
- `mipmap-*/` — Launcher icons
- `navigation/` — Jetpack Navigation Component graphs
- `values/` — `colors.xml`, `strings.xml`, `themes.xml`, `styles.xml`, `dimens.xml`
- `values-night/` — Dark theme overrides (`themes.xml`)
- `xml/` — Backup, data extraction, network security, and FileProvider configs

---

## Naming Conventions

### Java Classes
- **Activities / Fragments:** `<Feature>Activity.java`, `<Feature>Fragment.java` (e.g., `LoginFragment.java`)
- **ViewModels:** `<Feature>ViewModel.java` (e.g., `JobsViewModel.java`)
- **UI State:** `<Feature>UiState.java`
- **Adapters / ViewHolders:** `<Item>Adapter.java`, `<Item>ViewHolder.java`
- **Use Cases:** `<Verb><Noun>UseCase.java` (e.g., `GetSavedJobsUseCase.java`)
- **Repositories:** `<Domain>Repository.java` (interface in `domain`), `<Domain>RepositoryImpl.java` (in `data`)
- **Data Sources:** `<Domain>RemoteDataSource.java`, `<Domain>LocalDataSource.java`
- **DTOs / Entities / Mappers:** `<Name>RequestDto.java`, `<Name>ResponseDto.java`, `<Name>Entity.java`, `<Name>Mapper.java`

### XML Resources
- **Layouts:** `activity_<name>.xml`, `fragment_<name>.xml`, `dialog_<name>.xml`, `item_<name>.xml`, `view_<name>.xml`
- **Menus / Navigation:** `menu_<name>.xml`, `nav_<name>.xml`
- **Drawables:** `ic_<name>.xml`, `bg_<name>.xml`
- **IDs:** `snake_case` prefixed by widget role where helpful (e.g., `btn_submit`, `rv_jobs`, `tv_title`)

### Tests
- **Unit Tests (`app/src/test/java/...`):** `<ClassUnderTest>Test.java` (JUnit + Mockito)
- **Instrumented / UI Tests (`app/src/androidTest/java/...`):** `<ClassUnderTest>InstrumentedTest.java` or `<Screen>UiTest.java` (Espresso, Room in-memory tests)

---

## Git & Empty Directories

Git does not track empty directories.
- Leaf Java source and test directories include `.gitkeep` placeholders so the package structure is preserved in version control. Remove a directory's `.gitkeep` once real `.java` source files are added to it.
- Empty `res/` directories (`anim/`, `animator/`, `color/`, `font/`, `menu/`, `navigation/`) intentionally do **not** contain `.gitkeep` files, because Android's resource compiler (AAPT2) expects valid resource files inside `res/` subdirectories. Those directories will be tracked by Git once actual XML resources are added.

---

## Planned Development Phases

Dependencies will be introduced incrementally per phase rather than upfront:

1. **Phase 1 — Build & Core Infrastructure:** Enable View Binding, configure `debug`/`release` `BuildConfig` environments, add Hilt, Retrofit/OkHttp/Gson, `network_security_config.xml`, centralized error handling, safe logging, and `shared/state` UI state wrappers.
2. **Phase 2 — Security, Session & Auth:** Implement Keystore-backed token storage, session manager, token refresh authenticator, splash routing, login/signup flows, and Credential Manager integration.
3. **Phase 3 — Local Persistence & Navigation:** Add Room database, Navigation Component graph, bottom navigation/shell, and core offline caching.
4. **Phase 4 — Feature Modules:** Implement Dashboard, AI Resume Builder, Job Tracking, User Profile, and Settings with unit and UI test coverage.
5. **Phase 5 — Hardening & Release Readiness:** Tune R8 keep rules, accessibility, localization, dark/light theme polish, WorkManager sync tasks (if needed), and release verification.

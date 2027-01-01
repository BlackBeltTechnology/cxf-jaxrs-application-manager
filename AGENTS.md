# CXF JAX-RS Application Manager - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/cxf-jaxrs-application-manager
**License:** Apache License 2.0
**Java Version:** 17
**Build System:** Maven with Maven Wrapper (`./mvnw`)

1. Manages the lifecycle of JAX-RS applications in OSGi environments using Apache CXF as the underlying JAX-RS implementation
2. Dynamically discovers and tracks `jakarta.ws.rs.core.Application` services via OSGi ServiceTrackers, automatically exposing them as RESTful endpoints
3. Provides a provider management system (global, shared, and application-specific) with OSGi LDAP filter-based assignment
4. Includes a configuration-driven `BasicApplication` DS component for defining JAX-RS applications without custom code
5. Ships built-in providers (Jackson JSON, ISO8601 date parsing) and interceptors (request tracing via exchange IDs)

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Directory Structure

```
cxf-jaxrs-application-manager/
├── src/main/java/hu/blackbelt/jaxrs/   # Core source code
│   ├── application/                     # BasicApplication DS component
│   ├── interceptors/                    # CXF interceptors (ExchangeId)
│   ├── osgi/                            # OSGi integration of CXF (removed in CXF 4)
│   └── providers/                       # JAX-RS providers (Jackson, date handling)
├── examples/echo/                       # Example JAX-RS resource with OSGi configs
├── .github/workflows/                   # GitHub Actions CI/CD
├── .vscode/                             # VS Code settings
├── .zed/                                # Zed editor settings
└── openspec/                            # OpenSpec configuration
```

## Core Modules

This is a single-module project (packaging: `bundle`). The source is organized into five packages:

| Package | Purpose |
|---------|---------|
| `hu.blackbelt.jaxrs` | Core management: `ApplicationManager` (coordinator), `ApplicationStore` (app lifecycle), `SharedProviderStore` (global/shared providers), `ServerManager` (interface), `CxfServerManager` (CXF implementation), `CxfContext` (bus/interceptor config) |
| `hu.blackbelt.jaxrs.application` | `BasicApplication` — configuration-driven JAX-RS Application DS component that tracks resources via OSGi filters |
| `hu.blackbelt.jaxrs.providers` | `JacksonProvider` (JSON marshalling), `ExtendedObjectMapperProvider` (pre-configured ObjectMapper), `ISO8601DateParamHandler` (date parameter parsing) |
| `hu.blackbelt.jaxrs.interceptors` | `ExchangeIdDecorator` (IN interceptor, sets MDC exchange ID), `ExchangeIdResponseWriter` (OUT interceptor, writes X-Exchange-Id header) |
| `hu.blackbelt.jaxrs.osgi` | OSGi integration that CXF removed in version 4, mostly copied from CXF 3.6 (not exported): `CxfOsgiActivator` (bundle activator), `CXFExtensionBundleListener` (bus extensions of other bundles), `HttpServiceTrackerCust` + `ServletExporter` (CXF servlet, configuration `org.apache.cxf.osgi`), `BundleDelegatingClassLoader` |

## Technology Stack

### Core Technologies
- **Apache CXF 4.2.5** — JAX-RS frontend (`cxf-rt-frontend-jaxrs`), logging feature (`cxf-rt-features-logging`), metrics feature (`cxf-rt-features-metrics`)
- **OSGi 6.0.0** — `osgi.core`, `osgi.cmpn` (compendium services)
- **OSGi Declarative Services 1.3.0** — component annotations, metatype annotations
- **Jackson 2.17.2** — `jackson-jakarta-rs-json-provider`, `jackson-module-jakarta-xmlbind-annotations`, `jackson-datatype-jsr310`, `jackson-datatype-jdk8`, `jackson-datatype-jsr353`, `jackson-module-parameter-names` (all optional)
- **Lombok 1.18.48** — compile-time code generation (provided scope)
- **Jakarta Servlet 6.1**, **Pax Web 11.1** — HTTP service that publishes the CXF servlet (provided scope)
- **SLF4J 1.7.25** — logging facade

### Build & Quality
- **Maven Wrapper** (`./mvnw`) — no global Maven installation required
- **maven-bundle-plugin 6.0.0** — OSGi bundle manifest generation, DS/metatype annotation processing
- **flatten-maven-plugin 1.1.0** — CI-friendly `${revision}` version resolution
- **JUnit 4.12** — test framework
- **JaCoCo 0.8.16** — code coverage reporting
- **SonarQube 3.9.1** — static analysis plugin
- **gitflow-maven-plugin 1.9.0** — GitFlow release management

## Build Commands

```bash
./mvnw clean install              # Full build (compile, test, package, install)
./mvnw clean test                 # Run tests only
./mvnw clean install -DskipTests  # Build without tests
./mvnw clean verify               # Build with coverage report (JaCoCo)
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `sign-artifacts` | Signs artifacts using `sign-maven-plugin` for release publishing |
| `release-central` | Deploys to Maven Central via Sonatype OSSRH (`oss.sonatype.org`) |
| `release-judong` | Deploys to internal Judo.technology Nexus (`nexus.judo.technology`) |
| `release-dummy` | Deploys to local filesystem `/tmp/` for testing |
| `generate-github-asciidoc-diagrams` | Generates diagram images from AsciiDoc using AsciidoctorJ + PlantUML |
| `update-source-code-license` | Updates Apache 2.0 license headers in source files |

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Maven build configuration, dependency management, profile definitions |
| `logback-test.xml` | Logback configuration for test execution |
| `examples/echo/*.cfg` | Sample OSGi Configuration Admin files for BasicApplication, CxfContext, and CxfServerManager |
| `.github/workflows/` | GitHub Actions CI/CD pipeline definitions |

## Development Environment

**Required:**
- Java 21 JDK (the build targets Java 17 bytecode)
- Maven 3.x+ (or use the included `./mvnw` wrapper)
- Apache Karaf >= 4.5.1 (for runtime deployment and testing)

**Karaf setup for deployment:**
```shell
feature:install scr
```
CXF 4 has no Karaf features: JUDO maintains them in `karaf-features` (CXF: `hu.blackbelt.karaf.features:apache-cxf-features`).

## Git Workflow

- **Main Branch:** `develop`
- **Versioning:** `${revision}` property, currently `1.0.0-SNAPSHOT`
- **Branch naming:** GitFlow-based — `feature/JNG-xxx_description`, `release/x.y.z`, `bugfix/JNG-xxx_description`, `hotfix/JNG-xxx_description`
- **Commit rule:** Every commit must reference a JIRA ticket (`JNG-xxx`)
- **CI/CD:** GitHub Actions — build on push to develop, PR validation, automated release tagging

## Important Notes

1. This is an OSGi bundle project — all classes use OSGi Declarative Services annotations (`@Component`, `@Reference`, `@Activate`, `@Deactivate`, `@Modified`). Understanding the OSGi service lifecycle is essential.
2. The `ApplicationManager` is the central coordinator — it creates `ApplicationStore` and `SharedProviderStore` internally and delegates server operations to `ServerManager` (injected via `@Reference`).
3. Applications only start when all required providers (both component-based and class-based) are resolved. Missing providers cause the application to wait.
4. Provider assignment uses OSGi LDAP filters — global providers apply to all apps, shared providers use `applications.filter`, and application-specific providers use `jaxrs.provider.components`.
5. `CxfServerManager` creates a default CXF Bus if no `CxfContext` is configured. Custom bus configurations require a `CxfContext` component with `configurationPolicy = REQUIRE`.
6. Jackson dependencies are all `<optional>true</optional>` — the `JacksonProvider` and `ExtendedObjectMapperProvider` only work if Jackson JARs are available at runtime.
7. The bundle exports four packages and declares `X-JAXRS-Provider: true` in its manifest, enabling the `SharedProviderStore` to discover it as a provider bundle.
8. Thread safety is managed with `ConcurrentHashMap` and synchronized blocks (via `lockObject` in `CxfServerManager`).

## Related Documentation

- [README.md](README.md) — Project overview, architecture diagrams, configuration reference, quick start guide
- [CONTRIBUTING.md](CONTRIBUTING.md) — Development setup, submission guidelines, build commands
- [CHANGELOG.md](CHANGELOG.md) — Version history and release notes
- [.github/CIFLOW.md](.github/CIFLOW.md) — CI/CD workflow documentation, branch strategy, versioning rules

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.

<!-- dox-check -->
## Pull request check for `AGENTS.md` rows

`.github/workflows/dox.yml` reports on a pull request: a changed file whose row was not updated, a new file in
`src/` without a row, a new source directory in `src/` without an `AGENTS.md`, and a row that names a missing file.
Files in the repository root are not checked. With `--mode warn` in the workflow it only reports, with `--mode fail`
it fails the pull request. Run it before you push: `python3 .github/scripts/check-dox.py --base origin/develop`
(`origin/master` in a repository without `develop`).

Rows still right after the change? End a commit message with an empty line and then this line:
`Dox-Unchanged: <reason>`
It counts for every unchanged row of the pull request, so read them all first.

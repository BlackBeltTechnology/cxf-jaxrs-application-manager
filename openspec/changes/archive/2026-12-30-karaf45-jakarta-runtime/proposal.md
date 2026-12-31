## Why

This change is part of the multi-module feature: **karaf45-jakarta-runtime**

### Master Feature Context
> Batch position 3 of 4. `karaf45-jakarta-spike` has the verdict `GO`; the scope comes from its findings.

## Why

Karaf 4.4 does not run on JDK 25, so the Karaf runtime of JUDO is limited to Java 21. Karaf 4.5 supports both. It runs on Java 21, which lets JUDO move the container first and the JDK later.

Karaf 4.5 uses Jakarta EE. Inside one container a bundle that uses `javax.ws.rs` or `javax.servlet` cannot work with services of the `jakarta` packages. Libraries, runtime, generators and application code therefore have to move together.

## What Changes

- **BREAKING**: Karaf 4.4.7 and 4.4.8 become 4.5.1, still on Java 21.
- **BREAKING**: REST, servlet and JAXB move from `javax.*` to `jakarta.*` in runtime, generators and templates. All other `javax` packages stay, because Karaf 4.5 and the libraries still work with them.
- CXF moves to 4.2.5, Jetty to 12, Jackson to 2.23.1. CXF 4 has no Karaf support any more, so JUDO maintains its own feature file and five classes.
- **BREAKING**: a new major version. Karaf 4.4 and the `javax` line get no more fixes after the switch.
- A migration guide for custom operations, interceptors and hand-written REST code.

## Capabilities

### New Capabilities
- `jakarta-karaf-runtime`: running JUDO applications on Karaf 4.5 with Jakarta APIs.

### Modified Capabilities
None at master level.

## Impact

- **19 modules** need real changes. Most work: `judo-platform`, `judo-runtime-core`, `cxf-jaxrs-application-manager`.
- **20 modules** only need the conversion script, for their integration tests.
- **Applications**: regenerate, and convert custom code that uses `javax` APIs.
- `judo-documentation` gets the migration guide; two of its pages show `javax.ws.rs` code.
- **`standalone-guice-runtime`** uses the same `judo-runtime-core` and moves to Jakarta too. Its application jars are rebuilt, or converted with Eclipse Transformer. Decided on 2026-12-30.
- **Out of scope**: JDK 25, removing Karaf, Spring Boot 4, the lightweight Karaf services (`karaf-web`, `karaf-light`).


### Module-Specific Context (cxf-jaxrs-application-manager)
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
CXF 4 has no Karaf features: CXF and Jackson come from a feature file of JUDO.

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


## What Changes

Changes specific to `cxf-jaxrs-application-manager` as part of the karaf45-jakarta-runtime feature.
See design.md and tasks.md for implementation details.

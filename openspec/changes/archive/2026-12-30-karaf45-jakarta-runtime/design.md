## Context

Part of feature: **karaf45-jakarta-runtime**

## Upstream Changes

## Upstream Module Changes

### karaf-features


**Files changed:** 20

- `AGENTS.md`

- `karaf-features-apache-arrow/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-common/pom.xml`

- `karaf-features-common/src/main/feature/feature.xml`

- `karaf-features-eclipse-emf/pom.xml`

- `karaf-features-google/pom.xml`

- `karaf-features-google/src/main/feature/feature.xml`

- `karaf-features-jackson/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-jasperreports/pom.xml`

- `karaf-features-jxls/pom.xml`

- `.../src/main/feature/feature.xml`

- `karaf-features-xdocreport/pom.xml`

- `.../src/main/feature/feature.xml`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### mapper


**Files changed:** 10

- `AGENTS.md`

- `README.md`

- `.../blackbelt/mapper/itest/CoercerServiceTest.java`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/features/spec.md`

- `.../specs/mapper-itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### openapi-generator-cxf-jaxrs-client-osgi-ds

**API Surface:**

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public class JakartaOutputTest`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public static final TemporaryFolder OUTPUT = new TemporaryFolder()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public static void generate()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedFilesDoNotUseOldApis()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedCodeUsesJakarta()`

- `src/test/java/hu/blackbelt/openapi/JakartaOutputTest.java: public void generatedPomTargetsCxf4()`


**Files changed:** 17

- `AGENTS.md`

- `README.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/codegen/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `.../codegen/JavaCXFClientOsgiDsCodegen.java`

- `.../resources/JavaJaxRS/cxf/osgi/ds/api.mustache`

- `.../JavaJaxRS/cxf/osgi/ds/api_test.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/model.mustache`

- `.../cxf/osgi/ds/modelServiceActivator.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/pojo.mustache`

- `.../resources/JavaJaxRS/cxf/osgi/ds/pom.mustache`

- `.../hu/blackbelt/openapi/JakartaOutputTest.java`


### osgi-asciidoc-converter


**Files changed:** 8

- `AGENTS.md`

- `llms.txt`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../karaf45-jakarta-runtime/specs/itest/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`


### osgi-configuration-mapper

**API Surface:**

- `src/test/java/hu/blackbelt/configuration/mapper/DefaultTemplatedConfigSetTest.java: public void init() throws IOException, InvalidSyntaxException, InterruptedException`


**Files changed:** 12

- `AGENTS.md`

- `CONTRIBUTING.md`

- `README.md`

- `.../changes/karaf45-jakarta-runtime/.openspec.yaml`

- `openspec/changes/karaf45-jakarta-runtime/design.md`

- `.../changes/karaf45-jakarta-runtime/proposal.md`

- `.../specs/configuration-mapper/spec.md`

- `openspec/changes/karaf45-jakarta-runtime/tasks.md`

- `pom.xml`

- `src/main/bindings/SkipElementProperties.xjc`

- `.../OsgiTemplatedConfigurationSetHandler.java`

- `.../mapper/DefaultTemplatedConfigSetTest.java`



## Module: cxf-jaxrs-application-manager

### Module Architecture (from AGENTS.md)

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


## Design

## Context

The largest and riskiest step of the Java 25 work. It is done on Java 21, so that it can be released and used on its own.

## Goals / Non-Goals

**Goals:** the same application behaviour on Karaf 4.5, proven by the same tests.
**Non-Goals:** supporting `javax` and `jakarta` applications in one container.

## Decisions

**D1 One coordinated branch.** All modules move on one feature branch in rank order. Merging half of it would leave `develop` without a working platform. Pull requests merge upstream first, in one session.

**D2 Mechanical conversion first.** One commit per module contains only the scripted package change. Manual fixes follow in separate commits, so that reviewers can skip the first one. The script is `convert-jakarta.py`. Run on all 39 modules on 2026-12-30 it left two places for a manual change, and a second run changed nothing. It also removes the CXF features from `test-features.xml`: the tests of the model modules install them without need, and do not start on Karaf 4.5 with them.

**D3 Convert three APIs only.** `javax.ws.rs`, `javax.servlet` and `javax.xml.bind` become `jakarta`. The trial ran with everything else on `javax`: `annotation`, `inject`, `mail`, `json`, `validation`, `transaction`. OSGi `Import-Package` ranges, SCR descriptors, `feature.xml` files, templates (`*.hbs`) and string literals are converted too.

**D4 Old JAXB for libraries.** A library that needs `javax.xml.bind` gets it from the ServiceMix bundles, as in the trial. docx4j is the known open case (finding F13).

**D5 No maintenance of the old line.** Decided by Robert Csakany on 2026-12-30: no support for the old Karaf, so there are no maintenance branches. Published `javax` releases stay available, but get no fixes. Because of that, `develop` must stay releasable until all pull requests are ready: they are merged together, and the last release before the merge is named in the migration guide. The 18 modules whose published result changes get the next major version. The 20 script-only modules and `judo-meta-jsl` change only their tests and keep their version, because a new major version of a model would force everything that uses it to be rebuilt.

**D6 JNG-6488 step 3 comes first.** Guice 6 and Guava 33 change the same Karaf features. JNG-6488 is done.

**D7 One variant.** Only the Jakarta variant is published, no `javax` twin per release. `guice-cxf` and `guice-jetty` move to CXF 4 and Jetty 12 together with the rest, coordinated with `standalone-guice-runtime`, which is developed at the same time.

**D9 What the script alone is enough for.** Tried on JDK 21 with the published versions of the other modules: 20 modules build and pass their tests after the script. In 17 of them the log confirms Karaf 4.5.1. `judo-meta-query` and `mapper` pass, but keep no Karaf log. `judo-rdbms-schema` has no test in Karaf. `osgi-email`, `judo-tatami` and `judo-meta-jsl` need more, see their module tasks.

**D10 CXF features belong to `karaf-features`.** All other feature files for third-party libraries are there. The repository is `mvn:hu.blackbelt.karaf.features/apache-cxf-features/${karaf-features-version}/xml/features`; it replaces `mvn:org.apache.cxf.karaf/apache-cxf/...` and needs `jackson-features` next to it. The feature names stay the same, but only the ones JUDO uses exist.

**D8 Known start problem.** Starts of Northwind sometimes stall, also on Karaf 4.4 (JNG-6526). A stalled start is repeated and counted, not treated as a failure of this change.

## Risks / Trade-offs

- Spring stays on 5.3, which gets no free updates any more. Spring 6 needs Jakarta transactions, but Pax TransX is still `javax`.
- PostgreSQL, the reference projects, frontends and performance were not part of the trial.
- Missing `Import-Package` changes only show at runtime. Integration tests must start every feature, not only compile.
- 39 modules on one branch drift from `develop`. The branch should be short-lived.

## Batch run

JDK 21. Expect stops: this change is not mechanical everywhere.


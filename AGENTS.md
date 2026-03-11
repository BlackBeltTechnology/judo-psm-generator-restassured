# JUDO PSM Generator REST Assured - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/judo-psm-generator-restassured
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21
**Build System:** Maven 3.9.4+ with Maven Wrapper (`mvnw`)

1. Generates type-safe REST Assured test API client code from JUDO Platform-Specific Model (PSM) definitions
2. Produces DTOs (response, create-request, range-request, query-customizer), operation API wrappers, enumerations, and JSON serialization utilities
3. Uses Handlebars templates driven by `@TemplateHelper`-annotated Java helper classes for code generation
4. Supports multiple actor types with per-actor authentication and base URL configuration
5. Integrates with the JUDO platform's EMF-based PSM metamodel via `judo-psm-generator-maven-plugin`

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
judo-psm-generator-restassured/
├── judo-psm-generator-restassured-api/   # Generator: helpers + templates
│   └── src/main/
│       ├── java/.../api/                 # 8 @TemplateHelper classes
│       └── resources/
│           ├── psm-restassured.yaml      # Template descriptor
│           └── restassured/api/          # 11 Handlebars templates (.hbs)
├── judo-psm-generator-restassured-test/  # Integration tests
│   └── src/test/resources/model/         # PSM test model files (.model)
├── .github/workflows/                    # CI/CD (build, release, merge)
├── openspec/                             # OpenSpec specification management
├── pom.xml                               # Parent POM
└── mvnw, mvnw.cmd                        # Maven Wrapper
```

## Core Modules

### Generator Module

| Module | Type | Purpose |
|--------|------|---------|
| `judo-psm-generator-restassured-api/` | Library (OSGi bundle) | Contains Handlebars templates and Java helper classes that produce REST Assured client code from PSM models |

**Helper classes** (in `hu.blackbelt.judo.psm.generator.restassured.api`):

| Class | Responsibility |
|-------|---------------|
| `StoredVariableHelper` | `@ContextAccessor` — ThreadLocal holder for template parameters (apiPrefix, baseUrl, authenticationBaseUrl, generateOptionalTypes, etc.) |
| `JavaApiHelper` | Package/class naming, Java type mappings (PSM primitive types → Java types like String, BigDecimal, LocalDate, LocalDateTime) |
| `JavaNamespaceHelper` | FQN resolution, namespace paths, safe name escaping for Java reserved keywords; uses LoadingCache |
| `ModelHelper` | Model-wide introspection — collects all transfer objects, enums, ranges, query customizers, actor types |
| `OperationHelper` | REST path generation (CRUD → `/~create`, `/~get`, `/~update`, `/~delete`, etc.), operation classification (bound/unbound, stateful/stateless) |
| `ObjectTypeHelper` | Transfer object type analysis — entity resolution (cached), class name postfix generation (CreateRequest, RangeRequest, Response) |
| `RelationHelper` | Relation type definitions with Optional/List wrapping, association vs. composition detection |
| `AttributeHelper` | Attribute type definitions, Optional type handling, annotation checking (DefaultValue, QueryWithoutParameter) |

**Template descriptor** (`psm-restassured.yaml`): maps `factoryExpression` (SpEL selecting model elements) → `templateName` (Handlebars template) → `pathExpression` (output file path).

### Test Module

| Module | Type | Purpose |
|--------|------|---------|
| `judo-psm-generator-restassured-test/` | Test | Feeds PSM model files into the generator and compiles the output to verify correctness |

**Test models** in `src/test/resources/model/`:
- `northwind-psm.model` — Sample Northwind database model
- `ApplicationSelectionTest-psm.model` — Actor/application selection
- `ActionGroupTest-psm.model` — Operation grouping
- `CRUDActionsTest-psm.model` — Standard CRUD operations
- `DebateTest-psm.model` — Complex entity relationships
- `OperationParametersTest-psm.model` — Operation parameter handling
- `RelationTest-psm.model` — Relation type definitions

## Technology Stack

### Core Technologies
- **Java 21** — Language and runtime
- **Handlebars 4.1.2** (`com.github.jknack:handlebars`) — Template engine for code generation
- **Spring Expression (SpEL) 5.0** — Factory expressions in template descriptor
- **Eclipse EMF** — PSM metamodel representation (`hu.blackbelt.judo.meta.psm.model`)
- **REST Assured 4.0.0** — Generated API client's HTTP layer
- **Jackson 2.17.2** — JSON serialization (generated code)
- **Gson 2.11.0** — JSON serialization (generated code, alternative to Jackson)
- **Google Guava 30.0** — `LoadingCache` for performance-critical lookups
- **Lombok 1.18.34** — Boilerplate reduction in helper classes

### JUDO Platform Dependencies
- `judo-meta-psm` (1.3.0) — PSM metamodel and generator Maven plugin
- `judo-generator-commons` (1.0.0) — Shared generator framework (`@TemplateHelper`, `@ContextAccessor`, `StaticMethodValueResolver`)
- `judo-sdk-common` (1.0.4) — SDK utilities (e.g., `Enumeration` interface)
- `judo-dao-api` (1.0.4) — Data access interfaces
- `judo-dispatcher-api` (1.0.3) — Dispatcher interfaces (e.g., `FileType` for binary attributes)

### Build & Quality
- **Maven 3.9.4+** with Maven Wrapper
- **JUnit 5.9.2** / JUnit 4.13 — Testing
- **Hamcrest 2.2** — Test matchers
- **JaCoCo 0.8.12** — Code coverage
- **SonarQube** — Static analysis (sonar.judo.technology)
- **maven-bundle-plugin 5.1.2** — OSGi bundle packaging
- **flatten-maven-plugin 1.1.0** — CI-friendly POM flattening

## Build Commands

```bash
# Build and run all tests
./mvnw clean test

# Full build with install to local repository
./mvnw clean install

# Build only the API module (skip tests)
./mvnw -pl judo-psm-generator-restassured-api clean install -DskipTests

# Run tests in the test module only
./mvnw -pl judo-psm-generator-restassured-test clean test

# Run a single test class
./mvnw -pl judo-psm-generator-restassured-test -Dtest=NorthwindTest clean test

# Build with a specific version
./mvnw -Drevision=1.0.0 clean install

# Deploy to JUDO Nexus
./mvnw -Drevision=<version> -Psign-artifacts -Prelease-judong deploy

# Run SonarQube analysis
./mvnw sonar:sonar
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Active by default — includes both submodules |
| `sign-artifacts` | Signs artifacts with GPG for release deployment |
| `release-judong` | Deploys to JUDO Nexus (`nexus.judo.technology`) |
| `release-central` | Deploys to Maven Central via Sonatype OSSRH |
| `release-dummy` | Deploys to local filesystem (`/tmp/`) for testing |
| `generate-github-asciidoc-diagrams` | Generates diagram images from AsciiDoc using PlantUML |
| `update-source-code-license` | Updates EPL-2.0 license headers in all source files |

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Parent POM — dependency versions, plugin management, profiles |
| `judo-psm-generator-restassured-api/src/main/resources/psm-restassured.yaml` | Template descriptor — maps model elements to Handlebars templates |
| `logback-test.xml` | Test logging configuration (INFO level, console appender) |
| `.github/workflows/build.yml` | Main CI pipeline — build, test, deploy, tag, release |
| `.github/workflows/release.yml` | Release workflow — creates release and version-increment PRs |

## Development Environment

**Required:**
- Java 21 JDK (Zulu distribution recommended)
- Maven 3.9.4+ (or use the included `mvnw` wrapper)

**Surefire JVM args** (configured in parent POM):
```
-Dfile.encoding=UTF-8
--add-opens java.base/java.lang=ALL-UNNAMED
--add-opens java.base/java.util=ALL-UNNAMED
--add-opens java.base/java.time=ALL-UNNAMED
```

## Git Workflow

- **Main Branch:** `develop`
- **Release Branch:** `master` (latest released version)
- **Versioning:** `${revision}` property — defaults to `1.0.0-SNAPSHOT`; CI overrides with timestamp-based versions (`major.minor.patch.YYYYMMDD_HHmmss_commitId_branchName`)
- **Feature branches:** `feature/JNG-xxx_description` or `JNG-xxx_description`
- **Every commit must reference a JIRA ticket** (`JNG-xxx`)
- **Branching model:** GitFlow — see [CIFLOW.md](.github/CIFLOW.md) for full details

## Important Notes

1. **This is a code generator, not a runtime library.** The API module produces Java source files; it does not execute at application runtime. Changes to helper classes or templates affect the generated output.
2. **Template helpers are discovered by annotation scanning.** The Maven plugin scans packages `hu.blackbelt.judo.generator.commons` and `hu.blackbelt.judo.psm.generator.restassured` for `@TemplateHelper` classes. New helpers must be in these packages.
3. **Helper methods must be `static`.** They extend `StaticMethodValueResolver` and are called from Handlebars templates using `#methodName(args)` syntax.
4. **ThreadLocal context pattern.** `StoredVariableHelper` binds template parameters (apiPrefix, baseUrl, etc.) to a ThreadLocal via `@ContextAccessor`. These are set by the Maven plugin before generation starts.
5. **Performance-critical lookups are cached.** `JavaNamespaceHelper` and `ObjectTypeHelper` use Guava `LoadingCache` for FQN resolution and entity type lookups.
6. **Generated DTOs have context-specific variants.** The same transfer object type produces up to 4 DTO classes: Response, CreateRequest, RangeRequest, and QueryCustomizer — each with different fields and relation types.
7. **Tests validate compilation, not runtime behavior.** The test module generates code from PSM models and verifies the output compiles. There are no HTTP-level integration tests in this project.
8. **OSGi bundle packaging.** The API module is packaged as an OSGi bundle via `maven-bundle-plugin`, exporting `hu.blackbelt.judo.psm.generator.restassured`.

## Related Documentation

- [README.md](README.md) — Project overview, usage example, and dependency graph
- [CONTRIBUTING.md](CONTRIBUTING.md) — Development setup, build commands, and PR guidelines
- [.github/CIFLOW.md](.github/CIFLOW.md) — Branching strategy, versioning policy, and CI/CD workflow diagrams
- [judo-meta-psm](https://github.com/BlackBeltTechnology/judo-meta-psm) — PSM metamodel and generator Maven plugin documentation
- [judo-community CONTRIBUTING](https://github.com/BlackBeltTechnology/judo-community/blob/develop/CONTRIBUTING.adoc) — Parent project contribution guidelines

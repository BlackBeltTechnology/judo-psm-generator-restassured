# judo-psm-generator-restassured — module agent doctrine

## Module purpose

`judo-psm-generator-restassured` is a **template set** that turns a JUDO PSM
model into a REST Assured *test client* — the fluent, type-safe Java API that
integration tests call to exercise a deployed JUDO application over HTTP. It
generates the caller side of the contract; it never generates a server, and the
generator itself does not run at application runtime.

**What it emits.** From one model, eleven template bindings in
`psm-restassured.yaml` produce:

- one operation-API class per exposed transfer object that carries operations
  (`#allExposedTransferObjectWithOperation(#model)`), each PSM operation
  becoming a nested request builder;
- typed payload classes per transfer object — response, create-request — plus
  range-request and query-customizer DTOs and Java enums;
- a model-wide `ApiClient` that owns per-actor base URLs
  (`BASE_URL_<ACTOR>` = `<baseUrl>/api/<restPath>/<actor>`) and per-actor
  OIDC token endpoints
  (`AUTHENTICATION_URL_<ACTOR>` = `<authBaseUrl>/auth/realms/<realm>/protocol/openid-connect/token`),
  with an `authTo<Actor>(...)` method that posts
  `client_id`/`username`/`password`/`grant_type` as
  `application/x-www-form-urlencoded` and carries the token into every
  subsequent request spec;
- the JSON plumbing the client needs: `JSON`, `JacksonObjectMapper`,
  `GsonObjectMapper`.

**What is asserted.** Each generated operation class pins the call shape as
compile-time constants — `REQ_METHOD` (`GET` for a stateless operation with no
input, `POST` otherwise) and `REQ_URI` (the JAX-RS path derived from the PSM
behaviour type) — then executes
`RestAssured.given().spec(reqSpec).expect().spec(respSpec).when().request(REQ_METHOD, REQ_URI)`.
Two assertion layers follow from that:

1. **Explicit** — the test attaches expectations to the `ResponseSpecBuilder`
   via `.respSpec(r -> ...)` (status code, headers, body matchers). The
   generated default spec is empty, so a test that asserts nothing asserts
   nothing; the expectation surface is the test author's to fill.
2. **Structural, unavoidable** — `execute()` deserializes into the generated
   response type (`.as(<Response>.class)`, or
   `TypeRef<List<<Response>>>` for a many-valued output). A server whose payload
   no longer matches the model-derived shape fails there, so the generated
   client is itself a contract check.

Request-side defaults are set in the constructor: `Content-Type` and `Accept`
are `application/json`, and the JUDO protocol headers `X-Judo-CountRecords`,
`X-Judo-Mask`, `X-Judo-SignedIdentifier` are exposed as fluent setters.

**How it pairs with `judo-psm-generator-jaxrs`.** The two template sets are two
halves of the same contract, generated from the *same* PSM model:
`judo-psm-generator-jaxrs` emits the **server** — JAX-RS resource interfaces,
dispatcher-backed implementations, OSGi component wrappers — while this module
emits the **client** that calls those endpoints. Both derive the URI from the
same PSM behaviour-type mapping and speak the same `X-Judo-*` headers, so a
change to path or header semantics must land in both. They are not
interchangeable and neither substitutes for the other: dropping the jaxrs set
leaves nothing to call; dropping this set leaves the server untested.

**Repository:** BlackBeltTechnology/judo-psm-generator-restassured ·
**License:** EPL-2.0 · **Java:** 21 · **Maven:** 3.9.4+ with `mvnw`.

## Reactor map

Root `pom.xml` is an aggregator declaring two `<modules>`.

| Reactor module | What it contributes |
|---|---|
| `judo-psm-generator-restassured-api` | The whole generator: the `psm-restassured.yaml` descriptor, the eleven `restassured/api/*.hbs` templates, the shared `fragment.header.hbs` license partial, and eight `@TemplateHelper` classes in `hu.blackbelt.judo.psm.generator.restassured.api`. Packaged as an OSGi bundle exporting `hu.blackbelt.judo.psm.generator.restassured`. |
| `judo-psm-generator-restassured-test` | Drives the generator over PSM fixture models under `src/test/resources/model` (Northwind plus focused models for CRUD actions, action groups, application/actor selection, operation parameters, relations, and a complex-relationship debate model) and compiles the output. It proves the templates emit *compilable* Java — there are no HTTP-level tests here. |

Helper responsibilities inside the api module (all extend
`StaticMethodValueResolver`, all methods `static`):

- `StoredVariableHelper` — `@ContextAccessor`; ThreadLocal holder for template
  parameters (`apiPrefix`, `baseUrl`, `authenticationBaseUrl`,
  `generateOptionalTypes`, …), set by the Maven plugin before generation.
- `JavaApiHelper` — package/class naming, PSM primitive → Java type mapping
  (`String`, `BigDecimal`, `LocalDate`, `LocalDateTime`, …).
- `JavaNamespaceHelper` — FQN resolution, namespace paths, reserved-keyword-safe
  names; Guava `LoadingCache`.
- `ModelHelper` — model-wide introspection: collects transfer objects, enums,
  ranges, query customizers, actor types.
- `OperationHelper` — REST path generation (CRUD → `/~create`, `/~get`,
  `/~update`, `/~delete`, …) and operation classification (bound/unbound,
  stateful/stateless).
- `ObjectTypeHelper` — transfer-object analysis, cached entity resolution, class
  name postfixes (`CreateRequest`, `RangeRequest`, `Response`).
- `RelationHelper` — relation types with `Optional`/`List` wrapping, association
  vs. composition detection.
- `AttributeHelper` — attribute types, `Optional` handling, annotation checks
  (`DefaultValue`, `QueryWithoutParameter`).

The template descriptor maps `factoryExpression` (SpEL selecting model
elements) → `templateName` (Handlebars template) → `pathExpression` (output file
path). It lives at
`judo-psm-generator-restassured-api/src/main/resources/psm-restassured.yaml` and
is the single place a new emitted artifact gets registered.

## Build commands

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

### Maven profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Active by default — includes both submodules |
| `sign-artifacts` | Signs artifacts with GPG for release deployment |
| `release-judong` | Deploys to JUDO Nexus (`nexus.judo.technology`) |
| `release-central` | Deploys to Maven Central via Sonatype OSSRH |
| `release-dummy` | Deploys to local filesystem (`/tmp/`) for testing |
| `generate-github-asciidoc-diagrams` | Generates diagram images from AsciiDoc using PlantUML |
| `update-source-code-license` | Updates EPL-2.0 license headers in all source files |

CI entry points live in `.github/workflows/` — `build.yml` is the main pipeline
(build, test, deploy, tag, release) and `release.yml` creates the release and
version-increment PRs. Test logging is configured by the repo-root
`logback-test.xml` (INFO, console appender).

## Development environment

**Required:** Java 21 JDK (Zulu distribution recommended), Maven 3.9.4+ (or the
bundled `mvnw`).

**Surefire JVM args** (configured in the parent POM):

```
-Dfile.encoding=UTF-8
--add-opens java.base/java.lang=ALL-UNNAMED
--add-opens java.base/java.util=ALL-UNNAMED
--add-opens java.base/java.time=ALL-UNNAMED
```

## Technology stack

### Core
- **Java 21**
- **Handlebars 4.1.2** (`com.github.jknack:handlebars`) — template engine
- **Spring Expression (SpEL) 5.0** — factory expressions in the descriptor
- **Eclipse EMF** — PSM metamodel representation (`hu.blackbelt.judo.meta.psm.model`)
- **REST Assured 4.0.0** — the generated client's HTTP layer
- **Jackson 2.17.2** / **Gson 2.11.0** — JSON serialization in generated code
- **Google Guava 30.0** — `LoadingCache` for performance-critical lookups
- **Lombok 1.18.48** — used in the helper classes

### JUDO platform dependencies
- `judo-meta-psm` (1.3.0) — PSM metamodel and generator Maven plugin
- `judo-generator-commons` (1.0.0) — `@TemplateHelper`, `@ContextAccessor`,
  `StaticMethodValueResolver`
- `judo-sdk-common` (1.0.4) — SDK utilities (e.g. the `Enumeration` interface)
- `judo-dao-api` (1.0.4) — data access interfaces
- `judo-dispatcher-api` (1.0.3) — dispatcher interfaces (e.g. `FileType` for
  binary attributes)

### Build & quality
- **Maven 3.9.4+** with wrapper, **JUnit 5.9.2** / JUnit 4.13, **Hamcrest 2.2**,
  **JaCoCo 0.8.16**, **SonarQube** (sonar.judo.technology),
  **maven-bundle-plugin 5.1.2**, **flatten-maven-plugin 1.1.0**

## Template authoring contracts

1. **This is a code generator, not a runtime library.** The api module produces
   Java source; it does not execute at application runtime. Changes to helper
   classes or templates change the generated output.
2. **Template helpers are discovered by annotation scanning.** The Maven plugin
   scans `hu.blackbelt.judo.generator.commons` and
   `hu.blackbelt.judo.psm.generator.restassured` for `@TemplateHelper` classes.
   A new helper must live in one of those packages.
3. **Every helper method must be declared `static`.** The classes extend
   `StaticMethodValueResolver` and templates call them with `#methodName(args)`
   syntax.
4. **ThreadLocal context pattern.** `StoredVariableHelper` binds template
   parameters to a ThreadLocal via `@ContextAccessor`; the Maven plugin sets
   them before generation starts.
5. **Performance-critical lookups are cached.** `JavaNamespaceHelper` and
   `ObjectTypeHelper` use Guava `LoadingCache` for FQN resolution and entity
   type lookups.
6. **Generated DTOs have context-specific variants.** One transfer object type
   yields up to four classes — Response, CreateRequest, RangeRequest,
   QueryCustomizer — each with different fields and relation types.
7. **Tests validate compilation, not runtime behavior.** The test module
   generates code from PSM models and verifies it compiles.
8. **OSGi bundle packaging.** The api module ships as an OSGi bundle via
   `maven-bundle-plugin`, exporting
   `hu.blackbelt.judo.psm.generator.restassured`.

## Code instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Git workflow

- **Main branch:** `develop`
- **Release branch:** `master` (latest released version)
- **Versioning:** `${revision}` property — defaults to `1.0.0-SNAPSHOT`; CI
  overrides with timestamp-based versions
  (`major.minor.patch.YYYYMMDD_HHmmss_commitId_branchName`)
- **Feature branches:** `feature/JNG-xxx_description` or `JNG-xxx_description`
- **Every commit must reference a JIRA ticket** (`JNG-xxx`)
- **Branching model:** GitFlow — see [CIFLOW.md](.github/CIFLOW.md)

## Related documentation

- [README.md](README.md) — project overview, usage example, dependency graph
- [CONTRIBUTING.md](CONTRIBUTING.md) — development setup, build commands, PR guidelines
- [.github/CIFLOW.md](.github/CIFLOW.md) — branching strategy, versioning policy, CI/CD diagrams
- [judo-meta-psm](https://github.com/BlackBeltTechnology/judo-meta-psm) — PSM metamodel and generator Maven plugin documentation
- [judo-community CONTRIBUTING](https://github.com/BlackBeltTechnology/judo-community/blob/develop/CONTRIBUTING.adoc) — parent project contribution guidelines
- `openspec/` — OpenSpec specification management for this repository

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

Which files need a row: files in a directory that has an `AGENTS.md`. Files in the repository root need none, and files
in an existing directory without an `AGENTS.md` need none until it gets one; never add them to this file. A new source
directory gets its own `AGENTS.md`. Without the `kb_*` tools, search with `rg` and read the files directly.

`.github/workflows/dox.yml` reports on a pull request: a changed file whose row was not updated, a deleted file that still
has a row, and in `src/` also a new file without a row, a new directory without an `AGENTS.md`, and a new row that
names a missing file. It does not ask for changes to `pom.xml` rows. With `--mode warn` in the workflow it only reports, with `--mode fail` it fails the pull request.
Run it before you push: `python3 .github/scripts/check-dox.py --base origin/develop` (`origin/master` in a repository
without `develop`).

Rows still right after the change? End a commit message with an empty line and then this line:
`Dox-Unchanged: <reason>`
It counts for every unchanged row of the pull request, so read them all first.

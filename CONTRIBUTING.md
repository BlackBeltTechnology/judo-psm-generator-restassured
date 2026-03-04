# Contributing to JUDO PSM Generator REST Assured

## Development Environment

Make sure your environment meets these requirements:

| Requirement | Version |
|-------------|---------|
| **JDK** | 21 (Zulu distribution recommended) |
| **Maven** | 3.9.4+ |

For detailed setup instructions, see the parent project's [CONTRIBUTING guide](https://github.com/BlackBeltTechnology/judo-community/blob/develop/CONTRIBUTING.adoc).

## Project Structure

This project is a **code generator** — the API module contains Handlebars templates and Java helper classes that produce REST Assured client code from PSM models. The test module feeds PSM model files into the generator and validates the output compiles correctly.

```mermaid
graph TD
    API["judo-psm-generator-restassured-api\n(Helpers + Templates)"]
    Test["judo-psm-generator-restassured-test\n(Integration Tests)"]
    Plugin["judo-psm-generator-maven-plugin\n(Drives generation)"]

    Plugin -->|"loads helpers & templates from"| API
    Test -->|"generates code via"| Plugin
    Test -->|"compiles generated sources to verify"| Output["target/generated-sources/"]
```

## Build Commands

```bash
# Run all tests
./mvnw clean test

# Full build with install to local repo
./mvnw clean install

# Run a single test class
./mvnw -pl judo-psm-generator-restassured-test -Dtest=NorthwindTest clean test
```

## Submitting an Issue

Before filing, please search the [issue tracker](https://github.com/BlackBeltTechnology/judo-psm-generator-restassured/issues) — an issue for your problem may already exist.

When reporting a bug, include:

- Output of `java -version` and `mvn -version`
- Your `pom.xml` or `.flattened-pom.xml` (when applicable)
- A minimal reproduction case that demonstrates the failure

A minimal reproduction helps maintainers confirm the bug quickly and fix the right problem.

File new issues using the [issue form](https://github.com/BlackBeltTechnology/judo-psm-generator-restassured/issues/new/choose).

## Submitting a PR

This project follows [GitHub's standard forking model](https://guides.github.com/activities/forking/). Fork the project and submit pull requests from your fork.

## Maven Profiles

The build supports several profiles for different workflows:

```mermaid
flowchart LR
    subgraph "Build Profiles"
        modules["modules\n(default — includes\nall submodules)"]
        sign["sign-artifacts\n(GPG signing)"]
        judong["release-judong\n(Deploy to\nJUDO Nexus)"]
        central["release-central\n(Deploy to\nMaven Central)"]
        dummy["release-dummy\n(Local file\ndistribution)"]
        license["update-source-code-license\n(EPL-2.0 headers)"]
    end
```

| Profile | Purpose |
|---------|---------|
| `modules` | Active by default — includes both submodules |
| `sign-artifacts` | Signs artifacts with GPG for release |
| `release-judong` | Deploys to JUDO Nexus repository |
| `release-central` | Deploys to Maven Central via Sonatype |
| `release-dummy` | Deploys to local filesystem (testing) |
| `generate-github-asciidoc-diagrams` | Generates diagram images from AsciiDoc |
| `update-source-code-license` | Updates EPL-2.0 license headers in source files |

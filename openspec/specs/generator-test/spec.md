# Generator Test Specification

## Purpose

The `judo-psm-generator-restassured-test` module validates that the generator produces compilable, correctly-structured Java code by feeding PSM model files into the generator and compiling the output.

## Architecture

The test module uses `judo-psm-generator-maven-plugin` in its build to run 8 code generation executions against different PSM model files. The `build-helper-maven-plugin` adds all generated source directories to the compilation classpath. If the generated code compiles without errors, the tests pass.

**Test models** (in `src/test/resources/model/`):
- `northwind-psm.model` — Northwind sample database (also available as Maven artifact)
- `ApplicationSelectionTest-psm.model` — Multi-actor application selection
- `ActionGroupTest-psm.model` — Operation/action grouping
- `CRUDActionsTest-psm.model` — Standard CRUD operations
- `DebateTest-psm.model` — Complex entity relationships
- `OperationParametersTest-psm.model` — Operation parameter handling
- `RelationTest-psm.model` — Relation type definitions

**Generated output directories** (in `target/generated-sources/psm/restassured/`):
- One directory per model execution (e.g., `northwind/`, `CRUDActionsTest/`, `RelationTest/`)

## Requirements

### Requirement: Generated code SHALL compile without errors

All code generated from test PSM models SHALL compile successfully with Java 21.

#### Scenario: Northwind model compilation
- **GIVEN** the northwind-psm.model (comprehensive sample model with multiple entity types, relations, and operations)
- **WHEN** the generator produces Java source files
- **THEN** all generated DTOs, ApiClient, OperationApi, JSON utilities, and enumerations compile without errors

#### Scenario: CRUD operations model compilation
- **GIVEN** the CRUDActionsTest-psm.model
- **WHEN** the generator produces Java source files
- **THEN** generated code for create, read, update, and delete operations compiles without errors

#### Scenario: Relation types model compilation
- **GIVEN** the RelationTest-psm.model
- **WHEN** the generator produces Java source files
- **THEN** generated code for associations, compositions, and embedded relations compiles without errors

### Requirement: Each test model SHALL exercise a specific generator capability

Test models SHALL be targeted to verify specific aspects of the generator.

#### Scenario: Multi-actor application selection
- **GIVEN** the ApplicationSelectionTest-psm.model with multiple actor types
- **WHEN** the generator processes the model
- **THEN** the ApiClient contains actor-specific authentication and accessor methods

#### Scenario: Operation parameter handling
- **GIVEN** the OperationParametersTest-psm.model with various parameter configurations
- **WHEN** the generator processes the model
- **THEN** operation APIs correctly handle input/output parameter types, cardinalities, and naming

#### Scenario: Action group generation
- **GIVEN** the ActionGroupTest-psm.model with grouped operations
- **WHEN** the generator processes the model
- **THEN** operations are correctly organized and accessible through generated API classes

### Requirement: Generator configuration SHALL match production settings

The test module SHALL use the same template parameters and scan configuration as production consumers.

#### Scenario: Standard template parameters
- **GIVEN** the test module's Maven plugin configuration
- **WHEN** code is generated
- **THEN** it uses `type=psm-restassured`, `contextAccessor=StoredVariableHelper`, scans packages `hu.blackbelt.judo.generator.commons` and `hu.blackbelt.judo.psm.generator.restassured`, and sets apiPrefix, baseUrl, authenticationBaseUrl, generateOptionalTypes, generatePayloadValidator, and generateOpenApiAnnotations

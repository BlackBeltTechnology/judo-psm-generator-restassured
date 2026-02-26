# Generator API Specification

## Purpose

The `judo-psm-generator-restassured-api` module contains 8 `@TemplateHelper` Java classes and 11 Handlebars templates that together generate type-safe REST Assured test API client code from JUDO PSM models.

## Architecture

The code generation pipeline flows as follows:

1. `judo-psm-generator-maven-plugin` loads the PSM model and binds template parameters via `StoredVariableHelper` (`@ContextAccessor`)
2. The template descriptor `psm-restassured.yaml` defines factory expressions (SpEL) that select model elements and map them to Handlebars templates
3. Handlebars templates call static methods on `@TemplateHelper` classes using `#methodName(args)` syntax
4. Helper classes provide naming (package, class, FQN), type mapping (PSM → Java), model introspection, and REST path generation

**Key classes:**
- `StoredVariableHelper` — ThreadLocal context holder for apiPrefix, baseUrl, authenticationBaseUrl, generateOptionalTypes, etc.
- `JavaApiHelper` — Package/class naming, primitive type mapping (StringType→String, NumericType→Integer/Long/BigDecimal, DateType→LocalDate, TimestampType→LocalDateTime, etc.)
- `JavaNamespaceHelper` — FQN resolution, safe name escaping for Java reserved keywords, LoadingCache-backed
- `ModelHelper` — Model-wide queries: allTransferObject, allEnumType, allRange, allQueryCustomizer, allAccessPointActor
- `OperationHelper` — REST path generation (CRUD→`/~create`, `/~get`, `/~update`, `/~delete`, etc.), operation classification
- `ObjectTypeHelper` — Entity resolution (cached), class name postfix generation (CreateRequest, RangeRequest, Response)
- `RelationHelper` — Relation type wrapping (Optional, List), association/composition detection
- `AttributeHelper` — Attribute type definitions, annotation checking

**Templates generate:** ApiClient, OperationApi, DTO (response), DTOForCreateRequest, DTOForRangeRequest, DTOForQueryCustomizer, Enum, JSON, GsonObjectMapper, JacksonObjectMapper.

## Requirements

### Requirement: Template descriptor SHALL map all model element types to templates

The `psm-restassured.yaml` descriptor SHALL define entries for every category of generated class: transfer objects (4 DTO variants), enumerations, operations, API client, and JSON utilities.

#### Scenario: All transfer objects produce DTOs
- **GIVEN** a PSM model with transfer object types
- **WHEN** the generator processes the model
- **THEN** each transfer object produces a response DTO, create-request DTO, and query-customizer DTO

#### Scenario: Range input types produce range DTOs
- **GIVEN** a PSM model with range input types (identified by `isRangeInputType`)
- **WHEN** the generator processes the model
- **THEN** each range type produces a RangeRequest DTO

### Requirement: Helper classes SHALL be discoverable by annotation scanning

All helper classes SHALL be annotated with `@TemplateHelper`, extend `StaticMethodValueResolver`, contain only `static` methods, and reside in the `hu.blackbelt.judo.psm.generator.restassured.api` package.

#### Scenario: New helper class registration
- **GIVEN** a new Java class annotated with `@TemplateHelper` in the scanned package
- **WHEN** the Maven plugin scans for helpers
- **THEN** all static methods in the class become available in Handlebars templates via `#methodName(args)`

### Requirement: Type mapping SHALL cover all PSM primitive types

`JavaApiHelper.primitiveDataTypeDefinition(Primitive)` SHALL map every PSM primitive type to a Java type.

#### Scenario: Numeric type mapping based on precision
- **GIVEN** a PSM NumericType attribute
- **WHEN** the type has scale 0 and precision ≤ 9
- **THEN** it maps to `java.lang.Integer`

#### Scenario: Numeric type mapping for large integers
- **GIVEN** a PSM NumericType attribute
- **WHEN** the type has scale 0 and precision > 9
- **THEN** it maps to `java.lang.Long`

#### Scenario: Numeric type mapping for decimals
- **GIVEN** a PSM NumericType attribute
- **WHEN** the type has scale > 0
- **THEN** it maps to `java.math.BigDecimal`

#### Scenario: Temporal type mapping
- **GIVEN** PSM DateType, TimestampType, or TimeType attributes
- **WHEN** the generator maps their types
- **THEN** they map to `java.time.LocalDate`, `java.time.LocalDateTime`, and `java.time.LocalTime` respectively

### Requirement: REST path generation SHALL follow JUDO conventions

`OperationHelper.getJAXRSPath()` SHALL produce REST paths based on `TransferOperationBehaviourType`.

#### Scenario: CRUD operation paths
- **GIVEN** a transfer operation with behaviour LIST, CREATE_INSTANCE, REFRESH, UPDATE_INSTANCE, or DELETE_INSTANCE
- **WHEN** the path is generated
- **THEN** the paths end with `/~list` (or `/~get`), `/~create`, `/~get`, `/~update`, `/~delete` respectively

#### Scenario: Reference management paths
- **GIVEN** a transfer operation with behaviour SET_REFERENCE, UNSET_REFERENCE, ADD_REFERENCE, or REMOVE_REFERENCE
- **WHEN** the path is generated
- **THEN** the paths end with `/~set`, `/~unset`, `/~add`, `/~remove` respectively

### Requirement: Generated DTOs SHALL use context-specific field sets

Each transfer object type SHALL generate up to 4 DTO variants with different fields depending on context.

#### Scenario: Response DTO includes metadata fields
- **GIVEN** a mapped transfer object type
- **WHEN** the response DTO is generated
- **THEN** it includes `__identifier`, `__signedIdentifier`, `__version`, `__entityType`, `__deleteable`, `__updateable`, and `__referenceId` metadata fields

#### Scenario: CreateRequest DTO excludes response-only fields
- **GIVEN** a transfer object type
- **WHEN** the create-request DTO is generated
- **THEN** it excludes metadata fields and includes only attributes and relations relevant to creation

### Requirement: ThreadLocal context SHALL provide template parameters

`StoredVariableHelper` SHALL bind and provide access to all template parameters via ThreadLocal using `@ContextAccessor`.

#### Scenario: Context binding
- **GIVEN** a Map of template parameters from the Maven plugin configuration
- **WHEN** `bindContext(Map)` is called
- **THEN** all parameters (apiPrefix, baseUrl, authenticationBaseUrl, debugPrint, generateOptionalTypes, generateOpenApiAnnotations) become accessible via synchronized getter methods

### Requirement: Name resolution SHALL handle Java reserved words

`JavaNamespaceHelper.safeName(String)` SHALL escape Java reserved keywords to prevent compilation errors in generated code.

#### Scenario: Reserved keyword escaping
- **GIVEN** a model element named with a Java reserved word (e.g., "class", "import", "default")
- **WHEN** the name is used in generated Java code
- **THEN** it is prefixed with an underscore (e.g., `_class`)

### Requirement: ApiClient SHALL support multi-actor authentication

The generated `ApiClient` class SHALL provide per-actor authentication methods and typed accessor methods when the PSM model defines multiple actor types.

#### Scenario: Multi-actor model
- **GIVEN** a PSM model with multiple AbstractActorType definitions, each with a realm
- **WHEN** the ApiClient is generated
- **THEN** it contains per-actor `authTo{ActorName}()` methods and typed accessor methods returning actor-specific API instances

# JUDO PSM Generator REST Assured

A code generator that produces [REST Assured](https://rest-assured.io/) test API client code from JUDO Platform-Specific Model (PSM) definitions. It takes an EMF-based PSM model as input and generates type-safe Java classes for testing Jakarta RESTful Web Services — including DTOs, API clients, operation wrappers, and JSON serialization utilities.

This project is part of the [JUDO platform](https://github.com/BlackBeltTechnology) by BlackBelt Technology.

## How It Works

The generator reads a PSM model file, iterates over its transfer objects, enumerations, and operations, and renders Java source files through Handlebars templates. A set of helper classes (annotated with `@TemplateHelper`) provide naming, type-mapping, and model-introspection functions that the templates call directly.

```mermaid
flowchart LR
    PSM["PSM Model (.model)"] --> Plugin["judo-psm-generator-maven-plugin"]
    Plugin --> Context["StoredVariableHelper\n(ThreadLocal context)"]
    Context --> Helpers["8 Helper Classes\n(@TemplateHelper)"]
    Helpers --> Templates["11 Handlebars Templates\n(.hbs)"]
    Templates --> Code["Generated Java Sources"]

    subgraph Code
        direction TB
        ApiClient["ApiClient"]
        DTOs["DTOs\n(Response, CreateRequest,\nRangeRequest, QueryCustomizer)"]
        Enums["Enumerations"]
        OpApis["Operation APIs"]
        JSON["JSON / ObjectMapper"]
    end
```

## Module Structure

```mermaid
graph TD
    Parent["judo-psm-generator-restassured\n(parent POM)"]
    API["judo-psm-generator-restassured-api\n(Generator: helpers + templates)"]
    Test["judo-psm-generator-restassured-test\n(Integration tests)"]

    Parent --> API
    Parent --> Test
    Test -.->|"uses as generator dependency"| API
```

| Module | Purpose |
|--------|---------|
| `judo-psm-generator-restassured-api` | Handlebars templates and `@TemplateHelper` Java helper classes that drive code generation |
| `judo-psm-generator-restassured-test` | Integration tests that feed PSM model files into the generator and verify the output compiles |

## Generated Output

For each PSM model, the generator produces:

| Template | Output Class | Description |
|----------|-------------|-------------|
| `dto.java.hbs` | `{Type}` | Response DTO with metadata fields (`__identifier`, `__signedIdentifier`, `__version`, etc.) |
| `dtoForCreateRequest.java.hbs` | `{Type}CreateRequest` | Create-operation payload DTO |
| `dtoForRangeRequest.java.hbs` | `{Type}RangeRequest` | Range/pagination query DTO |
| `dtoForQueryCustomizer.java.hbs` | `{Type}QueryCustomizer` | Filter/sort query customizer DTO |
| `enum.java.hbs` | `{EnumName}` | Enumeration implementing `hu.blackbelt.judo.sdk.Enumeration` |
| `operationApi.java.hbs` | `{TypeName}` | REST Assured operation wrapper with typed request/response |
| `apiClient.java.hbs` | `ApiClient` | Entry point with authentication, actor selection, and configuration |
| `json.java.hbs` | `JSON` | Dual Gson/Jackson serialization with type adapters |
| `gsonObjectMapper.java.hbs` | `GsonObjectMapper` | REST Assured ObjectMapper backed by Gson |
| `jacksonObjectMapper.java.hbs` | `JacksonObjectMapper` | REST Assured ObjectMapper backed by Jackson |

## Usage

Add the generator plugin to your Maven POM:

```xml
<plugin>
    <groupId>hu.blackbelt.judo.meta</groupId>
    <artifactId>judo-psm-generator-maven-plugin</artifactId>
    <version>${judo-meta-psm-version}</version>
    <executions>
        <execution>
            <id>execute-psm-rest-assured-test-api-generation</id>
            <phase>generate-sources</phase>
            <goals>
                <goal>generate</goal>
            </goals>
            <configuration>
                <uris>
                    <uri>mvn:hu.blackbelt.judo.generator:judo-psm-generator-restassured-api:${judo-psm-generator-restassured-version}</uri>
                </uris>
                <type>psm-restassured</type>
                <contextAccessor>hu.blackbelt.judo.psm.generator.restassured.api.StoredVariableHelper</contextAccessor>
                <scanPackages>
                    hu.blackbelt.judo.generator.commons,
                    hu.blackbelt.judo.psm.generator.restassured
                </scanPackages>
                <templateParameters>
                    <apiPrefix>com.example.api</apiPrefix>
                    <baseUrl>http://localhost:8181</baseUrl>
                    <authenticationBaseUrl>http://localhost:8080</authenticationBaseUrl>
                    <generateOptionalTypes>false</generateOptionalTypes>
                    <generatePayloadValidator>true</generatePayloadValidator>
                    <generateOpenApiAnnotations>true</generateOpenApiAnnotations>
                </templateParameters>
                <psm>
                    mvn:your.group:your-model-artifact:version!model-name.model
                </psm>
                <destination>${basedir}/target/generated-test-classes/psm/restassured</destination>
            </configuration>
        </execution>
    </executions>
</plugin>
```

Generated sources are written to the configured `<destination>` directory — typically `target/generated-test-classes/` or `target/generated-sources/`.

> **Note:** The `judo-psm-generator-maven-plugin` documentation is maintained in the [judo-meta-psm](https://github.com/BlackBeltTechnology/judo-meta-psm) repository.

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
```

**Requirements:** Java 21 (Zulu distribution recommended), Maven 3.9.4+

## Key Dependencies

```mermaid
graph LR
    subgraph "JUDO Platform"
        MetaPSM["judo-meta-psm\n(PSM metamodel)"]
        GenCommons["judo-generator-commons\n(Generator framework)"]
        SDK["judo-sdk-common"]
        DAO["judo-dao-api"]
        Dispatcher["judo-dispatcher-api"]
    end

    subgraph "External"
        Handlebars["Handlebars 4.1.2\n(Templates)"]
        RestAssured["REST Assured 4.0.0\n(HTTP client)"]
        Jackson["Jackson 2.17.2\n(JSON)"]
        Gson["Gson 2.11.0\n(JSON)"]
        Guava["Guava 30.0\n(Caching)"]
        SpEL["Spring Expression 5.0\n(Factory expressions)"]
    end

    subgraph "This Project"
        API["restassured-api"]
    end

    API --> MetaPSM
    API --> GenCommons
    API --> SDK
    API --> DAO
    API --> Dispatcher
    API --> Handlebars
    API --> RestAssured
    API --> Jackson
    API --> Gson
    API --> Guava
    API --> SpEL
```

## License

[Eclipse Public License 2.0](LICENSE.txt)

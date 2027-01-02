# AGENTS.md — `judo-psm-generator-restassured-api/src/main/resources/restassured/api`

Handlebars templates for the generated RestAssured client: the `ApiClient` entry point, the per-operation client classes, the request, response and query DTOs, enums, and the JSON and ObjectMapper helpers.

| File | Purpose |
| --- | --- |
| `apiClient.java.hbs` | Template for `ApiClient`: base URL constants per actor, authentication URLs and form-posting `auth...` methods for actors with a realm, and a `Config` with a request supplier. Auth and base-URL calls keep one `RequestSpecBuilder` that the new supplier modifies on every `get()`, so headers and base URI persist and accumulate. |
| `dto.java.hbs` | Template for response DTOs with fluent setters returning `this`, for embedded or mapped relations and for attributes that are not parametrised or default-value ones. Mapped transfer objects get `__deleteable`, `__updateable`, `__entityType`, `__identifier`, `__signedIdentifier`, `__version` and `__referenceId`. |
| `dtoForCreateRequest.java.hbs` | Template for create-request DTOs with fluent setters. Mapped entities get `__referenceId`. Relations that are not associations use create-request types; the others use response types. |
| `dtoForQueryCustomizer.java.hbs` | Template for query customizer DTOs with fluent setters over non-association relations and attributes that are not query, default-value or data-property attributes. The javadoc links the target by `classFqName`. |
| `dtoForRangeRequest.java.hbs` | Template for range request DTOs (`classNameForRangeRequest`) with fluent setters for all relations and all attributes, with no filter on attribute kind. |
| `enum.java.hbs` | Template for enums implementing `hu.blackbelt.judo.sdk.Enumeration`: constants with ordinal and name, `getByOrdinal(Integer)` with a switch that throws IllegalArgumentException for null or unknown values, and `getFqName()` with the logical name and `#`. |
| `gsonObjectMapper.java.hbs` | Template for `GsonObjectMapper`, a RestAssured `ObjectMapper` that delegates `serialize` and `deserialize` to the generated `JSON` class. The constructor is private; `gson()` is the factory. |
| `jacksonObjectMapper.java.hbs` | Template for `JacksonObjectMapper`, a RestAssured `ObjectMapper` using `JSON` `deserializeJackson` and `serializeJackson`. `JsonProcessingException` becomes RuntimeException: `deserialize` wraps it here, `serializeJackson` inside `JSON`. The factory is `get()`. |
| `json.java.hbs` | Template for the `JSON` class: a Gson instance with date, SQL date, OffsetDateTime, LocalDate and byte[] adapters, and a Jackson `ObjectMapper` with JSR-310, Jdk8 and Guava modules. `getDiscriminatorValue` and `getClassByDiscriminator` are private and unused. |
| `operationApi.java.hbs` | Template for one client class per transfer object with a nested class per operation: `execute` overloads, `executeAndReturnAsResponse` (with output), `body` (with input), `X-Judo-*` header setters, `reqSpec`. The Mask and SignedIdentifier setter javadocs name the `@param` `xJudoCountRecords`; the `body` javadoc says response body. |

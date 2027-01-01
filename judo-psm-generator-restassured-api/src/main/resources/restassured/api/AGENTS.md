# AGENTS.md — `judo-psm-generator-restassured-api/src/main/resources/restassured/api`

Handlebars templates for the generated RestAssured client: the `ApiClient` entry point, the per-operation client classes, the request, response and query DTOs, enums, and the JSON and ObjectMapper helpers.

| File | Purpose |
| --- | --- |
| `apiClient.java.hbs` | Template for `ApiClient`: base URL and authentication URL constants per actor, `auth...` methods that post form credentials, and a `Config` with a request supplier. Each auth or base-URL call wraps the previous supplier around the same `RequestSpecBuilder`, so the Authorization header and base URI accumulate on one config. |
| `dto.java.hbs` | Template for response DTOs with fluent setters returning `this`, for embedded or mapped relations and non-response attributes. Mapped entities get `__deleteable`, `__updateable`, `__entityType`, `__identifier`, `__signedIdentifier`, `__version` and `__referenceId`. |
| `dtoForCreateRequest.java.hbs` | Template for create-request DTOs with fluent setters. Mapped entities get `__referenceId`. Relations that are not associations use create-request types; the others use response types. |
| `dtoForQueryCustomizer.java.hbs` | Template for query customizer DTOs with fluent setters over non-association relations and attributes that are not query, default-value or data-property attributes. The javadoc links the target by `classFqName`. |
| `dtoForRangeRequest.java.hbs` | Template for range request DTOs (`classNameForRangeRequest`) with fluent setters for all relations and all attributes, with no filter on attribute kind. |
| `enum.java.hbs` | Template for enums implementing `hu.blackbelt.judo.sdk.Enumeration`: constants with ordinal and name, `getByOrdinal(Integer)` with a switch that throws IllegalArgumentException for null or unknown values, and `getFqName()` with the logical name and `#`. |
| `gsonObjectMapper.java.hbs` | Template for `GsonObjectMapper`, a RestAssured `ObjectMapper` that delegates `serialize` and `deserialize` to the generated `JSON` class. The constructor is private; `gson()` is the factory. |
| `jacksonObjectMapper.java.hbs` | Template for `JacksonObjectMapper`, a RestAssured `ObjectMapper` using `JSON` `deserializeJackson` and `serializeJackson`. `deserialize` wraps `JsonProcessingException` in RuntimeException; `serialize` does not. The factory is `get()`. |
| `json.java.hbs` | Template for the `JSON` class: a Gson instance with date, SQL date, OffsetDateTime, LocalDate and byte[] adapters, and a Jackson `ObjectMapper` with JSR-310, Jdk8 and Guava modules. `getDiscriminatorValue` and `getClassByDiscriminator` are private and unused. |
| `operationApi.java.hbs` | Template for one client class per operation, with `execute` overloads, `executeAndReturnAsResponse`, `body`, the `X-Judo-*` header setters and `reqSpec`. The javadoc `@param` names of the X-Judo-Mask and X-Judo-SignedIdentifier setters are copied from the count-records setter, and the `body` javadoc says response body. |

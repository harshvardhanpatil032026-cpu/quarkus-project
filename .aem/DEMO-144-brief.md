# DEMO-144: API foundation and documentation (P1)

Configure REST endpoints, JSON handling, OpenAPI and Swagger UI. Ensure every endpoint is documented with request and response schemas and security requirements.

> The approved brief for this story, committed when the branch was created. The pull request is reviewed against the acceptance criteria below, so change them in the tool rather than here — edits to this file are not read back.

## Functional requirements

- Add quarkus-smallrye-openapi so the application serves its OpenAPI document at /q/openapi.
- Serve Swagger UI at /q/swagger-ui in the dev and test profiles and keep it out of prod unless explicitly enabled.
- Set the API's title, version and description in application.properties.
- Keep every endpoint consuming and producing application/json through the existing Jackson JSON handling.
- Document every endpoint with a summary, its request body schema and each response it can return.
- Document error responses with one shared ErrorResponse schema.
- Declare a bearer JWT security scheme and mark each protected endpoint with it; leave public endpoints without a requirement.
- Describe how to open the documentation and document a new endpoint in the README.

## Non-functional requirements

- Documentation is generated at build/startup from annotations; no runtime cost on requests.
- The documentation endpoints do not change the behaviour, status codes or payloads of any existing endpoint.
- The document is deterministic: the same code produces the same operations and schemas.

## Acceptance criteria

- quarkus-smallrye-openapi is declared in pom.xml and GET /q/openapi returns 200 with an OpenAPI 3 document.
- The OpenAPI info block has a title, version and description that come from application.properties.
- GET /q/swagger-ui returns the Swagger UI page in the dev and test profiles.
- The prod profile does not include Swagger UI unless quarkus.swagger-ui.always-include is explicitly set to true.
- Every operation in the OpenAPI document has a summary and at least one documented response.
- Every operation that takes a request body documents it with an application/json schema, including POST /users, POST /users/login and POST /firms.
- Every documented 400, 401, 403 and 404 response uses the ErrorResponse schema, which has a string property named message.
- The OpenAPI document declares an HTTP bearer security scheme named bearerAuth with bearer format JWT.
- POST /firms, GET /firms, GET /roles and GET /me list bearerAuth as a security requirement, and POST /users/login lists none.
- No response schema in the OpenAPI document contains a password or passwordHash property.
- The full existing test suite passes after the change, and existing endpoints behave as before.
- my-app/README.md says where to open Swagger UI and the OpenAPI document and how to document a new endpoint.

## Business rules

- The OpenAPI document is generated from the code and its annotations, never maintained as a separate hand-written file.
- Every endpoint declares what it needs: a bearer token and the permission that guards it, or nothing if it is public.
- Swagger UI is a development aid: available in dev and test, off in prod unless explicitly enabled.
- Responses never expose password or passwordHash, and the document must not describe them.

## Test-driven workflow

The acceptance criteria above were used to generate the tests below, committed alongside this brief. Build to make them pass — run them with the project's own test tools as you work, not only once at the end. Do not consider this story implemented until every one passes, or you have said here why one cannot be.

- `src/test/java/com/my/proj/resource/Criterion1_OpenApiDependencyAndDocumentTest.java`
- `src/test/java/com/my/proj/resource/Criterion2_InfoBlockComesFromApplicationPropertiesTest.java`
- `src/test/java/com/my/proj/resource/Criterion3_SwaggerUiServedInTestProfileTest.java`
- `src/test/java/com/my/proj/resource/Criterion4_SwaggerUiNotAlwaysIncludedInProdTest.java`
- `src/test/java/com/my/proj/resource/Criterion5_EveryOperationHasSummaryAndResponsesTest.java`
- `src/test/java/com/my/proj/resource/Criterion6_RequestBodiesAreDocumentedAsJsonTest.java`
- `src/test/java/com/my/proj/resource/Criterion7_ErrorResponsesUseErrorResponseSchemaTest.java`
- `src/test/java/com/my/proj/resource/Criterion8_BearerSecuritySchemeIsDeclaredTest.java`
- `src/test/java/com/my/proj/resource/Criterion9_ProtectedEndpointsRequireBearerAndLoginDoesNotTest.java`
- `src/test/java/com/my/proj/resource/Criterion10_NoResponseSchemaExposesPasswordsTest.java`
- `src/test/java/com/my/proj/resource/Criterion11_ExistingEndpointsBehaveAsBeforeTest.java`
- `src/test/java/com/my/proj/resource/Criterion12_ReadmeExplainsTheDocumentationTest.java`

## Test contract

What the tests above expect the code to provide. Each item must exist when the story is done; the pull request review checks them.

- Endpoints the tests call: `GET /q/openapi`, `GET /q/swagger-ui`, `POST /users/login`, `GET /firms`, `GET /me`

## Planned subtasks

- [backend] Declare the bearer security scheme and shared ErrorResponse schema (DEMO-218)
- [backend] Document the users endpoints (DEMO-219)
- [backend] Document the firms, roles and me endpoints (DEMO-220)
- [backend] Add the OpenAPI tests (DEMO-221)
- [backend] Update the README and run the full suite (DEMO-222)
- [backend] Add OpenAPI and Swagger UI and configure them (DEMO-217)


Open questions for the product owner (not answered yet). Do not invent an answer. Before writing code that depends on one, stop and ask the developer.
- Should Swagger UI be reachable in production behind authentication, or stay disabled there?
- Should the OpenAPI document be published as a build artifact for client developers?
# DEMO-227: Remove leftover Quarkus starter /hello endpoint

The project still contains the GreetingResource endpoint (GET /hello) and its test, GreetingResourceTest, from the Quarkus template. No approved story in .aem/ asks for this endpoint, and nothing else in my-app/src references it. This change deletes both files to keep the API surface limited to the documented stories.

> The approved brief for this story, committed when the branch was created. The pull request is reviewed against the acceptance criteria below, so change them in the tool rather than here — edits to this file are not read back.

## Functional requirements

- Remove the GreetingResource endpoint (GET /hello) from the codebase.
- Delete the associated GreetingResourceTest and GreetingResourceIT test classes.

## Non-functional requirements

- Ensure that the removal of the /hello endpoint does not affect other functionalities of the application.
- Maintain the existing test coverage for other endpoints and functionalities.

## Acceptance criteria

- The GreetingResource.java file should be deleted from the codebase.
- The GreetingResourceTest.java file should be deleted from the codebase.
- The GreetingResourceIT.java file should be deleted from the codebase.
- Running the application should not result in any errors related to the /hello endpoint.
- All other tests should pass successfully after the removal of the /hello endpoint.

## Business rules

- The /hello endpoint is not required for any approved story in the project.
- The API surface should be limited to the endpoints documented in the approved stories.

## Test-driven workflow

The acceptance criteria above were used to generate the tests below, committed alongside this brief. Build to make them pass — run them with the project's own test tools as you work, not only once at the end. Do not consider this story implemented until every one passes, or you have said here why one cannot be.

- `src/test/java/com/my/proj/resource/Criterion1Test.java`
- `src/test/java/com/my/proj/resource/Criterion2Test.java`
- `src/test/java/com/my/proj/resource/Criterion3Test.java`
- `src/test/java/com/my/proj/resource/Criterion4Test.java`
- `src/test/java/com/my/proj/resource/Criterion5Test.java`

## Test contract

What the tests above expect the code to provide. Each item must exist when the story is done; the pull request review checks them.

- Endpoints the tests call: `GET /hello`, `GET /users/email/JANE.DOE+TEST@example.com`

## Planned subtasks

- [other] Remove GreetingResource and associated test classes (DEMO-229)


Open questions for the product owner (not answered yet). Do not invent an answer. Before writing code that depends on one, stop and ask the developer.
- Are there any specific reasons why the /hello endpoint was included in the initial setup that we should be aware of?
- Is there any concern about removing the /hello endpoint, even though it is not referenced elsewhere in the codebase?
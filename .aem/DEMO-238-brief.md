# DEMO-238: Let users add their city to their profile

Users should be able to say which city they live in. It's optional, so nobody has to fill it in.

Requirements
- When creating or updating an account, a user can enter their city.
- If they leave it empty, that's fine. No city is stored.
- Extra spaces around the city are removed, and a city that is only spaces counts as empty.
- Only normal city names are accepted: letters, spaces, hyphens, apostrophes and full stops. Numbers or odd symbols are rejected with a clear message.
- A city name can be at most 100 characters.
- Wherever a user's details are shown, their city appears too, or is blank if they haven't set one.
- Updating other details, such as the name, doesn't erase the city.
- Users who already exist keep working as before, with no city.

> The approved brief for this story, committed when the branch was created. The pull request is reviewed against the acceptance criteria below, so change them in the tool rather than here — edits to this file are not read back.

## Functional requirements

- As a registered user, I can add or update my city in my profile.
- As a registered user, I can view my city in my profile details.
- As a registered user, updating other details in my profile does not erase my city.

## Non-functional requirements

- The city field is optional and can be left empty.
- Extra spaces around the city are removed, and a city that is only spaces counts as empty.
- Only normal city names are accepted: letters, spaces, hyphens, apostrophes, and full stops. Numbers or odd symbols are rejected with a clear message.
- A city name can be at most 100 characters.
- Users who already exist keep working as before, with no city.

## Acceptance criteria

- Given a valid city name, when a user adds or updates their city, then the city is stored in the database.
- Given an empty city field, when a user adds or updates their city, then no city is stored in the database.
- Given a city name with extra spaces, when a user adds or updates their city, then the extra spaces are removed before storing.
- Given a city name with only spaces, when a user adds or updates their city, then the city is considered empty and not stored.
- Given a city name with invalid characters (numbers or odd symbols), when a user adds or updates their city, then the update fails with a clear message 'Invalid city name'.
- Given a city name longer than 100 characters, when a user adds or updates their city, then the update fails with a clear message 'City name too long'.
- Given a user with an existing city, when updating other details, then the city remains unchanged.
- Given a user with no city, when updating other details, then the city remains unchanged.
- Given a user with an existing city, when viewing their profile, then the city is displayed.
- Given a user with no city, when viewing their profile, then the city field is blank.

## Business rules

- Users who already exist keep working as before, with no city.

## Test-driven workflow

The acceptance criteria above were used to generate the tests below, committed alongside this brief. Build to make them pass — run them with the project's own test tools as you work, not only once at the end. Do not consider this story implemented until every one passes, or you have said here why one cannot be.

- `src/test/java/com/my/proj/it/Criterion1IT.java`
- `src/test/java/com/my/proj/it/Criterion2IT.java`
- `src/test/java/com/my/proj/it/Criterion3IT.java`
- `src/test/java/com/my/proj/it/Criterion4IT.java`
- `src/test/java/com/my/proj/it/Criterion5IT.java`
- `src/test/java/com/my/proj/it/Criterion1IT.java`
- `src/test/java/com/my/proj/it/Criterion2IT.java`
- `src/test/java/com/my/proj/it/Criterion3IT.java`
- `src/test/java/com/my/proj/it/Criterion4IT.java`
- `src/test/java/com/my/proj/it/Criterion5IT.java`

## Test contract

What the tests above expect the code to provide. Each item must exist when the story is done; the pull request review checks them.

- Endpoints the tests call: `POST /users`, `PUT /users`, `GET /users/me`, `PUT /users/1`, `GET /users/1`

## Planned subtasks

- [other] Modify UserService to handle city updates (DEMO-247)
- [other] Add city field to User entity and migration (DEMO-245)
- [other] Update UpdateUserRequest DTO (DEMO-246)
- [other] Modify UserResource to handle city updates (DEMO-248)
- [other] Write tests for city functionality (DEMO-249)


Clarifications from the product owner (authoritative; follow these):
- Are there specific error messages required beyond 'Invalid city name' for security reasons? → no
- Should there be any additional complexity requirements for the city name (e.g., minimum length, special characters)? → no
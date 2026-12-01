# DEMO-80: Add an optional phone number to users

As an API consumer I want to store an optional phone number for a user, so that I can contact them without keeping the number in another system.

Add a phone field to the user. It is optional: users created without one stay valid, and existing users keep working with no phone number.

Acceptance criteria:
1. POST /users accepts an optional "phone". A user created without it is saved with no phone.
2. PUT /users/{id} can set, change or clear the phone.
3. GET /users and GET /users/{id} include "phone" in the response. It is null when none is set.
4. A phone with a format that isn't valid (letters, or fewer than 7 or more than 15 digits) returns 400. A leading "+" and spaces or dashes between digits are allowed.
5. Users that existed before this change are unaffected, and their phone is null.

> The approved brief for this story, committed when the branch was created. The pull request is reviewed against the acceptance criteria below, so change them in the tool rather than here — edits to this file are not read back.

## Functional requirements

- Add an optional phone number field to the User entity.
- Allow API consumers to create users with or without a phone number via POST /users.
- Enable updating the phone number of existing users via PUT /users/{id}.
- Include the phone number in responses from GET /users and GET /users/{id}, returning null if not set.

## Non-functional requirements

- The system should maintain backward compatibility with existing users who do not have a phone number.
- Ensure that adding or updating a phone number does not affect the performance of user creation, retrieval, or deletion operations.

## Acceptance criteria

- POST /users accepts an optional "phone" field. Users created without it are saved with no phone number.
- PUT /users/{id} can set, change, or clear the phone number.
- GET /users and GET /users/{id} include "phone" in the response, which is null when not set.
- A phone number that does not match the format (7 to 15 digits, optional leading "+", spaces or dashes allowed) returns a 400 error.
- Existing users before this change are unaffected and their phone field is null.

## Business rules

- The phone number is optional for user creation and updates.
- Invalid phone numbers should not be accepted, and an appropriate error response should be returned.

## Test-driven workflow

The acceptance criteria above were used to generate the tests below, committed alongside this brief. Build to make them pass — run them with the project's own test tools as you work, not only once at the end. Do not consider this story implemented until every one passes, or you have said here why one cannot be.

- `tests/api/DEMO-80/test-1.txt`
- `tests/api/DEMO-80/test-2.txt`
- `tests/api/DEMO-80/test-3.txt`
- `tests/api/DEMO-80/test-4.txt`
- `tests/api/DEMO-80/test-5.txt`

## Test contract

What the tests above expect the code to provide. Each item must exist when the story is done; the pull request review checks them.

- Endpoints the tests call: `POST /users`, `PUT /users/{id}`, `GET /users/{id}`, `GET /users`

## Planned subtasks

- [backend] Update UserService to handle phone number in user creation and update operations (DEMO-82)
- [backend] Implement validation for phone number format (DEMO-84)
- [backend] Write unit tests for phone number functionality (DEMO-85)
- [backend] Add phone number field to User entity and update database schema (DEMO-81)
- [backend] Update UserResource to include phone number in API responses (DEMO-83)


Open questions for the product owner (not answered yet). Do not invent an answer. Before writing code that depends on one, stop and ask the developer.
- Are there any specific formats for international phone numbers that should be supported?
- Should we enforce a particular format (e.g., E.164) for phone numbers, or is the current validation sufficient?
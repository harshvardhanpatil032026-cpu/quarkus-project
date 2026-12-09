# DEMO-239: Let users add a date of birth

Users can optionally share their date of birth on their profile. It's useful for age checks and birthday greetings later.

Requirements
- When creating or updating an account, a user can enter their date of birth. It's optional.
- A date of birth in the future is rejected with a clear message.
- A date that would make the user older than 120 years is rejected with a clear message.
- Wherever a user's details are shown, their date of birth appears too, or is blank if they haven't set one.
- Updating other details, such as the name, doesn't erase the date of birth.
- A user can remove their date of birth later.
- Users who already exist keep working as before, with no date of birth.

> The approved brief for this story, committed when the branch was created. The pull request is reviewed against the acceptance criteria below, so change them in the tool rather than here — edits to this file are not read back.

## Functional requirements

- As a registered user, I can optionally enter my date of birth when creating or updating my account.
- As a registered user, I can view my date of birth on my profile, or see it as blank if not set.
- As a registered user, I can remove my date of birth from my profile.
- As a registered user, my date of birth remains unchanged when I update other profile details.

## Non-functional requirements

- The system should validate the date of birth to ensure it is not in the future.
- The system should validate the date of birth to ensure the user is not older than 120 years.
- The system should not allow the date of birth to be included in any API responses or logs.

## Acceptance criteria

- A user can enter their date of birth when creating or updating their account.
- A user can view their date of birth on their profile, or see it as blank if not set.
- A user can remove their date of birth from their profile.
- Updating other profile details does not erase the date of birth.
- A date of birth in the future is rejected with a clear message.
- A date that would make the user older than 120 years is rejected with a clear message.
- Users who already exist keep working as before, with no date of birth.
- The date of birth is accepted in the format dd/mm/yyyy.
- The date of birth is only visible to the user themselves.

## Business rules

- Date of birth is optional for users.
- Date of birth should not be included in API responses or logs.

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

## Test contract

What the tests above expect the code to provide. Each item must exist when the story is done; the pull request review checks them.

- Endpoints the tests call: `POST /users`, `GET /users/email/john.doe@example.com`, `PUT /users/email/john.doe@example.com`, `GET /users/email/existing@example.com`, `GET /users/email/test@example.com`, `GET /users/email/other@example.com`

## Planned subtasks

- [other] Add date of birth field to User entity and migration (DEMO-240)
- [other] Update UserDTO and UpdateUserDTO to include date of birth (DEMO-241)
- [other] Implement date of birth validation in UserService (DEMO-242)
- [other] Update UserController to handle date of birth (DEMO-243)
- [other] Write tests for date of birth functionality (DEMO-244)


Clarifications from the product owner (authoritative; follow these):
- Is there a specific format for the date of birth input that should be enforced? → dd/mm/yyyy
- Should the date of birth be visible to other users or only to the user themselves? → only to the user themselves
- Should there be any restrictions on the date of birth based on the user's age for certain functionalities? → no
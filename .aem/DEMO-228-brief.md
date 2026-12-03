# DEMO-228: Assign and remove roles for users

The system stores permissions and roles, but there is no way to give a role to a user. This change adds endpoints to assign a role to a user (POST /users/{id}/roles) and to remove it (DELETE /users/{id}/roles/{roleCode}). Both require the role:assign permission. Each assignment records who made it and when. Assigning a role the user already has returns 409. An unknown user or role returns 404

> The approved brief for this story, committed when the branch was created. The pull request is reviewed against the acceptance criteria below, so change them in the tool rather than here — edits to this file are not read back.

## Functional requirements

- As a user with role:assign permission, I can assign a role to a user via POST /users/{id}/roles.
- As a user with role:assign permission, I can remove a role from a user via DELETE /users/{id}/roles/{roleCode}.
- The system should record who assigned a role and when it was assigned.

## Non-functional requirements

- The system should return a 409 Conflict status code when attempting to assign a role that the user already has.
- The system should return a 404 Not Found status code when attempting to assign or remove a role for an unknown user or role.
- The system should maintain the integrity of the existing user and role management system.

## Acceptance criteria

- POST /users/{id}/roles with a valid user ID and role code returns 200 OK and assigns the role to the user.
- POST /users/{id}/roles with a user ID that does not exist returns 404 Not Found.
- POST /users/{id}/roles with a role code that does not exist returns 404 Not Found.
- POST /users/{id}/roles with a role that the user already has returns 409 Conflict.
- DELETE /users/{id}/roles/{roleCode} with a valid user ID and role code returns 204 No Content and removes the role from the user.
- DELETE /users/{id}/roles/{roleCode} with a user ID that does not exist returns 404 Not Found.
- DELETE /users/{id}/roles/{roleCode} with a role code that does not exist returns 404 Not Found.

## Business rules

- Only users with the role:assign permission can assign or remove roles from other users.
- The system should maintain an audit log of role assignments and removals, including the timestamp and the user who made the change.

## Test-driven workflow

The acceptance criteria above were used to generate the tests below, committed alongside this brief. Build to make them pass — run them with the project's own test tools as you work, not only once at the end. Do not consider this story implemented until every one passes, or you have said here why one cannot be.

- `src/test/java/com/my/proj/resource/AssignRoleToUserTest.java`
- `src/test/java/com/my/proj/resource/AssignRoleToNonExistentUserTest.java`
- `src/test/java/com/my/proj/resource/AssignNonExistentRoleToUserTest.java`
- `src/test/java/com/my/proj/resource/AssignExistingRoleToUserTest.java`
- `src/test/java/com/my/proj/resource/RemoveRoleFromUserTest.java`
- `src/test/java/com/my/proj/resource/DeleteUserRoleNonExistentUserIT.java`
- `src/test/java/com/my/proj/resource/DeleteUserRoleNonExistentRoleIT.java`

## Test contract

What the tests above expect the code to provide. Each item must exist when the story is done; the pull request review checks them.

- Endpoints the tests call: `POST /users/1/roles/admin`, `POST /users/999/roles/admin`, `POST /users/1/roles/nonexistent`, `DELETE /users/1/roles/admin`, `DELETE /users/{id}/roles/{roleCode}`

## Planned subtasks

- [other] Document new endpoints (DEMO-237)
- [other] Implement POST /users/{id}/roles endpoint (DEMO-230)
- [other] Implement DELETE /users/{id}/roles/{roleCode} endpoint (DEMO-231)
- [other] Update UserRepository and RoleRepository (DEMO-232)
- [other] Create AssignRoleRequest and RemoveRoleRequest DTOs (DEMO-233)
- [other] Add Flyway migration for role assignment audit (DEMO-234)
- [other] Implement tests for role assignment and removal (DEMO-235)


Open questions for the product owner (not answered yet). Do not invent an answer. Before writing code that depends on one, stop and ask the developer.
- Should the system allow users to assign roles to themselves, or should this be restricted to other users?
- Should there be any restrictions on which roles can be assigned or removed, or should all roles be freely assignable?
- What is the expected behavior if a user with role:assign permission attempts to assign or remove a role they do not have themselves?
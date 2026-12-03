package com.my.proj.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Input of DELETE /users/{id}/roles/{roleCode}, built from the two path parameters. Both fields
 * are required.
 */
public record RemoveRoleRequest(
        @NotNull(message = "user id is required") Long userId,
        @NotBlank(message = "role code is required") String roleCode) {

    // Keep the privilege being removed out of logs; the user id is enough to trace a request.
    @Override
    public String toString() {
        return "RemoveRoleRequest[userId=" + userId + ", roleCode=***]";
    }
}

package com.my.proj.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.my.proj.entity.User;

/** Public view of a user. Deliberately has no password or password-hash field. */
public record UserResponse(Long id, String name, String email, String phone) {

    /** The view anyone with user:read may see: no date of birth. */
    public static UserResponse from(User user) {
        return new UserResponse(user.id, user.getName(), user.getEmail(), user.getPhone());
    }
}

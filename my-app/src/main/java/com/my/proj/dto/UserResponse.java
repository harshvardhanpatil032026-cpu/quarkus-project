package com.my.proj.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.my.proj.entity.User;

/**
 * Public view of a user. Deliberately has no password or password-hash field. The date of birth
 * (dd/mm/yyyy) is private: it is filled in only when the caller is that user, and left out of the
 * JSON otherwise (also when the user has not set one).
 */
public record UserResponse(Long id, String name, String email,
        @JsonInclude(JsonInclude.Include.NON_NULL) String dateOfBirth) {

    /** The view anyone with user:read may see: no date of birth. */
    public static UserResponse from(User user) {
        return new UserResponse(user.id, user.getName(), user.getEmail(), null);
    }

    /** The view for the user themselves, including their date of birth when set. */
    public static UserResponse fromForSelf(User user) {
        return new UserResponse(user.id, user.getName(), user.getEmail(),
                user.getDateOfBirth() == null ? null : DateOfBirth.format(user.getDateOfBirth()));
    }
}

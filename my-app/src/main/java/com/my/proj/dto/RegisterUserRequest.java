package com.my.proj.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(
        @NotBlank(message = "name is required") String name,
        @NotBlank(message = "email is required") @Email(message = "email must be a valid email address") String email,
        @NotBlank(message = "password is required") String password,
        @Size(max = UpdateUserRequest.MAX_CITY_LENGTH, message = UpdateUserRequest.CITY_TOO_LONG)
        @Pattern(regexp = UpdateUserRequest.CITY_PATTERN, message = UpdateUserRequest.CITY_INVALID)
        String city) {

    /** A missing or all-spaces city means "no city"; otherwise it is stored trimmed. */
    public RegisterUserRequest {
        if (city != null) {
            city = city.strip();
            if (city.isEmpty()) {
                city = null;
            }
        }
    }

    // Never expose the plain-text password, even if the request object is logged.
    @Override
    public String toString() {
        return "RegisterUserRequest[name=" + name + ", email=" + email + ", password=***, city=" + city + "]";
    }
}

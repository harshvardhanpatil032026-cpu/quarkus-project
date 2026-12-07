package com.my.proj.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Body of POST /users. Required: name, email, password. Optional: dateOfBirth, as dd/mm/yyyy.
 */
public record RegisterUserRequest(
        @NotBlank(message = "name is required") String name,
        @NotBlank(message = "email is required") @Email(message = "email must be a valid email address") String email,
        @NotBlank(message = "password is required") String password,
        @Pattern(regexp = DateOfBirth.FORMAT_REGEX, message = DateOfBirth.FORMAT_MESSAGE) String dateOfBirth) {

    // Never expose the plain-text password, even if the request object is logged.
    @Override
    public String toString() {
        return "RegisterUserRequest[name=" + name + ", email=" + email + ", password=***]";
    }
}

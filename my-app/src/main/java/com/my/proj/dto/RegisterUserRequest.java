package com.my.proj.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Used by POST /users. Required: name, email, password. Optional: phone (see {@link PhoneFormat}). */
public record RegisterUserRequest(
        @NotBlank(message = "name is required") String name,
        @NotBlank(message = "email is required") @Email(message = "email must be a valid email address") String email,
        @NotBlank(message = "password is required") String password,
        @Pattern(regexp = PhoneFormat.REGEX, message = PhoneFormat.MESSAGE) String phone) {

    public RegisterUserRequest {
        phone = PhoneFormat.normalise(phone);
    }

    public RegisterUserRequest(String name, String email, String password) {
        this(name, email, password, null);
    }

    // Never expose the plain-text password, even if the request object is logged.
    @Override
    public String toString() {
        return "RegisterUserRequest[name=" + name + ", email=" + email + ", password=***]";
    }
}

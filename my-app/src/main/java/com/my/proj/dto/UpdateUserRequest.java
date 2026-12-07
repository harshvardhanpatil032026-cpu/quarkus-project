package com.my.proj.dto;

import java.util.Locale;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Partial update of a user's details. A null field is left unchanged; at least one must be given.
 * A blank city clears the stored city. The name and city are trimmed and the email trimmed and lower-cased before validation.
 */
public record UpdateUserRequest(
        @Size(min = UpdateUserRequest.MIN_NAME_LENGTH, max = UpdateUserRequest.MAX_NAME_LENGTH,
                message = "name must be " + UpdateUserRequest.MIN_NAME_LENGTH + "-" + UpdateUserRequest.MAX_NAME_LENGTH
                        + " characters")
        @Pattern(regexp = "^[\\p{L}\\p{M} .'-]+$",
                message = "name may contain only letters, spaces, hyphens, apostrophes and periods")
        String name,
        @Email(message = "email must be a valid email address") String email,
        @Size(max = UpdateUserRequest.MAX_CITY_LENGTH, message = UpdateUserRequest.CITY_TOO_LONG)
        @Pattern(regexp = UpdateUserRequest.CITY_PATTERN, message = UpdateUserRequest.CITY_INVALID)
        String city) {

    public static final int MIN_NAME_LENGTH = 2;
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_CITY_LENGTH = 100;
    public static final String CITY_PATTERN = "^[\\p{L}\\p{M} .'-]*$";
    public static final String CITY_INVALID = "Invalid city name";
    public static final String CITY_TOO_LONG = "City name too long";

    public UpdateUserRequest {
        if (name != null) {
            name = name.strip();
        }
        if (city != null) {
            // null = leave unchanged; "" (blank input) = clear the stored city.
            city = city.strip();
        }
        if (email != null) {
            email = email.trim().toLowerCase(Locale.ROOT);
        }
    }

    @AssertTrue(message = "name, email or city is required")
    boolean isAnyFieldPresent() {
        return name != null || email != null || city != null;
    }

    @AssertTrue(message = "email must not be blank")
    boolean isEmailNotBlank() {
        return email == null || !email.isEmpty();
    }
}

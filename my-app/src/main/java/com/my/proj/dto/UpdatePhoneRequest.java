package com.my.proj.dto;

import jakarta.validation.constraints.Pattern;

/**
 * Body of PUT /users/{id}. The phone replaces the stored one: a valid value sets or changes it,
 * and null or blank clears it. Format: see {@link PhoneFormat}.
 */
public record UpdatePhoneRequest(
        @Pattern(regexp = PhoneFormat.REGEX, message = PhoneFormat.MESSAGE) String phone) {

    public UpdatePhoneRequest {
        phone = PhoneFormat.normalise(phone);
    }
}

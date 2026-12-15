package com.my.proj.dto;

/** Plain confirmation body, returned by POST /users/{id}/roles/{roleCode}. */
public record MessageResponse(String message) {
}

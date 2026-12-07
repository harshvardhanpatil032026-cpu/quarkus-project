package com.my.proj.dto;

import java.util.List;

/** The current user (city is null when unset) with their roles and permissions. Informational only: the server enforces access itself. */
public record MeResponse(Long id, String name, String email, String city, List<String> roles, List<String> permissions) {
}

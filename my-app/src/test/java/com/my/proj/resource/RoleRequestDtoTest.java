package com.my.proj.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.my.proj.dto.AssignRoleRequest;
import com.my.proj.dto.RemoveRoleRequest;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

/** DEMO-228: validation and the masked toString of the role request DTOs. */
public class RoleRequestDtoTest {

    final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validAssignRequestHasNoViolations() {
        assertTrue(validator.validate(new AssignRoleRequest(1L, "ADMIN")).isEmpty());
    }

    @Test
    void blankRoleCodeAndMissingUserIdAreRejectedWithClearMessages() {
        Set<ConstraintViolation<AssignRoleRequest>> violations = validator.validate(new AssignRoleRequest(null, " "));

        assertEquals(Set.of("user id is required", "role code is required"),
                violations.stream().map(ConstraintViolation::getMessage).collect(java.util.stream.Collectors.toSet()));
    }

    @Test
    void removeRequestValidatesTheSameWay() {
        assertTrue(validator.validate(new RemoveRoleRequest(1L, "ADMIN")).isEmpty());
        assertEquals(1, validator.validate(new RemoveRoleRequest(1L, "")).size());
    }

    @Test
    void toStringMasksTheRoleCode() {
        String assign = new AssignRoleRequest(7L, "SECRET_ROLE").toString();
        String remove = new RemoveRoleRequest(7L, "SECRET_ROLE").toString();

        assertFalse(assign.contains("SECRET_ROLE"));
        assertFalse(remove.contains("SECRET_ROLE"));
        assertEquals("AssignRoleRequest[userId=7, roleCode=***]", assign);
        assertEquals("RemoveRoleRequest[userId=7, roleCode=***]", remove);
    }
}

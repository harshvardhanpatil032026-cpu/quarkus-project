package com.my.proj.resource;

import java.net.URI;
import java.util.List;
import java.util.Set;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;

import com.my.proj.dto.AssignRoleRequest;
import com.my.proj.dto.ChangePasswordRequest;
import com.my.proj.dto.MessageResponse;
import com.my.proj.dto.RegisterUserRequest;
import com.my.proj.dto.RemoveRoleRequest;
import com.my.proj.dto.ResetPasswordRequest;
import com.my.proj.dto.UpdatePhoneRequest;
import com.my.proj.dto.UpdateUserRequest;
import com.my.proj.dto.UserResponse;
import com.my.proj.entity.User;
import com.my.proj.service.RoleAssignmentService;
import com.my.proj.service.UserService;

import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    private final UserService userService;
    private final RoleAssignmentService roleAssignmentService;
    private final JsonWebToken jwt;
    private final Validator validator;

    public UserResource(UserService userService, RoleAssignmentService roleAssignmentService, JsonWebToken jwt,
            Validator validator) {
        this.userService = userService;
        this.roleAssignmentService = roleAssignmentService;
        this.jwt = jwt;
        this.validator = validator;
    }

    @GET
    @RolesAllowed("user:read")
    public List<UserResponse> getUsers() {
        return userService.getAllUsers().stream().map(this::view).toList();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed("user:read")
    public UserResponse getUser(@PathParam("id") Long id) {
        return view(userService.getUserById(id));
    }

    /** 200 with the user's details; 404 "User not found with email: ..." when none matches (case-insensitive). */
    @GET
    @Path("/email/{email}")
    @RolesAllowed("user:read")
    public UserResponse getUserByEmail(@PathParam("email") String email) {
        return view(userService.getUserByEmail(email));
    }

    @POST
    @RolesAllowed("user:create")
    public Response createUser(@Valid RegisterUserRequest request) {
        User created = userService.createUser(request.name(), request.email(), request.password(), request.phone());
        return Response.created(URI.create("/users/" + created.id)).entity(UserResponse.from(created)).build();
    }

    /** 204 after setting, changing or clearing (null/blank) the phone; 400 invalid phone; 404 unknown id. */
    @PUT
    @Path("/{id}")
    @RolesAllowed("user:update")
    public Response updatePhone(@PathParam("id") Long id,
            @NotNull(message = "request body is required") @Valid UpdatePhoneRequest request) {
        userService.updatePhone(id, request.phone());
        return Response.noContent().build();
    }

    /** 204 on success; 400 for invalid input or an unchanged password; 401 "Invalid email or password" otherwise. */
    @POST
    @Path("/reset-password")
    @PermitAll
    public Response resetPassword(@NotNull(message = "request body is required") @Valid ResetPasswordRequest request) {
        userService.resetPassword(request.email(), request.currentPassword(), request.newPassword());
        return Response.noContent().build();
    }

    /** 200 with the updated user; 400 listing every invalid field; 404 unknown user; 409 email taken. */
    @PATCH
    @Path("/email/{email}")
    @RolesAllowed("user:update")
    public UserResponse updateUser(@PathParam("email") String email,
            @NotNull(message = "request body is required") @Valid UpdateUserRequest request) {
        return view(userService.updateUser(email, request.name(), request.email(), request.dateOfBirth()));
    }

    /** 204 on success; 400 listing every broken rule; 401 "Invalid email or password". */
    @PUT
    @Path("/email/{email}/password")
    @PermitAll
    public Response changePassword(@PathParam("email") String email,
            @NotNull(message = "request body is required") ChangePasswordRequest request) {
        userService.changePassword(email, request.currentPassword(), request.newPassword());
        return Response.noContent().build();
    }

    /** 204 on success; 404 "User not found with email: ..." when none matches. */
    @DELETE
    @Path("/email/{email}")
    @RolesAllowed("user:delete")
    public Response deleteUserByEmail(@PathParam("email") String email) {
        userService.deleteUserByEmail(email);
        return Response.noContent().build();
    }

    /** 200 role assigned; 400 blank role code; 403 caller is the target user; 404 unknown user or role; 409 user already has the role. */
    @POST
    @Consumes(MediaType.WILDCARD) // no request body: the role is in the path
    @Path("/{id}/roles/{roleCode}")
    @RolesAllowed("role:assign")
    @Operation(summary = "Assign a role to a user",
            description = "Requires role:assign. Records who assigned the role and when. Nobody may change their own roles.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Role assigned",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @APIResponse(responseCode = "401", description = "Missing or invalid token"),
            @APIResponse(responseCode = "403", description = "Caller lacks role:assign, or is the target user"),
            @APIResponse(responseCode = "404", description = "Unknown user or role"),
            @APIResponse(responseCode = "409", description = "The user already has this role") })
    public MessageResponse assignRole(@PathParam("id") Long id, @PathParam("roleCode") String roleCode) {
        AssignRoleRequest request = validated(new AssignRoleRequest(id, roleCode));
        roleAssignmentService.assign(Long.valueOf(jwt.getSubject()), request.userId(), request.roleCode());
        return new MessageResponse("Role assigned successfully");
    }

    /** 204 role removed; 400 blank role code; 403 caller is the target user; 404 unknown user or role, or the user lacks the role. */
    @DELETE
    @Path("/{id}/roles/{roleCode}")
    @RolesAllowed("role:assign")
    @Operation(summary = "Remove a role from a user",
            description = "Requires role:assign. Records the removal. Nobody may change their own roles.")
    @APIResponses({
            @APIResponse(responseCode = "204", description = "Role removed"),
            @APIResponse(responseCode = "401", description = "Missing or invalid token"),
            @APIResponse(responseCode = "403", description = "Caller lacks role:assign, or is the target user"),
            @APIResponse(responseCode = "404", description = "Unknown user or role, or the user does not hold the role") })
    public Response removeRole(@PathParam("id") Long id, @PathParam("roleCode") String roleCode) {
        RemoveRoleRequest request = validated(new RemoveRoleRequest(id, roleCode));
        roleAssignmentService.remove(Long.valueOf(jwt.getSubject()), request.userId(), request.roleCode());
        return Response.noContent().build();
    }

    /** The caller's own record includes the date of birth; everyone else's never does. */
    private UserResponse view(User user) {
        boolean self = jwt.getSubject() != null && jwt.getSubject().equals(String.valueOf(user.id));
        return self ? UserResponse.fromForSelf(user) : UserResponse.from(user);
    }

    /** Runs bean validation on a request built from path parameters; failures become a 400 via ValidationExceptionMapper. */
    private <T> T validated(T request) {
        Set<ConstraintViolation<T>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
        return request;
    }
}

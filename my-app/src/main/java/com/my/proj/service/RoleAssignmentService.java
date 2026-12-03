package com.my.proj.service;

import java.time.Instant;

import com.my.proj.entity.Role;
import com.my.proj.entity.User;
import com.my.proj.entity.UserRole;
import com.my.proj.entity.UserRoleAudit;
import com.my.proj.entity.UserRoleAudit.Action;
import com.my.proj.exception.RoleAlreadyAssignedException;
import com.my.proj.exception.RoleNotFoundException;
import com.my.proj.exception.SelfRoleChangeException;
import com.my.proj.exception.UserNotFoundException;
import com.my.proj.repository.RoleRepository;
import com.my.proj.repository.UserRepository;
import com.my.proj.repository.UserRoleAuditRepository;
import com.my.proj.repository.UserRoleRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;

/**
 * Assigns roles to users and removes them (DEMO-228). Every change is recorded in the audit log
 * with the acting user and the time. Any role may be assigned, but nobody may change their own
 * roles.
 * 
 */
@ApplicationScoped
public class RoleAssignmentService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserRoleAuditRepository auditRepository;

    public RoleAssignmentService(UserRepository userRepository, RoleRepository roleRepository,
            UserRoleRepository userRoleRepository, UserRoleAuditRepository auditRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.auditRepository = auditRepository;
    }

    /**
     * @throws SelfRoleChangeException if the actor is the target user
     * @throws UserNotFoundException if the user does not exist
     * @throws RoleNotFoundException if the role does not exist
     * @throws RoleAlreadyAssignedException if the user already holds the role
     */
    @Transactional
    public void assign(Long actorId, Long userId, String roleCode) {
        rejectSelf(actorId, userId);
        User user = findUser(userId);
        Role role = findRole(roleCode);
        if (userRoleRepository.findByUserAndRole(userId, role.getId()) != null) {
            throw new RoleAlreadyAssignedException();
        }
        UserRole grant = new UserRole();
        grant.setUser(user);
        grant.setRole(role);
        grant.setAssignedBy(userRepository.findById(actorId));
        grant.setAssignedAt(Instant.now());
        try {
            userRoleRepository.persistAndFlush(grant);
        } catch (PersistenceException e) {
            // Lost a race with a concurrent identical assignment (unique user/role constraint).
            throw new RoleAlreadyAssignedException();
        }
        auditRepository.persist(UserRoleAudit.of(userId, role.getCode(), Action.ASSIGNED, actorId));
    }

    /**
     * Removes the role from the user. Removing a role the user does not hold is also a 404
     * ({@link RoleNotFoundException}): there is no such role on the user to remove.
     *
     * @throws SelfRoleChangeException if the actor is the target user
     * @throws UserNotFoundException if the user does not exist
     * @throws RoleNotFoundException if the role does not exist or the user does not hold it
     */
    @Transactional
    public void remove(Long actorId, Long userId, String roleCode) {
        rejectSelf(actorId, userId);
        findUser(userId);
        Role role = findRole(roleCode);
        UserRole grant = userRoleRepository.findByUserAndRole(userId, role.getId());
        if (grant == null) {
            throw new RoleNotFoundException();
        }
        userRoleRepository.delete(grant);
        auditRepository.persist(UserRoleAudit.of(userId, role.getCode(), Action.REMOVED, actorId));
    }

    private static void rejectSelf(Long actorId, Long userId) {
        if (actorId.equals(userId)) {
            throw new SelfRoleChangeException();
        }
    }

    private User findUser(Long userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new UserNotFoundException(userId);
        }
        return user;
    }

    private Role findRole(String roleCode) {
        Role role = roleRepository.findByCode(roleCode);
        if (role == null) {
            throw new RoleNotFoundException();
        }
        return role;
    }
}

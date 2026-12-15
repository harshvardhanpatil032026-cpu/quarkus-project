package com.my.proj.repository;

import com.my.proj.entity.UserRoleAudit;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UserRoleAuditRepository implements PanacheRepository<UserRoleAudit> {
}

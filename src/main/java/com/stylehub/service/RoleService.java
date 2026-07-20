package com.stylehub.service;

import java.util.List;
import java.util.Optional;

import com.stylehub.entity.Role;
import com.stylehub.enums.RoleType;

public interface RoleService {

    Role saveRole(Role role);

    Optional<Role> getRoleById(Long id);

    Optional<Role> getRoleByRoleName(RoleType roleType);

    List<Role> getAllRoles();

    void deleteRole(Long id);

    boolean existsByRoleName(RoleType roleType);
}
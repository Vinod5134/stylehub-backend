package com.stylehub.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.stylehub.entity.Role;
import com.stylehub.enums.RoleType;
import com.stylehub.repository.RoleRepository;
import com.stylehub.service.RoleService;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {


    private final RoleRepository roleRepository;


    @Override
    public Role saveRole(Role role) {

        return roleRepository.save(role);
    }


    @Override
    public Optional<Role> getRoleById(Long id) {

        return roleRepository.findById(id);
    }


    @Override
    public Optional<Role> getRoleByRoleName(RoleType roleType) {

        return roleRepository.findByRoleName(roleType);
    }


    @Override
    public List<Role> getAllRoles() {

        return roleRepository.findAll();
    }


    @Override
    public void deleteRole(Long id) {

        roleRepository.deleteById(id);
    }


    @Override
    public boolean existsByRoleName(RoleType roleType) {

        return roleRepository.findByRoleName(roleType).isPresent();
    }

}
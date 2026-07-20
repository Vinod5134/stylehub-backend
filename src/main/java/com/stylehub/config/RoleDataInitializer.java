package com.stylehub.config;

import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.stylehub.entity.Role;
import com.stylehub.enums.RoleType;
import com.stylehub.repository.RoleRepository;

@Component
public class RoleDataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public RoleDataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) throws Exception {

        if (!roleRepository.existsByRoleName(RoleType.ROLE_ADMIN)) {

            Role adminRole = Role.builder()
                    .roleName(RoleType.ROLE_ADMIN)
                    .description("Administrator Role")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            roleRepository.save(adminRole);
        }

        if (!roleRepository.existsByRoleName(RoleType.ROLE_CUSTOMER)) {

            Role customerRole = Role.builder()
                    .roleName(RoleType.ROLE_CUSTOMER)
                    .description("Customer Role")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            roleRepository.save(customerRole);
        }

        System.out.println("Default roles initialized successfully.");
    }
}
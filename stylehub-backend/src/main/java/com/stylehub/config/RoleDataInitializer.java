package com.stylehub.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.stylehub.entity.Role;
import com.stylehub.enums.RoleType;
import com.stylehub.repository.RoleRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Component
@RequiredArgsConstructor
public class RoleDataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {

        if (!roleRepository.existsByRoleName(RoleType.ROLE_ADMIN)) {
            roleRepository.save(Role.builder()
                    .roleName(RoleType.ROLE_ADMIN)
                    .description("Administrator with full access")
                    .build());
            log.info("ROLE_ADMIN created.");
        }

        if (!roleRepository.existsByRoleName(RoleType.ROLE_CUSTOMER)) {
            roleRepository.save(Role.builder()
                    .roleName(RoleType.ROLE_CUSTOMER)
                    .description("Customer with standard access")
                    .build());
            log.info("ROLE_CUSTOMER created.");
        }

        log.info("Role initialization complete.");
    }
}

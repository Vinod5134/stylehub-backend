package com.stylehub.service.impl;


import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import com.stylehub.dto.RegisterRequest;
import com.stylehub.dto.RegisterResponse;
import com.stylehub.entity.Role;
import com.stylehub.entity.User;
import com.stylehub.enums.RoleType;
import com.stylehub.exception.UserAlreadyExistsException;
import com.stylehub.service.AuthService;
import com.stylehub.service.RoleService;
import com.stylehub.service.UserService;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {


    private final UserService userService;

    private final RoleService roleService;

    private final PasswordEncoder passwordEncoder;



    @Override
    public RegisterResponse registerUser(RegisterRequest request) {


        // 1. Check email already exists
        if(userService.existsByEmail(request.getEmail())) {

            throw new UserAlreadyExistsException(
                    "Email already registered"
            );
        }



        // 2. Check phone number already exists
        if(userService.existsByPhoneNumber(request.getPhoneNumber())) {

            throw new UserAlreadyExistsException(
                    "Phone number already registered"
            );
        }



        // 3. Get default role
        Role customerRole =
                roleService.getRoleByRoleName(
                        RoleType.ROLE_CUSTOMER
                )
                .orElseThrow(
                        () -> new RuntimeException(
                                "Default role not found"
                        )
                );



        // 4. Create User Entity
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )
                .phoneNumber(request.getPhoneNumber())
                .gender(request.getGender())
                .dateOfBirth(request.getDateOfBirth())
                .role(customerRole)
                .enabled(true)
                .emailVerified(false)
                .accountNonLocked(true)
                .accountNonExpired(true)
                .credentialsNonExpired(true)
                .createdAt(LocalDateTime.now())
                .build();



        // 5. Save User
        User savedUser =
                userService.saveUser(user);



        // 6. Return Response
        return RegisterResponse.builder()
                .userId(savedUser.getId())
                .message("Registration successful")
                .email(savedUser.getEmail())
                .build();

    }

}
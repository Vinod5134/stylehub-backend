package com.stylehub.service.impl;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stylehub.dto.ForgotPasswordRequest;
import com.stylehub.dto.LoginRequest;
import com.stylehub.dto.LoginResponse;
import com.stylehub.dto.MessageResponse;
import com.stylehub.dto.RegisterRequest;
import com.stylehub.dto.RegisterResponse;
import com.stylehub.dto.ResetPasswordRequest;
import com.stylehub.entity.Role;
import com.stylehub.entity.User;
import com.stylehub.enums.RoleType;
import com.stylehub.exception.EmailNotVerifiedException;
import com.stylehub.exception.InvalidCredentialsException;
import com.stylehub.exception.InvalidTokenException;
import com.stylehub.exception.UserAlreadyExistsException;
import com.stylehub.security.CustomUserDetails;
import com.stylehub.security.CustomUserDetailsService;
import com.stylehub.security.JwtService;
import com.stylehub.service.AuthService;
import com.stylehub.service.EmailService;
import com.stylehub.service.RoleService;
import com.stylehub.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final int VERIFICATION_TOKEN_HOURS = 24;
    private static final int RESET_TOKEN_HOURS = 1;

    private final UserService userService;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final EmailService emailService;

    @Override
    @Transactional
    public RegisterResponse registerUser(RegisterRequest request) {

        if (userService.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered");
        }

        if (userService.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new UserAlreadyExistsException("Phone number already registered");
        }

        Role customerRole = roleService.getRoleByRoleName(RoleType.ROLE_CUSTOMER)
                .orElseThrow(() -> new RuntimeException("Default role not found"));

        String verificationToken = UUID.randomUUID().toString();

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .gender(request.getGender())
                .dateOfBirth(request.getDateOfBirth())
                .role(customerRole)
                .enabled(true)
                .emailVerified(false)
                .accountNonLocked(true)
                .accountNonExpired(true)
                .credentialsNonExpired(true)
                .verificationToken(verificationToken)
                .verificationTokenExpiry(LocalDateTime.now().plusHours(VERIFICATION_TOKEN_HOURS))
                .build();

        User savedUser = userService.saveUser(user);
        emailService.sendVerificationEmail(savedUser);

        return RegisterResponse.builder()
                .userId(savedUser.getId())
                .message("Registration successful. Please verify your email.")
                .email(savedUser.getEmail())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse loginUser(LoginRequest request) {

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (BadCredentialsException ex) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        User user = ((CustomUserDetails) userDetails).getUser();

        if (!user.getEmailVerified()) {
            throw new EmailNotVerifiedException("Please verify your email before logging in");
        }

        String token = jwtService.generateToken(userDetails);

        return LoginResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole().getRoleName().name())
                .token(token)
                .message("Login successful")
                .build();
    }

    @Override
    @Transactional
    public MessageResponse verifyEmail(String token) {

        User user = userService.getUserByVerificationToken(token)
                .orElseThrow(() -> new InvalidTokenException("Invalid verification token"));

        if (user.getVerificationTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new InvalidTokenException("Verification token has expired");
        }

        user.setEmailVerified(true);
        user.setVerificationToken(null);
        user.setVerificationTokenExpiry(null);
        userService.saveUser(user);

        return MessageResponse.builder()
                .message("Email verified successfully. You can now login.")
                .build();
    }

    @Override
    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {

        userService.getUserByEmail(request.getEmail()).ifPresent(user -> {
            user.setResetToken(UUID.randomUUID().toString());
            user.setResetTokenExpiry(LocalDateTime.now().plusHours(RESET_TOKEN_HOURS));
            User savedUser = userService.saveUser(user);
            emailService.sendPasswordResetEmail(savedUser);
        });

        return MessageResponse.builder()
                .message("If the email exists, a password reset link has been sent.")
                .build();
    }

    @Override
    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {

        User user = userService.getUserByResetToken(request.getToken())
                .orElseThrow(() -> new InvalidTokenException("Invalid reset token"));

        if (user.getResetTokenExpiry() == null
                || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new InvalidTokenException("Reset token has expired");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userService.saveUser(user);

        return MessageResponse.builder()
                .message("Password reset successful. You can now login with your new password.")
                .build();
    }

}

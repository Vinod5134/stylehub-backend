package com.stylehub.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stylehub.dto.ChangePasswordRequest;
import com.stylehub.dto.MessageResponse;
import com.stylehub.dto.UserProfileRequest;
import com.stylehub.dto.UserProfileResponse;
import com.stylehub.entity.User;
import com.stylehub.exception.BadRequestException;
import com.stylehub.exception.ResourceNotFoundException;
import com.stylehub.exception.UserAlreadyExistsException;
import com.stylehub.repository.UserRepository;
import com.stylehub.service.UserService;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    // ── Internal persistence ──────────────────────────────────────────────────

    @Override
    public User saveUser(User user) {

        return userRepository.save(user);
    }


    // ── Lookup ────────────────────────────────────────────────────────────────

    @Override
    public Optional<User> getUserById(Long id) {

        return userRepository.findById(id);
    }

    @Override
    public Optional<User> getUserByEmail(String email) {

        return userRepository.findByEmail(email);
    }

    @Override
    public Optional<User> getUserByVerificationToken(String token) {

        return userRepository.findByVerificationToken(token);
    }

    @Override
    public Optional<User> getUserByResetToken(String token) {

        return userRepository.findByResetToken(token);
    }

    @Override
    public List<User> getAllUsers() {

        return userRepository.findAll();
    }

    @Override
    public boolean existsByEmail(String email) {

        return userRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByPhoneNumber(String phoneNumber) {

        return userRepository.existsByPhoneNumber(phoneNumber);
    }

    @Override
    public void deleteUser(Long id) {

        userRepository.deleteById(id);
    }


    // ── Profile API ───────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getMyProfile(String email) {

        User user = findUserByEmailOrThrow(email);
        return mapToProfileResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateMyProfile(String email, UserProfileRequest request) {

        User user = findUserByEmailOrThrow(email);

        // Phone number uniqueness check (only if changed)
        if (request.getPhoneNumber() != null
                && !request.getPhoneNumber().equals(user.getPhoneNumber())
                && userRepository.existsByPhoneNumber(request.getPhoneNumber())) {

            throw new UserAlreadyExistsException("Phone number already in use");
        }

        if (request.getFirstName() != null)   user.setFirstName(request.getFirstName());
        if (request.getLastName() != null)    user.setLastName(request.getLastName());
        if (request.getPhoneNumber() != null) user.setPhoneNumber(request.getPhoneNumber());
        if (request.getGender() != null)      user.setGender(request.getGender());
        if (request.getDateOfBirth() != null) user.setDateOfBirth(request.getDateOfBirth());

        return mapToProfileResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public MessageResponse changePassword(String email, ChangePasswordRequest request) {

        User user = findUserByEmailOrThrow(email);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        return MessageResponse.builder()
                .message("Password changed successfully")
                .build();
    }


    // ── Helpers ───────────────────────────────────────────────────────────────

    private User findUserByEmailOrThrow(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private UserProfileResponse mapToProfileResponse(User user) {

        return UserProfileResponse.builder()
                .userId(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .gender(user.getGender())
                .dateOfBirth(user.getDateOfBirth())
                .emailVerified(user.getEmailVerified())
                .role(user.getRole().getRoleName().name())
                .createdAt(user.getCreatedAt())
                .build();
    }

}

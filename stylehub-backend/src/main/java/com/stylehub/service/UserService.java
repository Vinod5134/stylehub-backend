package com.stylehub.service;

import java.util.List;
import java.util.Optional;

import com.stylehub.dto.ChangePasswordRequest;
import com.stylehub.dto.MessageResponse;
import com.stylehub.dto.UserProfileRequest;
import com.stylehub.dto.UserProfileResponse;
import com.stylehub.entity.User;


public interface UserService {

    // --- Internal persistence ---
    User saveUser(User user);

    // --- Lookup ---
    Optional<User> getUserById(Long id);

    Optional<User> getUserByEmail(String email);

    Optional<User> getUserByVerificationToken(String token);

    Optional<User> getUserByResetToken(String token);

    List<User> getAllUsers();

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    void deleteUser(Long id);

    // --- Profile API ---
    UserProfileResponse getMyProfile(String email);

    UserProfileResponse updateMyProfile(String email, UserProfileRequest request);

    MessageResponse changePassword(String email, ChangePasswordRequest request);

}

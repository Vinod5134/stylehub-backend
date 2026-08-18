package com.stylehub.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stylehub.dto.ChangePasswordRequest;
import com.stylehub.dto.MessageResponse;
import com.stylehub.dto.UserProfileRequest;
import com.stylehub.dto.UserProfileResponse;
import com.stylehub.service.UserService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserService userService;


    /**
     * GET /api/users/me
     * Returns the profile of the currently authenticated user.
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileResponse> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        UserProfileResponse response =
                userService.getMyProfile(userDetails.getUsername());

        return ResponseEntity.ok(response);
    }


    /**
     * PUT /api/users/me
     * Updates firstName, lastName, phoneNumber, gender, dateOfBirth.
     */
    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileResponse> updateMyProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UserProfileRequest request) {

        UserProfileResponse response =
                userService.updateMyProfile(userDetails.getUsername(), request);

        return ResponseEntity.ok(response);
    }


    /**
     * PATCH /api/users/me/change-password
     * Changes the password using the current password for verification.
     */
    @PatchMapping("/me/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<MessageResponse> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody ChangePasswordRequest request) {

        MessageResponse response =
                userService.changePassword(userDetails.getUsername(), request);

        return ResponseEntity.ok(response);
    }

}

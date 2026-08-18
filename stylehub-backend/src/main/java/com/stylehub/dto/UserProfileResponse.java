package com.stylehub.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.stylehub.enums.Gender;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileResponse {

    private Long userId;

    private String firstName;

    private String lastName;

    private String email;

    private String phoneNumber;

    private Gender gender;

    private LocalDate dateOfBirth;

    private Boolean emailVerified;

    private String role;

    private LocalDateTime createdAt;

}

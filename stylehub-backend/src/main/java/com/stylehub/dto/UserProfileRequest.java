package com.stylehub.dto;

import java.time.LocalDate;

import com.stylehub.enums.Gender;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileRequest {

    private String firstName;

    private String lastName;

    private String phoneNumber;

    private Gender gender;

    private LocalDate dateOfBirth;

}

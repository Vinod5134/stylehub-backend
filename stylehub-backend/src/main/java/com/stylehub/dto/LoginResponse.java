package com.stylehub.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class LoginResponse {

    private Long userId;

    private String email;

    private String role;

    private String token;

    private String message;

}

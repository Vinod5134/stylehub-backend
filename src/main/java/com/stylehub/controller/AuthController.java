package com.stylehub.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.stylehub.dto.RegisterRequest;
import com.stylehub.dto.RegisterResponse;
import com.stylehub.service.AuthService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {


    private final AuthService authService;


    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @RequestBody RegisterRequest request) {


        RegisterResponse response =
                authService.registerUser(request);


        return new ResponseEntity<>(
                response,
                HttpStatus.CREATED
        );
    }

}
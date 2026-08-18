package com.stylehub.service;

import com.stylehub.dto.ForgotPasswordRequest;
import com.stylehub.dto.LoginRequest;
import com.stylehub.dto.LoginResponse;
import com.stylehub.dto.MessageResponse;
import com.stylehub.dto.RegisterRequest;
import com.stylehub.dto.RegisterResponse;
import com.stylehub.dto.ResetPasswordRequest;

public interface AuthService {

    RegisterResponse registerUser(RegisterRequest request);

    LoginResponse loginUser(LoginRequest request);

    MessageResponse verifyEmail(String token);

    MessageResponse forgotPassword(ForgotPasswordRequest request);

    MessageResponse resetPassword(ResetPasswordRequest request);

}

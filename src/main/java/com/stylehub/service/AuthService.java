package com.stylehub.service;

import com.stylehub.dto.RegisterRequest;
import com.stylehub.dto.RegisterResponse;


public interface AuthService {


    RegisterResponse registerUser(RegisterRequest request);


}
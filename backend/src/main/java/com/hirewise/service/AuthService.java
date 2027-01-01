package com.hirewise.service;

import com.hirewise.dto.AuthResponse;
import com.hirewise.dto.LoginRequest;
import com.hirewise.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
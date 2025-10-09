package org.example.orderservice.service;

import org.example.orderservice.dto.AuthResponse;
import org.example.orderservice.dto.LoginRequest;
import org.example.orderservice.dto.RegisterRequest;
import org.example.orderservice.dto.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest registerRequest);

    AuthResponse login(LoginRequest loginRequest);

    AuthResponse refresh(String refreshToken);

}

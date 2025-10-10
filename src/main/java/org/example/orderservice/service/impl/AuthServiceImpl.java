package org.example.orderservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.dto.AuthResponse;
import org.example.orderservice.dto.LoginRequest;
import org.example.orderservice.dto.RegisterRequest;
import org.example.orderservice.dto.UserResponse;
import org.example.orderservice.entity.User;
import org.example.orderservice.exception.InvalidRefreshTokenException;
import org.example.orderservice.security.CustomUserDetails;
import org.example.orderservice.security.jwt.JwtTokenProvider;
import org.example.orderservice.service.AuthService;
import org.example.orderservice.service.UserService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    /**
     *
     * @param registerRequest
     * @return
     */

    @Override
    public UserResponse register(RegisterRequest registerRequest) {
        return userService.createUser(registerRequest);
    }

    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                loginRequest.username(), loginRequest.password());

        CustomUserDetails customUserDetails = (CustomUserDetails) authenticationManager
                .authenticate(authToken).getPrincipal();
        User user = customUserDetails.getUser();

        String token = jwtTokenProvider.generateToken(user.getUsername());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getUsername());

        return new AuthResponse(token, refreshToken, user.getUsername(), user.getRole().name());
    }

    @Override
    public AuthResponse refresh(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new InvalidRefreshTokenException();
        }

        String username = jwtTokenProvider.getUsernameFromToken(refreshToken);
        String token = jwtTokenProvider.generateToken(username);

        UserResponse user = userService.getByUsername(username);


        return new AuthResponse(token, refreshToken, username, user.role().toString());
    }
}

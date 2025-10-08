package org.example.orderservice.service;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.dto.AuthResponse;
import org.example.orderservice.dto.LoginRequest;
import org.example.orderservice.dto.RegisterRequest;
import org.example.orderservice.dto.UserResponse;
import org.example.orderservice.entity.User;
import org.example.orderservice.mapper.UserMapper;
import org.example.orderservice.security.jwt.JwtTokenProvider;
import org.example.orderservice.security.CustomUserDetails;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public UserResponse register(RegisterRequest registerRequest) {
        return userService.createUser(registerRequest);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest loginRequest) {
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                loginRequest.username(), loginRequest.password());

        CustomUserDetails customUserDetails = (CustomUserDetails) authenticationManager
                .authenticate(authToken).getPrincipal();
        User user = customUserDetails.getUser();

        String token = jwtTokenProvider.generateToken(user.getUsername());

        return new AuthResponse(token, user.getUsername(), user.getRole().name());
    }

    public UserResponse getInfoCurrentUser() {
        return userMapper.userToUserResponse(userService.getCurrentUser());
    }
}

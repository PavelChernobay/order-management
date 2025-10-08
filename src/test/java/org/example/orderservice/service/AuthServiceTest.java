package org.example.orderservice.service;

import org.example.orderservice.dto.AuthResponse;
import org.example.orderservice.dto.LoginRequest;
import org.example.orderservice.dto.RegisterRequest;
import org.example.orderservice.dto.UserResponse;
import org.example.orderservice.entity.Role;
import org.example.orderservice.entity.User;
import org.example.orderservice.mapper.UserMapper;
import org.example.orderservice.security.CustomUserDetails;
import org.example.orderservice.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String INVALID_USERNAME_OR_PASSWORD = "Invalid username or password";
    private static final String USERNAME = "username";
    private static final String TOKEN = "token";
    private static final String PASSWORD = "password";

    private LoginRequest loginRequest;
    private User user;
    private RegisterRequest registerRequest;
    private UserResponse userResponse;
    private CustomUserDetails customUserDetails;

    @Mock
    private UserService userService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    public void setUp() {
        loginRequest = new LoginRequest(USERNAME, PASSWORD);
        user = User.builder()
                .id(UUID.randomUUID())
                .username(USERNAME)
                .role(Role.USER)
                .build();
        registerRequest = new RegisterRequest(USERNAME, PASSWORD);
        userResponse = new UserResponse(UUID.randomUUID(), USERNAME, Role.USER);
        customUserDetails = new CustomUserDetails(user);
    }

    @Test
    void testRegisterSuccess() {
        when(userService.createUser(registerRequest)).thenReturn(userResponse);
        UserResponse actualResult = authService.register(registerRequest);

        verify(userService).createUser(registerRequest);
        assertThat(actualResult).isEqualTo(userResponse);
    }

    @Test
    void testLoginSuccess() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(customUserDetails);
        when(jwtTokenProvider.generateToken(USERNAME)).thenReturn(TOKEN);

        AuthResponse result = authService.login(loginRequest);

        verify(authenticationManager, times(1))
                .authenticate(argThat(arg ->
                        arg instanceof UsernamePasswordAuthenticationToken
                                && USERNAME.equals(arg.getPrincipal())
                                && PASSWORD.equals(arg.getCredentials())
                ));
        verify(jwtTokenProvider, times(1)).generateToken(USERNAME);

        assertThat(result).isNotNull();
        assertThat(result.token()).isEqualTo(TOKEN);
        assertThat(result.role()).isEqualTo(Role.USER.toString());
        assertThat(result.username()).isEqualTo(USERNAME);
    }

    @Test
    void testLoginWhenAuthenticationFails() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException(INVALID_USERNAME_OR_PASSWORD));

        Exception exception = assertThrows(BadCredentialsException.class,
                () -> authService.login(loginRequest));
        assertEquals(INVALID_USERNAME_OR_PASSWORD, exception.getMessage());

        verify(jwtTokenProvider, never()).generateToken(anyString());
    }

    @Test
    void testLoginWhenPrincipalIsNull() {
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(null);

        assertThrows(NullPointerException.class, () -> authService.login(loginRequest));

        verify(jwtTokenProvider, never()).generateToken(anyString());
    }

    @Test
    void testLoginWhenJwtProviderThrows() {
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(customUserDetails);
        when(jwtTokenProvider.generateToken(USERNAME)).thenThrow(RuntimeException.class);

        assertThrows(RuntimeException.class, () -> authService.login(loginRequest));

        verify(jwtTokenProvider, times(1)).generateToken(USERNAME);
    }

    @Test
    void testGetInfoCurrentUser() {
        when(userService.getCurrentUser()).thenReturn(user);
        when(userMapper.userToUserResponse(user)).thenReturn(userResponse);

        UserResponse result = authService.getInfoCurrentUser();

        assertThat(result).isEqualTo(userResponse);

        verify(userService, times(1)).getCurrentUser();
        verify(userMapper, times(1)).userToUserResponse(user);
    }
}
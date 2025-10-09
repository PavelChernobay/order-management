package org.example.orderservice.service;

import org.example.orderservice.dto.AuthResponse;
import org.example.orderservice.dto.LoginRequest;
import org.example.orderservice.dto.RegisterRequest;
import org.example.orderservice.dto.UserResponse;
import org.example.orderservice.entity.Role;
import org.example.orderservice.entity.User;
import org.example.orderservice.exception.InvalidRefreshTokenException;
import org.example.orderservice.security.CustomUserDetails;
import org.example.orderservice.security.jwt.JwtTokenProvider;
import org.example.orderservice.service.impl.AuthServiceImpl;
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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    private static final String INVALID_USERNAME_OR_PASSWORD = "Invalid username or password";
    private static final String USERNAME = "username";
    private static final String TOKEN = "token";
    private static final String REFRESH_TOKEN = "refreshToken";
    private static final String PASSWORD = "password";
    public static final String INVALID_OR_EXPIRED_REFRESH_TOKEN_PLEASE_LOG_IN_AGAIN = "Invalid or expired refresh token. Please log in again.";

    private LoginRequest loginRequest;
    private RegisterRequest registerRequest;
    private UserResponse userResponse;
    private CustomUserDetails customUserDetails;
    private User user;

    @Mock
    private UserService userService;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthServiceImpl authServiceImpl;

    @BeforeEach
    public void setUp() {
        loginRequest = new LoginRequest(USERNAME, PASSWORD);
        user = User.builder()
                .id(UUID.randomUUID())
                .username(USERNAME)
                .role(Role.USER)
                .build();
        registerRequest = new RegisterRequest(USERNAME, PASSWORD, PASSWORD);
        userResponse = new UserResponse(UUID.randomUUID(), USERNAME, Role.USER);
        customUserDetails = new CustomUserDetails(user);
    }

    @Test
    void testRegisterSuccess() {
        when(userService.createUser(registerRequest)).thenReturn(userResponse);
        UserResponse actualResult = authServiceImpl.register(registerRequest);

        verify(userService).createUser(registerRequest);
        assertThat(actualResult).isEqualTo(userResponse);
    }

    @Test
    void testLoginSuccess() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(customUserDetails);
        when(jwtTokenProvider.generateToken(USERNAME)).thenReturn(TOKEN);

        AuthResponse result = authServiceImpl.login(loginRequest);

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
                () -> authServiceImpl.login(loginRequest));
        assertEquals(INVALID_USERNAME_OR_PASSWORD, exception.getMessage());

        verify(jwtTokenProvider, never()).generateToken(anyString());
    }

    @Test
    void testLoginWhenPrincipalIsNull() {
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(null);

        assertThrows(NullPointerException.class, () -> authServiceImpl.login(loginRequest));

        verify(jwtTokenProvider, never()).generateToken(anyString());
    }

    @Test
    void testLoginWhenJwtProviderThrows() {
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(customUserDetails);
        when(jwtTokenProvider.generateToken(USERNAME)).thenThrow(RuntimeException.class);

        assertThrows(RuntimeException.class, () -> authServiceImpl.login(loginRequest));

        verify(jwtTokenProvider, times(1)).generateToken(USERNAME);
    }

    @Test
    void testRefreshSuccess() {
        when(jwtTokenProvider.validateToken(REFRESH_TOKEN)).thenReturn(true);
        when(jwtTokenProvider.getUsernameFromToken(REFRESH_TOKEN)).thenReturn(USERNAME);
        when(jwtTokenProvider.generateToken(USERNAME)).thenReturn(TOKEN);
        when(userService.getByUsername(USERNAME)).thenReturn(userResponse);

        AuthResponse result = authServiceImpl.refresh(REFRESH_TOKEN);

        assertEquals(TOKEN, result.token());
        assertEquals(REFRESH_TOKEN, result.refreshToken());
        assertEquals(USERNAME, result.username());
        assertEquals(user.getRole().toString(), result.role());

        verify(jwtTokenProvider, times(1)).validateToken(REFRESH_TOKEN);
        verify(jwtTokenProvider, times(1)).getUsernameFromToken(REFRESH_TOKEN);
        verify(jwtTokenProvider, times(1)).generateToken(USERNAME);
        verify(userService, times(1)).getByUsername(USERNAME);
    }

    @Test
    void testRefreshFailed() {
        doThrow(new InvalidRefreshTokenException()).when(jwtTokenProvider).validateToken(REFRESH_TOKEN);

        InvalidRefreshTokenException exception = assertThrows(InvalidRefreshTokenException.class,
                () -> authServiceImpl.refresh(REFRESH_TOKEN));

        assertEquals(INVALID_OR_EXPIRED_REFRESH_TOKEN_PLEASE_LOG_IN_AGAIN, exception.getMessage());

        verify(jwtTokenProvider, times(1)).validateToken(REFRESH_TOKEN);
        verify(jwtTokenProvider, never()).getUsernameFromToken(REFRESH_TOKEN);
        verify(jwtTokenProvider, never()).generateToken(USERNAME);
        verify(userService, never()).getByUsername(USERNAME);
    }

}
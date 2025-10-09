package org.example.orderservice.service;

import org.example.orderservice.dto.RegisterRequest;
import org.example.orderservice.dto.UserResponse;
import org.example.orderservice.entity.Role;
import org.example.orderservice.entity.User;
import org.example.orderservice.exception.UserNotFoundException;
import org.example.orderservice.mapper.UserMapper;
import org.example.orderservice.repository.UserRepository;
import org.example.orderservice.security.CustomUserDetails;
import org.example.orderservice.service.impl.UserServiceImpl;
import org.example.orderservice.validator.UserValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    private static final String USERNAME = "username";
    private static final String PASSWORD = "password";
    private static final String USER_NOT_FOUND = "User not found";
    private static final UUID ID = UUID.randomUUID();

    private RegisterRequest registerRequest;
    private User user;
    private UserResponse userResponse;


    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserValidator userValidator;

    @Mock
    private UserMapper userMapper;

    @Mock
    private Authentication authentication;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private UserServiceImpl userServiceImpl;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest(USERNAME, PASSWORD, PASSWORD);
        user = User.builder()
                .id(ID)
                .username(USERNAME)
                .password(PASSWORD)
                .role(Role.USER)
                .build();
        userResponse = new UserResponse(user.getId(), USERNAME, Role.USER);
    }

    @Test
    void testCreateUserSuccess() {
        doNothing().when(userValidator).checkUserNotExistsByUsername(registerRequest.username());
        when(userMapper.registerRequestToUser(registerRequest)).thenReturn(user);
        when(passwordEncoder.encode(PASSWORD)).thenReturn(PASSWORD);
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.userToUserResponse(user)).thenReturn(userResponse);

        UserResponse actual = userServiceImpl.createUser(registerRequest);

        assertThat(actual).isEqualTo(userResponse);

        verify(userValidator, times(1)).checkUserNotExistsByUsername(registerRequest.username());
        verify(userMapper, times(1)).registerRequestToUser(registerRequest);
        verify(passwordEncoder, times(1)).encode(PASSWORD);
        verify(userRepository, times(1)).save(user);
        verify(userMapper, times(1)).userToUserResponse(user);
    }

    @Test
    void testCreateUserAlreadyExists() {
        doThrow(new UserNotFoundException())
                .when(userValidator).checkUserNotExistsByUsername(registerRequest.username());

        Exception exception = assertThrows(UserNotFoundException.class,
                () -> userServiceImpl.createUser(registerRequest));

        assertEquals(USER_NOT_FOUND, exception.getMessage());

        verify(userValidator, times(1)).checkUserNotExistsByUsername(registerRequest.username());
        verify(userMapper, never()).registerRequestToUser(registerRequest);
        verify(passwordEncoder, never()).encode(PASSWORD);
        verify(userRepository, never()).save(user);
        verify(userMapper, never()).userToUserResponse(user);
    }

    @Test
    void testGetAllUsersSuccess() {
        int page = 0;
        int size = 2;
        String sortBy = "username";
        boolean ascending = true;
        User test = User.builder().id(ID).username("test").build();
        List<User> users = List.of(user, test);
        List<UserResponse> usersResponses = List.of(userResponse,
                new UserResponse(test.getId(), test.getUsername(), Role.USER));
        Page<User> userPage = new PageImpl<>(users);

        when(userRepository.findAll(any(Pageable.class))).thenReturn(userPage);
        when(userMapper.usersToUserResponses(users)).thenReturn(usersResponses);

        Page<UserResponse> result = userServiceImpl.getAllUsers(page, size, sortBy, ascending);

        assertThat(result.getContent()).isEqualTo(usersResponses);
        assertThat(result.getTotalElements()).isEqualTo(usersResponses.size());
        assertThat(result.getPageable().getPageNumber()).isEqualTo(page);
        assertThat(result.getPageable().getPageSize()).isEqualTo(size);

        verify(userRepository, times(1)).findAll(any(Pageable.class));
        verify(userMapper, times(1)).usersToUserResponses(users);
    }

    @Test
    void testDeleteUserByIdSuccess() {
        doNothing().when(userValidator).checkUserExistsById(ID);

        userServiceImpl.deleteUserById(ID);

        verify(userValidator, times(1)).checkUserExistsById(ID);
        verify(userRepository, times(1)).deleteById(ID);
    }

    @Test
    void testDeleteUserByIdNotFound() {
        doThrow(new UserNotFoundException()).when(userValidator).checkUserExistsById(ID);

        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> userServiceImpl.deleteUserById(ID));

        assertEquals(USER_NOT_FOUND, exception.getMessage());

        verify(userValidator, times(1)).checkUserExistsById(ID);
        verify(userRepository, never()).deleteById(ID);
    }

    @Test
    void testGetCurrentUserSuccess() {
        CustomUserDetails customUserDetails = new CustomUserDetails(user);
        when(authentication.getPrincipal()).thenReturn(customUserDetails);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        User result = userServiceImpl.getCurrentUser();

        assertThat(result).isEqualTo(user);
    }

    @Test
    void testGetInfoCurrentUser() {
        CustomUserDetails customUserDetails = new CustomUserDetails(user);
        when(authentication.getPrincipal()).thenReturn(customUserDetails);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(userMapper.userToUserResponse(user)).thenReturn(userResponse);

        UserResponse result = userServiceImpl.getInfoCurrentUser();

        assertThat(result).isEqualTo(userResponse);

        verify(userMapper, times(1)).userToUserResponse(user);
    }

    @Test
    void testGetByUsernameSuccess() {
        when(userValidator.checkUserExistsByUsername(USERNAME)).thenReturn(user);
        when(userMapper.userToUserResponse(user)).thenReturn(userResponse);

        UserResponse result = userServiceImpl.getByUsername(USERNAME);

        assertEquals(userResponse.username(), result.username());
        assertEquals(userResponse.role(), result.role());

        verify(userValidator, times(1)).checkUserExistsByUsername(USERNAME);
        verify(userMapper, times(1)).userToUserResponse(user);
    }

    @Test
    void testGetByUsernameFailed() {
        doThrow(new UserNotFoundException()).when(userValidator).checkUserExistsByUsername(USERNAME);

        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> userServiceImpl.getByUsername(USERNAME));

        assertEquals(USER_NOT_FOUND, exception.getMessage());

        verify(userValidator, times(1)).checkUserExistsByUsername(USERNAME);
        verify(userMapper, never()).userToUserResponse(user);
    }

}
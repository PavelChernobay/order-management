package org.example.orderservice.service;

import org.example.orderservice.dto.RegisterRequest;
import org.example.orderservice.dto.UserResponse;
import org.example.orderservice.entity.User;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface UserService {

    UserResponse createUser(RegisterRequest registerRequest);

    Page<UserResponse> getAllUsers(int page, int size, String sortBy, boolean ascending);

    void deleteUserById(UUID id);

    User getCurrentUser();

    UserResponse getInfoCurrentUser();

    UserResponse getByUsername(String username);
}

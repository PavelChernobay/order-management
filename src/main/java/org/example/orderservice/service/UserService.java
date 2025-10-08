package org.example.orderservice.service;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.dto.RegisterRequest;
import org.example.orderservice.dto.UserResponse;
import org.example.orderservice.entity.Role;
import org.example.orderservice.entity.User;
import org.example.orderservice.mapper.UserMapper;
import org.example.orderservice.repository.UserRepository;
import org.example.orderservice.security.CustomUserDetails;
import org.example.orderservice.validator.UserValidator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserValidator userValidator;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse createUser(RegisterRequest registerRequest) {
        userValidator.checkUserNotExistsByUsername(registerRequest.username());

        User user = userMapper.registerRequestToUser(registerRequest);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.USER);

        return userMapper.userToUserResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(int page, int size, String sortBy, boolean ascending) {
        Sort sort = ascending ?
                Sort.by(sortBy).ascending() :
                Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<User> userPage = userRepository.findAll(pageable);
        List<UserResponse> usersDtos = userMapper.usersToUserResponses(userPage.getContent());

        return new PageImpl<>(usersDtos, pageable, userPage.getTotalElements());
    }

    @Transactional
    public void deleteUserById(UUID id) {
        userValidator.checkUserExistsById(id);
        userRepository.deleteById(id);
    }

    public User getCurrentUser() {
        CustomUserDetails principal = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return principal.getUser();
    }

}

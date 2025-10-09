package org.example.orderservice.validator;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.entity.User;
import org.example.orderservice.exception.UserAlreadyExistsException;
import org.example.orderservice.exception.UserNotFoundException;
import org.example.orderservice.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserValidator {

    private final UserRepository userRepository;

    public void checkUserNotExistsByUsername(String username) {
        userRepository.findByUsername(username)
                .ifPresent(user -> {throw new UserAlreadyExistsException();});

    }

    public void checkUserExistsById(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException();
        }
    }

    public User checkUserExistsByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);
    }
}

package org.example.orderservice.mapper;

import org.example.orderservice.dto.RegisterRequest;
import org.example.orderservice.dto.UserResponse;
import org.example.orderservice.entity.User;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * Mapper для преобразования DTO пользователей в сущности и обратно.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    /**
     * Преобразует DTO регистрации в сущность пользователя.
     *
     * @param registerRequest DTO {@link RegisterRequest} регистрации
     * @return сущность User {@link User}
     */
    User registerRequestToUser(RegisterRequest registerRequest);

    /**
     * Преобразует DTO в сущность
     *
     * @param user сущность User {@link User}
     * @return DTO {@link UserResponse}
     */
    UserResponse userToUserResponse(User user);

    /**
     * Преобразует список сущностей пользователей в список DTO ответов.
     *
     * @param users список сущностей User {@link User}
     * @return список DTO UserResponse {@link UserResponse}
     */
    List<UserResponse> usersToUserResponses(List<User> users);

}

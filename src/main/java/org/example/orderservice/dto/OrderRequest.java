package org.example.orderservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
 * DTO для создания заказа.
 *
 * @param description описание заказа (не должно быть пустым, длина от 10 до 100 символов)
 */
@Builder
public record OrderRequest(

        @NotBlank(message = "You need to fill out the order description")
        @Size(min = 10, max = 100, message = "Description order must be between 10 and 100 characters")
        String description

) {
}

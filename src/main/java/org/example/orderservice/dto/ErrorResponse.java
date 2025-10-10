package org.example.orderservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * DTO для ответа с информацией об ошибке.
 *
 * @param value     код ошибки (например, HTTP-статус)
 * @param message   текстовое описание ошибки
 * @param timestamp время возникновения ошибки в формате "dd.MM.yyyy HH:mm:ss"
 */
public record ErrorResponse(
        int value,
        String message,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd.MM.yyyy HH:mm:ss")
        LocalDateTime timestamp
) {
}

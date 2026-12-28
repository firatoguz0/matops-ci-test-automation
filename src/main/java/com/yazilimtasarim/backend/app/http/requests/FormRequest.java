package com.yazilimtasarim.backend.app.http.requests;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import jakarta.servlet.ServletException;
import java.io.IOException;

@Component
public class FormRequest {
    private final Validator validator;

    public FormRequest(Validator validator) {
        this.validator = validator;
    }

    public <T> T read(ServerRequest request, Class<T> type) {
        if (!request.headers().contentType().map(MediaType.APPLICATION_JSON::isCompatibleWith).orElse(false)) {
            throw new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "application/json bekleniyor.");
        }
        try {
            T body = request.body(type);
            if (body == null) throw new ApiException(HttpStatus.BAD_REQUEST, "JSON gövdesi gerekli.");
            var violations = validator.validate(body);
            if (!violations.isEmpty()) throw new ConstraintViolationException(violations);
            return body;
        } catch (IOException | ServletException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "İstek gövdesi okunamadı.");
        }
    }

    public static Integer number(ServerRequest request, String key) {
        try {
            return request.param(key).map(Integer::valueOf).orElse(null);
        } catch (NumberFormatException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, key + " tam sayı olmalı.");
        }
    }

    public static long id(ServerRequest request) { return id(request, "id"); }

    public static long id(ServerRequest request, String key) {
        try {
            long value = Long.parseLong(request.pathVariable(key));
            if (value > 0) return value;
        } catch (NumberFormatException ignored) {
            // Negatif değerler ve sayı olmayan girdiler aynı yanıtı alır.
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "Geçerli bir id girin.");
    }
}

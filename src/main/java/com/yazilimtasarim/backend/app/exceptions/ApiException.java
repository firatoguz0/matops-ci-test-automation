package com.yazilimtasarim.backend.app.exceptions;

import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {
    public final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static ApiException invalid(String message) {
        return new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }

    public static ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, message);
    }

    public static ApiException forbidden() {
        return new ApiException(HttpStatus.FORBIDDEN, "Bu işlem için yetkiniz yok.");
    }

    public static ApiException missing(String entity) {
        return new ApiException(HttpStatus.NOT_FOUND, entity + " bulunamadı.");
    }
}

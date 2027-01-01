package com.yazilimtasarim.backend.app.exceptions;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.servlet.function.*;
import java.util.*;

public class Handler implements HandlerFilterFunction<ServerResponse, ServerResponse> {
    @Override
    public ServerResponse filter(ServerRequest request, HandlerFunction<ServerResponse> next) {
        try {
            return next.handle(request);
        } catch (ApiException e) {
            return error(e.status, e.getMessage());
        } catch (ConstraintViolationException e) {
            var fields = new TreeMap<String, String>();
            e.getConstraintViolations().forEach(v -> fields.put(v.getPropertyPath().toString(), v.getMessage()));
            return response(HttpStatus.UNPROCESSABLE_ENTITY, "Alanları kontrol edin.", fields);
        } catch (HttpMessageNotReadableException | InvalidMediaTypeException e) {
            return error(HttpStatus.BAD_REQUEST, "JSON gövdesi, alan adı veya veri tipi geçersiz.");
        } catch (DataIntegrityViolationException e) {
            return error(HttpStatus.CONFLICT, "Kayıt mevcut verilerle çakışıyor.");
        } catch (OptimisticLockingFailureException e) {
            // Kayıt okunduktan sonra başkası sildi. Örneğin oyuncu, onaylanmakta olan başvurusunu geri çekti.
            return error(HttpStatus.CONFLICT, "Kayıt bu sırada değişti. Sayfayı yenileyin.");
        } catch (Exception e) {
            // Yalnız yol yazılır. Adresin soru işaretinden sonrası, başlıklar ve gövde gizli bilgi taşıyabilir.
            LoggerFactory.getLogger(Handler.class).error("API işlem hatası: {} {}", request.method(), request.path(), e);
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "İstek işlenemedi.");
        }
    }

    public static ServerResponse error(HttpStatus status, String message) {
        return response(status, message, Map.of());
    }

    private static ServerResponse response(HttpStatus status, String message, Map<String, String> fields) {
        var response = ServerResponse.status(status).contentType(MediaType.APPLICATION_JSON);
        if (status == HttpStatus.UNAUTHORIZED) response.header("WWW-Authenticate", "Bearer");
        return response.body(Map.of("status", status.value(), "message", message, "errors", fields));
    }
}

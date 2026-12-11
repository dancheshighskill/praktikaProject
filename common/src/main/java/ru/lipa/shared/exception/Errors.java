package ru.lipa.shared.exception;

import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.Map;

@RestControllerAdvice
public class Errors {
    @ExceptionHandler(org.springframework.web.client.RestClientException.class)
    ResponseEntity<?> unavailable() {
        return ResponseEntity.status(503).body(Map.of("message", "Сервис временно недоступен"));
    }

    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<?> translate(DataAccessException ex) {
        if (ex.getMostSpecificCause() instanceof SQLException sql
                && sql.getSQLState() != null
                && sql.getSQLState().startsWith("23"))
            return ResponseEntity.status(409).body(Map.of("message", "Конфликт записи"));
        throw ex;
    }
}

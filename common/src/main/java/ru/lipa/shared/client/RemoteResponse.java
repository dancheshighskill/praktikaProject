package ru.lipa.shared.client;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

public final class RemoteResponse {
    private RemoteResponse() {}

    public static <T> T body(ResponseEntity<T> response) {
        T body = response.getBody();
        if (body == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        return body;
    }
}

package ru.lipa.shared.client;

import static ru.lipa.shared.client.RemoteResponse.body;

import jakarta.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserSessionClient {
    private final RestTemplate restTemplate;

    @Value("${modules.users.session}")
    private String sessionUrl;

    public void requireManager(HttpServletRequest req) {
        HttpHeaders headers = new HttpHeaders();
        String cookie = req.getHeader("Cookie");
        if (cookie == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        headers.set("Cookie", cookie);
        if (!Boolean.TRUE.equals(
                body(
                        restTemplate.exchange(
                                sessionUrl,
                                HttpMethod.GET,
                                new HttpEntity<>(headers),
                                Boolean.class))))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }
}

package ru.lipa.promotions.client;

import static ru.lipa.shared.client.RemoteResponse.body;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CatalogClient {
    private final RestTemplate restTemplate;

    @Value("${modules.catalog.dish}")
    private String url;

    public boolean dishExists(UUID id) {
        return body(restTemplate.getForEntity(url + id, Boolean.class));
    }
}

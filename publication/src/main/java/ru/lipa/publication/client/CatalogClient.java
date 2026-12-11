package ru.lipa.publication.client;

import static ru.lipa.shared.client.RemoteResponse.body;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import ru.lipa.publication.dto.exchange.*;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CatalogClient {
    private final RestTemplate restTemplate;

    @Value("${modules.catalog.snapshot}")
    private String snapshotUrl;

    @Value("${modules.catalog.categories}")
    private String categoriesUrl;

    public CatalogSnapshotDto snapshot() {
        return body(restTemplate.getForEntity(snapshotUrl, CatalogSnapshotDto.class));
    }

    public List<MenuCategoryDto> categories() {
        return Arrays.asList(
                body(restTemplate.getForEntity(categoriesUrl, MenuCategoryDto[].class)));
    }
}

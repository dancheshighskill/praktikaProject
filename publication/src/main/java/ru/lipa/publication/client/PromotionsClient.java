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
public class PromotionsClient {
    private final RestTemplate restTemplate;

    @Value("${modules.promotions.active}")
    private String activeUrl;

    public List<ActivePromotionDto> active() {
        return Arrays.asList(
                body(restTemplate.getForEntity(activeUrl, ActivePromotionDto[].class)));
    }
}

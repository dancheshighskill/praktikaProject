package ru.lipa.promotions.controller;

import jakarta.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;

import ru.lipa.promotions.service.*;
import ru.lipa.shared.client.UserSessionClient;
import ru.lipa.promotions.dto.*;
import ru.lipa.promotions.dto.exchange.ActivePromotionDto;

import java.util.*;

@RestController
@RequiredArgsConstructor
public class PromotionController {
    private final PromotionService service;
    private final UserSessionClient sessions;

    @GetMapping("/internal/active")
    public List<ActivePromotionDto> active() {
        return service.active();
    }

    @GetMapping("/api/admin/promotions")
    public List<PromotionDto> promotions(HttpServletRequest req) {
        sessions.requireManager(req);
        return service.promotions();
    }

    @PostMapping("/api/admin/promotions")
    public UUID promotion(@RequestBody Promotion p, HttpServletRequest req) {
        sessions.requireManager(req);
        return service.promotion(p);
    }
}

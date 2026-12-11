package ru.lipa.publication.controller;

import jakarta.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;

import ru.lipa.publication.service.*;
import ru.lipa.shared.client.UserSessionClient;
import ru.lipa.publication.dto.*;

import java.util.*;

@RestController
@RequiredArgsConstructor
public class OrderController {
    private final OrderService service;
    private final UserSessionClient sessions;

    @GetMapping("/api/orders/{id}/status")
    public Progress progress(
            @PathVariable UUID id,
            @RequestHeader(value = "X-Order-Key", required = false) String key) {
        return service.progress(id, key);
    }

    @PutMapping(value = "/api/admin/orders/{id}/status", consumes = "application/json")
    public Progress change(
            @PathVariable UUID id, @RequestBody Change change, HttpServletRequest req) {
        sessions.requireManager(req);
        return service.change(id, change);
    }

    @PostMapping(value = "/api/orders", consumes = "application/json")
    public Receipt create(@RequestBody Checkout input) {
        return service.create(input);
    }

    @GetMapping("/api/admin/orders")
    public List<Ticket> incoming(HttpServletRequest req) {
        sessions.requireManager(req);
        return service.incoming();
    }
}

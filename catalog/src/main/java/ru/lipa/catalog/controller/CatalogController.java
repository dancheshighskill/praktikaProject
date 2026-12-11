package ru.lipa.catalog.controller;

import jakarta.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;

import ru.lipa.catalog.service.*;
import ru.lipa.shared.client.UserSessionClient;
import ru.lipa.catalog.dto.*;
import ru.lipa.catalog.dto.exchange.*;

import java.util.*;

@RestController
@RequiredArgsConstructor
public class CatalogController {
    private final CatalogService service;
    private final UserSessionClient sessions;

    @GetMapping("/api/categories")
    public List<MenuCategoryDto> categories() {
        return service.categories();
    }

    @GetMapping("/internal/dishes/{id}")
    public Boolean exists(@PathVariable UUID id) {
        return service.exists(id);
    }

    @GetMapping("/internal/catalog")
    public CatalogSnapshotDto snapshot() {
        return service.snapshot();
    }

    @GetMapping("/api/admin/dishes")
    public List<DishView> dishes(HttpServletRequest req) {
        sessions.requireManager(req);
        return service.dishes();
    }

    @PostMapping("/api/admin/categories")
    public UUID category(@RequestBody Category item, HttpServletRequest req) {
        sessions.requireManager(req);
        return service.category(item);
    }

    @PostMapping("/api/admin/dishes")
    public UUID create(@RequestBody Dish item, HttpServletRequest req) {
        sessions.requireManager(req);
        return service.create(item);
    }

    @PutMapping("/api/admin/dishes/{id}")
    public void update(@PathVariable UUID id, @RequestBody Dish item, HttpServletRequest req) {
        sessions.requireManager(req);
        service.update(id, item);
    }
}

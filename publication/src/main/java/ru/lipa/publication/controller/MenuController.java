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
public class MenuController {
    private final MenuService service;
    private final UserSessionClient sessions;

    @GetMapping("/api/menu")
    public Menu menu() {
        return service.menu();
    }

    @GetMapping("/api/admin/order")
    public List<UUID> order(HttpServletRequest req) {
        sessions.requireManager(req);
        return service.order();
    }

    @PutMapping("/api/admin/order")
    public void saveOrder(@RequestBody List<UUID> ids, HttpServletRequest req) {
        sessions.requireManager(req);
        service.saveOrder(ids);
    }
}

package ru.lipa.users.controller;

import jakarta.servlet.http.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;

import ru.lipa.users.dto.*;
import ru.lipa.users.service.*;

import java.time.Duration;

@RestController
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accounts;

    private String token(HttpServletRequest req) {
        if (req.getCookies() != null)
            for (Cookie c : req.getCookies())
                if (c.getName().equals("LIPA_SESSION")) return c.getValue();
        return "";
    }

    private String cookie(String value, int minutes) {
        return ResponseCookie.from("LIPA_SESSION", value)
                .httpOnly(true)
                .sameSite("Strict")
                .path("/")
                .maxAge(Duration.ofMinutes(minutes))
                .build()
                .toString();
    }

    @PostMapping(value = "/api/login", consumes = "application/json")
    public ResponseEntity<Void> login(@RequestBody Login input, HttpServletRequest req) {
        String value = accounts.login(input, token(req));
        return ResponseEntity.ok().header("Set-Cookie", cookie(value, 30)).build();
    }

    @GetMapping("/api/session")
    public boolean session(HttpServletRequest req) {
        return accounts.session(token(req));
    }

    @PostMapping(value = "/api/logout", consumes = "application/json")
    public ResponseEntity<Void> logout(HttpServletRequest req) {
        accounts.logout(token(req));
        return ResponseEntity.ok().header("Set-Cookie", cookie("", 0)).build();
    }
}

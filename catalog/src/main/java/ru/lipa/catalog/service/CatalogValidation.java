package ru.lipa.catalog.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import ru.lipa.catalog.dto.Dish;

import java.math.BigDecimal;

final class CatalogValidation {
    private CatalogValidation() {}

    static String name(String value, int max) {
        if (value == null || value.isBlank() || value.trim().length() > max)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return value.trim();
    }

    static void validate(Dish d) {
        if (d.getCategoryId() == null
                || d.getVisible() == null
                || d.getPrice() == null
                || d.getPrice().signum() <= 0
                || d.getPrice().scale() > 2
                || d.getPrice().compareTo(new BigDecimal("99999999.99")) > 0
                || d.getDescription() == null
                || d.getDescription().length() > 600)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        name(d.getName(), 100);
    }
}

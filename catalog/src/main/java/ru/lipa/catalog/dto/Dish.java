package ru.lipa.catalog.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class Dish {
    private UUID categoryId;
    private String name;
    private String description;
    private BigDecimal price;
    private Boolean visible;
}

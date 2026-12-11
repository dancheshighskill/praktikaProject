package ru.lipa.sources.catalog.model;

import jakarta.persistence.*;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DishValues {
    private UUID categoryId;
    private String name;
    private String description;
    private BigDecimal price;
    private boolean visible;
}

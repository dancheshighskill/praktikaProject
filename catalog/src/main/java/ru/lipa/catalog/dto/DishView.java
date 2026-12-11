package ru.lipa.catalog.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DishView {
    private UUID id;

    @JsonProperty("category_id")
    private UUID categoryId;

    private String name;
    private String description;
    private BigDecimal price;
    private boolean visible;
}

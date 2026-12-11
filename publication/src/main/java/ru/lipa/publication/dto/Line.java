package ru.lipa.publication.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Line {
    @JsonProperty("dish_id")
    private UUID dishId;

    private String name;

    @JsonProperty("unit_price")
    private BigDecimal unitPrice;

    private int quantity;
}

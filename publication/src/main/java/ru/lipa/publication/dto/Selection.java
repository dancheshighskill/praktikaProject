package ru.lipa.publication.dto;

import jakarta.persistence.*;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Selection {
    private UUID dishId;
    private int quantity;
    private BigDecimal unitPrice;
}

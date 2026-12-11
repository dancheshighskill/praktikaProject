package ru.lipa.sources.publication.model;

import jakarta.persistence.*;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SavedOrder {
    private UUID id;
    private BigDecimal total;
    private String signature;
}

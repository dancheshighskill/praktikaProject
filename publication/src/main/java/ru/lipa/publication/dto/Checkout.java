package ru.lipa.publication.dto;

import jakarta.persistence.*;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Checkout {
    private UUID requestId;
    private int tableNumber;
    private List<Selection> items;
}

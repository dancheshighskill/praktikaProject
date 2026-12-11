package ru.lipa.catalog.dto.exchange;

import jakarta.persistence.*;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuCategoryDto {
    private UUID id;
    private String name;
}

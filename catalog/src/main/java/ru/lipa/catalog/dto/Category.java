package ru.lipa.catalog.dto;

import jakarta.persistence.*;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Category {
    private String name;
}

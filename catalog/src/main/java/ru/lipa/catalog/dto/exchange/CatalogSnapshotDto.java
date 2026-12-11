package ru.lipa.catalog.dto.exchange;

import jakarta.persistence.*;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CatalogSnapshotDto {
    private List<MenuCategoryDto> categories;
    private List<PublishedDishDto> dishes;
}

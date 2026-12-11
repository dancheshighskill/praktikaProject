package ru.lipa.publication.dto;

import jakarta.persistence.*;

import lombok.*;

import ru.lipa.publication.dto.exchange.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Menu {
    private List<MenuCategoryDto> categories;
    private List<Item> dishes;
}

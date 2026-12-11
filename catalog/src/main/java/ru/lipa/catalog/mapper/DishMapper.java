package ru.lipa.catalog.mapper;

import org.mapstruct.*;

import ru.lipa.catalog.dto.*;
import ru.lipa.sources.catalog.model.*;
import ru.lipa.catalog.dto.exchange.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DishMapper {
    @Mapping(target = "name", expression = "java(input.getName().trim())")
    @Mapping(target = "description", expression = "java(input.getDescription().trim())")
    DishValues fromRequest(Dish input);

    @Mapping(target = "categoryId", source = "category.id")
    DishView toAdminDto(DishEntity dish);

    @Mapping(target = "categoryId", source = "category.id")
    PublishedDishDto toPublishedDto(DishEntity dish);

    MenuCategoryDto toCategoryDto(CategoryEntity category);
}

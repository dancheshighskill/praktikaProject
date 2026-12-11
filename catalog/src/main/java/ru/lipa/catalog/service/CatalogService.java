package ru.lipa.catalog.service;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ru.lipa.catalog.mapper.*;
import ru.lipa.catalog.repository.*;
import ru.lipa.catalog.dto.*;
import ru.lipa.catalog.dto.exchange.*;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CatalogService {
    private final CatalogRepository catalog;
    private final DishMapper mapper;

    public List<MenuCategoryDto> categories() {
        return catalog.categories().stream().map(mapper::toCategoryDto).toList();
    }

    public boolean exists(UUID id) {
        return catalog.exists(id);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public CatalogSnapshotDto snapshot() {
        return new CatalogSnapshotDto(
                categories(),
                catalog.visibleDishes().stream().map(mapper::toPublishedDto).toList());
    }

    public List<DishView> dishes() {
        return catalog.dishes().stream().map(mapper::toAdminDto).toList();
    }

    public UUID category(Category input) {
        return catalog.insertCategory(CatalogValidation.name(input.getName(), 80));
    }

    public UUID create(Dish input) {
        CatalogValidation.validate(input);
        return catalog.insertDish(mapper.fromRequest(input));
    }

    public void update(UUID id, Dish input) {
        CatalogValidation.validate(input);
        if (!catalog.updateDish(id, mapper.fromRequest(input))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}

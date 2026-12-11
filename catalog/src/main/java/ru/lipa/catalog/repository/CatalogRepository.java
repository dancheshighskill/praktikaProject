package ru.lipa.catalog.repository;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import ru.lipa.catalog.dto.*;
import ru.lipa.sources.catalog.model.*;
import ru.lipa.sources.catalog.model.DishValues;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class CatalogRepository {
    private final JdbcTemplate db;

    private final CategoryJpaRepository categoryRows;
    private final DishJpaRepository dishRows;

    public List<CategoryEntity> categories() {
        return categoryRows.findAllByOrderBySortKey();
    }

    public boolean exists(UUID id) {
        return dishRows.existsById(id);
    }

    public List<DishEntity> visibleDishes() {
        return dishRows.visible();
    }

    public List<DishEntity> dishes() {
        return dishRows.ordered();
    }

    public UUID insertCategory(String name) {
        return db.queryForObject(
                "insert into category(name) values(?) returning id", UUID.class, name);
    }

    public UUID insertDish(DishValues dish) {
        return db.queryForObject(
                "insert into dish(category_id,name,description,price,visible) values(?,?,?,?,?)"
                        + " returning id",
                UUID.class,
                dish.getCategoryId(),
                dish.getName(),
                dish.getDescription(),
                dish.getPrice(),
                dish.isVisible());
    }

    public boolean updateDish(UUID id, DishValues dish) {
        return db.update(
                        "update dish set category_id=?,name=?,description=?,price=?,visible=? where"
                                + " id=?",
                        dish.getCategoryId(),
                        dish.getName(),
                        dish.getDescription(),
                        dish.getPrice(),
                        dish.isVisible(),
                        id)
                > 0;
    }
}

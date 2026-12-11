package ru.lipa.promotions.repository;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import ru.lipa.sources.promotions.model.*;

import java.util.*;

@Repository
@RequiredArgsConstructor
public class PromotionRepository {
    private final JdbcTemplate db;

    private final PromotionJpaRepository promotionRows;

    public List<PromotionEntity> active() {
        return promotionRows.active();
    }

    public List<PromotionEntity> promotions() {
        return promotionRows.findAllByOrderByStartsAtDesc();
    }

    public UUID insert(DiscountPeriod period) {
        return db.queryForObject(
                "insert into promotion(dish_id,percent,starts_at,ends_at) values(?,?,?,?) returning"
                        + " id",
                UUID.class,
                period.getDishId(),
                period.getPercent(),
                period.getStartsAt(),
                period.getEndsAt());
    }
}

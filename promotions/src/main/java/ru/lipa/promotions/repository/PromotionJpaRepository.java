package ru.lipa.promotions.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import ru.lipa.sources.promotions.model.*;

import java.util.*;

public interface PromotionJpaRepository extends JpaRepository<PromotionEntity, UUID> {
    @Query(
            value = "select * from promotion where starts_at<=now() and ends_at>now()",
            nativeQuery = true)
    List<PromotionEntity> active();

    List<PromotionEntity> findAllByOrderByStartsAtDesc();
}

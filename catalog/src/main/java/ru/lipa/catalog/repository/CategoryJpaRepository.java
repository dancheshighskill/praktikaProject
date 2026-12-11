package ru.lipa.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.lipa.sources.catalog.model.*;

import java.util.*;

public interface CategoryJpaRepository extends JpaRepository<CategoryEntity, UUID> {
    List<CategoryEntity> findAllByOrderBySortKey();
}

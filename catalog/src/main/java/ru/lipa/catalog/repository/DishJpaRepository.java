package ru.lipa.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import ru.lipa.sources.catalog.model.*;

import java.util.*;

public interface DishJpaRepository extends JpaRepository<DishEntity, UUID> {
    @Query(
            "select d from DishEntity d join fetch d.category where d.visible=true order by"
                + " d.category.id,d.sortKey")
    List<DishEntity> visible();

    @Query("select d from DishEntity d join fetch d.category order by d.category.id,d.sortKey")
    List<DishEntity> ordered();
}

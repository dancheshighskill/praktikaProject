package ru.lipa.sources.catalog.model;

import jakarta.persistence.*;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "dish")
@NoArgsConstructor
@AllArgsConstructor
public class DishEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private CategoryEntity category;

    private String name;
    private String description;
    private BigDecimal price;
    private boolean visible;

    @Column(name = "sort_key", insertable = false, updatable = false)
    private Long sortKey;
}

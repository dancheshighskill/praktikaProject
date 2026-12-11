package ru.lipa.sources.promotions.model;

import jakarta.persistence.*;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "promotion")
@NoArgsConstructor
@AllArgsConstructor
public class PromotionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID dishId;
    private int percent;
    private OffsetDateTime startsAt;
    private OffsetDateTime endsAt;
}

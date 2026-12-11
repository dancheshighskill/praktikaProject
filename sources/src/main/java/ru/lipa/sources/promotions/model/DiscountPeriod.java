package ru.lipa.sources.promotions.model;

import jakarta.persistence.*;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DiscountPeriod {
    private UUID dishId;
    private int percent;
    private OffsetDateTime startsAt;
    private OffsetDateTime endsAt;
}

package ru.lipa.promotions.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
public class Promotion {
    private UUID dishId;
    private Integer percent;
    private OffsetDateTime startsAt;
    private OffsetDateTime endsAt;
}

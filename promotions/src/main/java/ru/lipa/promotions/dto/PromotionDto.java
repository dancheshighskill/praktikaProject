package ru.lipa.promotions.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PromotionDto {
    private UUID id;

    @JsonProperty("dish_id")
    private UUID dishId;

    private int percent;

    @JsonProperty("starts_at")
    private OffsetDateTime startsAt;

    @JsonProperty("ends_at")
    private OffsetDateTime endsAt;
}

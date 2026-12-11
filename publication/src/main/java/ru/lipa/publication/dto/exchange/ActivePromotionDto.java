package ru.lipa.publication.dto.exchange;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActivePromotionDto {
    @JsonProperty("dish_id")
    private UUID dishId;

    private int percent;

    @JsonProperty("ends_at")
    private OffsetDateTime endsAt;
}

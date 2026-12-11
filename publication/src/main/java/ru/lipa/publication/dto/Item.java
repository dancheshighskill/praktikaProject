package ru.lipa.publication.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;

import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Item {
    private UUID id;

    @JsonProperty("category_id")
    private UUID categoryId;

    private String name;
    private String description;
    private BigDecimal price;
    private Integer percent;

    @JsonProperty("ends_at")
    private OffsetDateTime endsAt;

    @JsonProperty("final_price")
    private BigDecimal finalPrice;
}

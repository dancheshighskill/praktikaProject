package ru.lipa.publication.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;

import lombok.*;

import ru.lipa.sources.publication.model.Stage;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {
    private UUID id;

    @JsonProperty("table_number")
    private int tableNumber;

    private BigDecimal total;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;

    private Stage status;
    private List<Line> items;
}

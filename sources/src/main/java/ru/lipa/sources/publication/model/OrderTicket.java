package ru.lipa.sources.publication.model;

import jakarta.persistence.*;

import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "cafe_order")
@NoArgsConstructor
@AllArgsConstructor
public class OrderTicket {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private int tableNumber;
    private BigDecimal total;
    private OffsetDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private Stage status;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    @OrderBy("dishId")
    private List<OrderLine> items;
}

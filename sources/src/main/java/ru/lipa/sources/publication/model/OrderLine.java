package ru.lipa.sources.publication.model;

import jakarta.persistence.*;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "order_item")
@IdClass(OrderLineKey.class)
@NoArgsConstructor
@AllArgsConstructor
public class OrderLine {
    @Id @Column(name = "order_id")
    private UUID orderId;
    @Id private UUID dishId;
    private String name;
    private BigDecimal unitPrice;
    private int quantity;

    public OrderLine(UUID dishId, String name, BigDecimal unitPrice, int quantity) {
        this(null, dishId, name, unitPrice, quantity);
    }
}

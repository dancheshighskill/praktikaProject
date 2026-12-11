package ru.lipa.sources.publication.model;

import lombok.Data;

import java.io.Serializable;
import java.util.UUID;

@Data
public class OrderLineKey implements Serializable {
    private UUID orderId;
    private UUID dishId;
}

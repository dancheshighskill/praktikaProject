package ru.lipa.publication.mapper;

import org.mapstruct.*;

import ru.lipa.publication.dto.*;
import ru.lipa.sources.publication.model.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface OrderMapper {
    @Mapping(target = "tableNumber", source = "tableNumber")
    @Mapping(target = "createdAt", source = "createdAt")
    Ticket toDto(OrderTicket entity);

    @Mapping(target = "dishId", source = "dishId")
    @Mapping(target = "unitPrice", source = "unitPrice")
    Line toDto(OrderLine entity);

    Receipt toReceipt(SavedOrder entity);
}

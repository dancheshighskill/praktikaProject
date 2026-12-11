package ru.lipa.publication.mapper;

import org.mapstruct.*;

import ru.lipa.publication.dto.Item;
import ru.lipa.publication.dto.exchange.*;

import java.math.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MenuItemMapper {
    @Mapping(target = "percent", source = "offer.percent")
    @Mapping(target = "endsAt", source = "offer.endsAt")
    @Mapping(target = "finalPrice", source = "finalPrice")
    Item toItem(PublishedDishDto dish, ActivePromotionDto offer, BigDecimal finalPrice);
}

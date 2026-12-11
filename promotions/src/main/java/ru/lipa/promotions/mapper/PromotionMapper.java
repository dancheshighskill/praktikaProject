package ru.lipa.promotions.mapper;

import org.mapstruct.*;

import ru.lipa.promotions.dto.*;
import ru.lipa.sources.promotions.model.*;
import ru.lipa.promotions.dto.exchange.ActivePromotionDto;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PromotionMapper {
    DiscountPeriod fromRequest(Promotion request);

    @Mapping(target = "dishId", source = "dishId")
    @Mapping(target = "endsAt", source = "endsAt")
    ActivePromotionDto toActiveDto(PromotionEntity promotion);

    @Mapping(target = "dishId", source = "dishId")
    @Mapping(target = "startsAt", source = "startsAt")
    @Mapping(target = "endsAt", source = "endsAt")
    PromotionDto toDto(PromotionEntity promotion);
}

package ru.lipa.promotions.service;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import ru.lipa.promotions.client.*;
import ru.lipa.promotions.mapper.*;
import ru.lipa.promotions.repository.*;
import ru.lipa.promotions.dto.*;
import ru.lipa.promotions.dto.exchange.ActivePromotionDto;

import java.util.*;

@Service
@RequiredArgsConstructor
public class PromotionService {
    private final PromotionRepository repository;
    private final CatalogClient catalog;
    private final PromotionMapper mapper;

    public List<ActivePromotionDto> active() {
        return repository.active().stream().map(mapper::toActiveDto).toList();
    }

    public List<PromotionDto> promotions() {
        return repository.promotions().stream().map(mapper::toDto).toList();
    }

    public UUID promotion(Promotion request) {
        if (request.getDishId() == null
                || request.getPercent() == null
                || request.getPercent() < 1
                || request.getPercent() > 99
                || request.getStartsAt() == null
                || request.getEndsAt() == null
                || !request.getEndsAt().isAfter(request.getStartsAt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var period = mapper.fromRequest(request);
        if (!catalog.dishExists(period.getDishId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        return repository.insert(period);
    }
}

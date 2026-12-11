package ru.lipa.publication.service;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import ru.lipa.publication.client.*;
import ru.lipa.publication.mapper.*;
import ru.lipa.publication.repository.*;
import ru.lipa.publication.dto.*;
import ru.lipa.publication.dto.exchange.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuService {
    private final MenuSettingsRepository settings;
    private final CatalogClient catalog;
    private final PromotionsClient promotions;
    private final MenuItemMapper mapper;

    private List<MenuCategoryDto> ordered(List<MenuCategoryDto> categories) {
        List<UUID> ids = settings.categoryOrder();
        Map<UUID, Integer> rank = new HashMap<>();
        for (int i = 0; i < ids.size(); i++) rank.put(ids.get(i), i);
        return categories.stream()
                .sorted(
                        Comparator.comparingInt(
                                c -> rank.getOrDefault(c.getId(), Integer.MAX_VALUE)))
                .toList();
    }

    public Menu menu() {
        CatalogSnapshotDto snapshot = catalog.snapshot();
        Map<UUID, ActivePromotionDto> byDish = new HashMap<>();
        for (ActivePromotionDto offer : promotions.active()) byDish.put(offer.getDishId(), offer);
        List<Item> items =
                snapshot.getDishes().stream()
                        .map(dish -> pricedItem(dish, byDish.get(dish.getId())))
                        .toList();
        return new Menu(ordered(snapshot.getCategories()), items);
    }

    private Item pricedItem(PublishedDishDto dish, ActivePromotionDto offer) {
        BigDecimal price = dish.getPrice();
        if (offer != null) {
            price =
                    price.multiply(BigDecimal.valueOf(100 - offer.getPercent()))
                            .movePointLeft(2)
                            .setScale(2, RoundingMode.HALF_UP);
        }
        return mapper.toItem(dish, offer, price);
    }

    public List<UUID> order() {
        return ordered(catalog.categories()).stream().map(MenuCategoryDto::getId).toList();
    }

    public void saveOrder(List<UUID> ids) {
        Set<UUID> known =
                catalog.categories().stream()
                        .map(MenuCategoryDto::getId)
                        .collect(Collectors.toSet());
        if (ids.size() != known.size() || !known.equals(new HashSet<>(ids)))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        settings.saveOrder(ids);
    }
}

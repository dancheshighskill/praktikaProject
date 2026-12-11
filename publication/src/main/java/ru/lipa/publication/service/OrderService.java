package ru.lipa.publication.service;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ru.lipa.publication.mapper.OrderMapper;
import ru.lipa.publication.repository.*;
import ru.lipa.publication.dto.*;
import ru.lipa.sources.publication.model.*;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orders;
    private final OrderMapper mapper;
    private final MenuService publication;

    public Progress progress(UUID id, String key) {
        UUID token;
        try {
            token = UUID.fromString(key == null ? "" : key);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return orders.status(id, token)
                .map(stage -> new Progress(id, stage))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Progress change(UUID id, Change change) {
        if (change.getStatus() == null || change.getStatus() == Stage.NEW) throw invalid();
        Stage previous =
                switch (change.getStatus()) {
                    case ACCEPTED -> Stage.NEW;
                    case COOKING -> Stage.ACCEPTED;
                    case SERVED -> Stage.COOKING;
                    default -> throw invalid();
                };
        if (!orders.advance(id, previous, change.getStatus())) {
            throw new ResponseStatusException(
                    orders.exists(id) ? HttpStatus.CONFLICT : HttpStatus.NOT_FOUND);
        }
        return new Progress(id, change.getStatus());
    }

    private static ResponseStatusException invalid() {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Проверьте столик и состав заказа");
    }

    private String fingerprint(Checkout input) {
        if (input.getRequestId() == null
                || input.getTableNumber() < 1
                || input.getTableNumber() > 999
                || input.getItems() == null
                || input.getItems().isEmpty()
                || input.getItems().size() > 100) throw invalid();
        var selections = new TreeMap<UUID, String>();
        for (Selection s : input.getItems()) {
            if (s == null
                    || s.getDishId() == null
                    || s.getQuantity() < 1
                    || s.getQuantity() > 99
                    || s.getUnitPrice() == null
                    || s.getUnitPrice().signum() < 0
                    || s.getUnitPrice().scale() > 2
                    || s.getUnitPrice().precision() > 12) throw invalid();
            if (selections.put(
                            s.getDishId(),
                            s.getQuantity()
                                    + "@"
                                    + s.getUnitPrice().stripTrailingZeros().toPlainString())
                    != null) throw invalid();
        }
        return input.getTableNumber() + "|" + selections;
    }

    @Transactional
    public Receipt create(Checkout input) {
        String signature = fingerprint(input);
        // Serialize retries of the same checkout, including lost responses.
        orders.lockRequest(input.getRequestId());
        var existing = orders.findByRequest(input.getRequestId());
        if (existing.isPresent()) {
            var saved = existing.get();
            if (!saved.getSignature().equals(signature))
                throw new ResponseStatusException(HttpStatus.CONFLICT);
            return mapper.toReceipt(saved);
        }

        var available = new HashMap<UUID, Item>();
        for (var item : publication.menu().getDishes()) available.put(item.getId(), item);
        BigDecimal total = BigDecimal.ZERO;
        var lines = new ArrayList<OrderLine>();
        for (Selection s : input.getItems()) {
            var item = available.get(s.getDishId());
            if (item == null || item.getFinalPrice().compareTo(s.getUnitPrice()) != 0)
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Меню изменилось");
            total = total.add(item.getFinalPrice().multiply(BigDecimal.valueOf(s.getQuantity())));
            lines.add(
                    new OrderLine(
                            item.getId(), item.getName(), item.getFinalPrice(), s.getQuantity()));
        }
        UUID id =
                orders.insert(
                        input.getRequestId(), signature, input.getTableNumber(), total, lines);
        return new Receipt(id, total);
    }

    public List<Ticket> incoming() {
        return orders.incoming().stream().map(mapper::toDto).toList();
    }
}

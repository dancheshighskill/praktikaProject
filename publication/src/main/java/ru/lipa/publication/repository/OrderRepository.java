package ru.lipa.publication.repository;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Repository;

import ru.lipa.sources.publication.model.*;

import java.math.BigDecimal;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class OrderRepository {
    private final JdbcTemplate db;
    private final OrderJpaRepository orderRows;

    public Optional<Stage> status(UUID id, UUID key) {
        return db
                .query(
                        "select status from cafe_order where id=? and request_id=?",
                        (rs, row) -> Stage.valueOf(rs.getString(1)),
                        id,
                        key)
                .stream()
                .findFirst();
    }

    public boolean advance(UUID id, Stage previous, Stage next) {
        return db.update(
                        "update cafe_order set status=? where id=? and status in (?,?)",
                        next.name(),
                        id,
                        previous.name(),
                        next.name())
                > 0;
    }

    public boolean exists(UUID id) {
        return Boolean.TRUE.equals(
                db.queryForObject(
                        "select exists(select 1 from cafe_order where id=?)", Boolean.class, id));
    }

    public void lockRequest(UUID key) {
        db.query(
                "select pg_advisory_xact_lock(?)",
                (RowCallbackHandler) row -> {},
                key.getMostSignificantBits() ^ key.getLeastSignificantBits());
    }

    public Optional<SavedOrder> findByRequest(UUID key) {
        return db
                .query(
                        "select id,total,request_payload from cafe_order where request_id=?",
                        (rs, row) ->
                                new SavedOrder(
                                        rs.getObject("id", UUID.class),
                                        rs.getBigDecimal("total"),
                                        rs.getString("request_payload")),
                        key)
                .stream()
                .findFirst();
    }

    public UUID insert(
            UUID key, String signature, int table, BigDecimal total, List<OrderLine> lines) {
        UUID id =
                db.queryForObject(
                        "insert into cafe_order(request_id,request_payload,table_number,total)"
                                + " values(?,?,?,?) returning id",
                        UUID.class,
                        key,
                        signature,
                        table,
                        total);
        for (OrderLine line : lines) {
            db.update(
                    "insert into order_item(order_id,dish_id,name,unit_price,quantity)"
                            + " values(?,?,?,?,?)",
                    id,
                    line.getDishId(),
                    line.getName(),
                    line.getUnitPrice(),
                    line.getQuantity());
        }
        return id;
    }

    public List<OrderTicket> incoming() {
        return orderRows.incoming();
    }
}

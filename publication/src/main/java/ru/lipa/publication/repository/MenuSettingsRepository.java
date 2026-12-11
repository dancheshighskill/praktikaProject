package ru.lipa.publication.repository;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class MenuSettingsRepository {
    private final JdbcTemplate db;

    public List<UUID> categoryOrder() {
        return db.queryForList(
                "select unnest(category_order) from menu_settings where id='00000000-0000-4000-8000-000000000001'", UUID.class);
    }

    public void saveOrder(List<UUID> ids) {
        String values = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        db.update(
                "update menu_settings set category_order=string_to_array(?,',')::uuid[] where"
                        + " id='00000000-0000-4000-8000-000000000001'",
                values);
    }
}

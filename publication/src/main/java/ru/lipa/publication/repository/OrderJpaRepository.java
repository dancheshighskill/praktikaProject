package ru.lipa.publication.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import ru.lipa.sources.publication.model.*;

import java.util.*;

public interface OrderJpaRepository extends JpaRepository<OrderTicket, UUID> {
    @Query(
            "select distinct o from OrderTicket o join fetch o.items order by o.createdAt desc,o.id"
                + " desc")
    List<OrderTicket> incoming();
}

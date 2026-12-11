package ru.lipa.users.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.lipa.sources.users.model.*;

import java.util.*;

public interface AccountJpaRepository extends JpaRepository<ManagerAccount, UUID> {
    Optional<ManagerAccount> findByUsernameAndRole(String username, String role);
}

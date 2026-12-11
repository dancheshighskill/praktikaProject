package ru.lipa.users.repository;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import ru.lipa.sources.users.model.*;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class AccountRepository {
    private final JdbcTemplate db;
    private final AccountJpaRepository accountRows;

    public void initialize(String hash, String salt) {
        db.update(
                "insert into app_user(username,password_hash,salt,role)"
                        + " values('manager',?,?,'MANAGER') on conflict(username) do nothing",
                hash,
                salt);
    }

    public Optional<ManagerAccount> findManager(String username) {
        return accountRows.findByUsernameAndRole(username, "MANAGER");
    }

    public void clearExpiredOrCurrent(String hash) {
        db.update("delete from user_session where expires_at<=now() or token_hash=?", hash);
    }

    public void saveSession(String hash, UUID userId) {
        db.update("insert into user_session values(?,?,now()+interval '30 minutes')", hash, userId);
    }

    public boolean validSession(String hash) {
        return Boolean.TRUE.equals(
                db.queryForObject(
                        "select exists(select 1 from user_session s join app_user u on"
                                + " u.id=s.user_id where s.token_hash=? and s.expires_at>now() and"
                                + " u.role='MANAGER')",
                        Boolean.class,
                        hash));
    }

    public void deleteSession(String hash) {
        db.update("delete from user_session where token_hash=?", hash);
    }
}

package ru.lipa.users.service;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ru.lipa.users.dto.*;
import ru.lipa.users.repository.*;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accounts;

    private final SecureRandom random = new SecureRandom();

    private byte[] randomBytes(int size) {
        byte[] bytes = new byte[size];
        random.nextBytes(bytes);
        return bytes;
    }

    private byte[] derive(String password, byte[] salt) {
        var spec = new PBEKeySpec(password.toCharArray(), salt, 210000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        } finally {
            spec.clearPassword();
        }
    }

    private String digest(String token) {
        try {
            return HexFormat.of()
                    .formatHex(
                            MessageDigest.getInstance("SHA-256")
                                    .digest(token.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public void initialize(String password) {
        if (password.isBlank()) throw new IllegalArgumentException("Задайте пароль менеджера");
        byte[] salt = randomBytes(16);
        var encoder = Base64.getEncoder();
        accounts.initialize(
                encoder.encodeToString(derive(password, salt)), encoder.encodeToString(salt));
    }

    @Transactional
    public String login(Login input, String previousToken) {
        var user =
                accounts.findManager(input.getUsername() == null ? "manager" : input.getUsername())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (input.getPassword() == null || input.getPassword().length() > 1024)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        var decoder = Base64.getDecoder();
        if (!MessageDigest.isEqual(
                decoder.decode(user.getPasswordHash()),
                derive(input.getPassword(), decoder.decode(user.getSalt()))))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        accounts.clearExpiredOrCurrent(digest(previousToken));
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes(32));
        accounts.saveSession(digest(token), user.getId());
        return token;
    }

    public boolean session(String token) {
        return accounts.validSession(digest(token));
    }

    public void logout(String token) {
        accounts.deleteSession(digest(token));
    }
}

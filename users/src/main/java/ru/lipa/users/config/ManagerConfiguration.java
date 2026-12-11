package ru.lipa.users.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;

import ru.lipa.users.service.*;

@Configuration
public class ManagerConfiguration {
    @Bean
    ApplicationRunner initializeManager(
            AccountService accounts, @Value("${MENU_MANAGER_PASSWORD}") String password) {
        return args -> accounts.initialize(password);
    }
}

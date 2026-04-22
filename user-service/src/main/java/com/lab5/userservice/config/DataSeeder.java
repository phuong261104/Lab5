package com.lab5.userservice.config;

import com.lab5.userservice.dto.RegisterRequest;
import com.lab5.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserService userService;

    @Override
    public void run(String... args) {
        RegisterRequest admin = new RegisterRequest("admin", "admin123", "Admin User", "admin@lab5.com");
        userService.register(admin);

        RegisterRequest user = new RegisterRequest("phuong", "phuong123", "Boss Phuong", "phuong@lab5.com");
        userService.register(user);
    }
}

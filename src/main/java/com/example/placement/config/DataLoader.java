package com.example.placement.config;

import com.example.placement.entity.Role;
import com.example.placement.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {
    private final UserService userService;

    public DataLoader(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void run(String... args) throws Exception {
        // create default admin if not present
        userService.findByUsername("admin").orElseGet(() -> userService.register("admin", "admin", Role.ROLE_ADMIN));
    }
}

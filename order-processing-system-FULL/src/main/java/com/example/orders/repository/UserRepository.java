package com.example.orders.repository;

import com.example.orders.model.User;
import org.springframework.stereotype.Repository;
import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class UserRepository {
    private final Map<String, User> users = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        // Initialize with default users
        // Password: admin123 (in production, use BCrypt)
        User admin = new User("admin", "admin123", "ADMIN_CUSTOMER",
                new HashSet<>(Arrays.asList("ROLE_ADMIN")));

        // Password: user123
        User user = new User("user", "user123", "CUST1001",
                new HashSet<>(Arrays.asList("ROLE_USER")));

        users.put("admin", admin);
        users.put("user", user);
    }

    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }

    public User save(User user) {
        users.put(user.getUsername(), user);
        return user;
    }
}
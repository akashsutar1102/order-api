package com.example.orders.service;

import com.example.orders.model.User;
import com.example.orders.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public boolean validatePassword(String rawPassword, String storedPassword) {
        // In production, use BCrypt: passwordEncoder.matches(rawPassword, storedPassword)
        // For simplicity, we're using plain text comparison
        return rawPassword.equals(storedPassword);
    }
}
package com.example.orders.controller;

import com.example.orders.dto.AuthRequest;
import com.example.orders.dto.AuthResponse;
import com.example.orders.model.User;
import com.example.orders.security.JwtUtil;
import com.example.orders.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest authRequest) {
        logger.info("Login attempt for user: {}", authRequest.getUsername());

        Optional<User> userOpt = userService.findByUsername(authRequest.getUsername());

        if (userOpt.isEmpty()) {
            logger.warn("User not found: {}", authRequest.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createErrorResponse("Invalid username or password"));
        }

        User user = userOpt.get();

        if (!userService.validatePassword(authRequest.getPassword(), user.getPassword())) {
            logger.warn("Invalid password for user: {}", authRequest.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createErrorResponse("Invalid username or password"));
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRoles(), user.getCustomerId());

        logger.info("User logged in successfully: {}", authRequest.getUsername());

        AuthResponse response = new AuthResponse(token, user.getUsername(), user.getRoles());
        return ResponseEntity.ok(response);
    }

    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        return error;
    }
}
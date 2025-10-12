package com.foodcourt.controller;

import com.foodcourt.entity.Role;
import com.foodcourt.entity.User;
import com.foodcourt.service.UserService;
import com.foodcourt.util.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    // ✅ Register (always USER role)
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Force all new registrations to USER role
        user.setRole(Role.USER);

        User savedUser = userService.save(user);
        return ResponseEntity.ok(savedUser);
    }

    // ✅ Login (JWT includes role)
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        try {
            // Authenticate user
            Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword())
            );

            // Load user from DB to get role and ID
            User dbUser = userService.findByUsername(user.getUsername());

            // Generate token with role and ID
            String token = jwtUtil.generateToken(dbUser.getUsername(), dbUser.getRole().name(), dbUser.getId());

            return ResponseEntity.ok(Map.of("token", token));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }

    }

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

import jakarta.servlet.http.HttpServletRequest;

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

    // ✅ Register user (always USER role)
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {

        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Force role USER
        user.setRole(Role.USER);

        User savedUser = userService.save(user);

        return ResponseEntity.ok(savedUser);
    }

    // ✅ Login user and return JWT
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {

        try {

            // Authenticate username + password
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            user.getUsername(),
                            user.getPassword()
                    )
            );

            // Get full user details from DB
            User dbUser = userService.findByUsername(user.getUsername());

            System.out.println("Entered Password: " + user.getPassword());
            System.out.println("DB Password: " + dbUser.getPassword());
            // Generate JWT token
            String token = jwtUtil.generateToken(
                    dbUser.getUsername(),
                    dbUser.getRole().name(),
                    dbUser.getId()
            );

            return ResponseEntity.ok(Map.of("token", token));

        } catch (AuthenticationException e) {

            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }

    // ✅ Get currently logged-in user details (for My Account page)
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("Missing token");
        }

        String token = authHeader.substring(7);

        String username = jwtUtil.extractUsername(token);

        User user = userService.findByUsername(username);

        return ResponseEntity.ok(user);
    }
    @PutMapping("/update")
    public ResponseEntity<?> updateProfile(
            @RequestBody User updatedUser,
            HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("Missing token");
        }

        String token = authHeader.substring(7);
        String username = jwtUtil.extractUsername(token);

        User user = userService.findByUsername(username);

        user.setUsername(updatedUser.getUsername());
        user.setEmail(updatedUser.getEmail());

        userService.save(user);

        return ResponseEntity.ok(user);
    }

}
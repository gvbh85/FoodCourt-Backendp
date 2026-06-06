package com.foodcourt.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity; // ✅ IMPORTANT
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.foodcourt.security.JwtAuthFilter;
import com.foodcourt.service.UserService;

@Configuration
@EnableMethodSecurity   // ✅ ENABLES @PreAuthorize
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserService userService;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter, UserService userService) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.userService = userService;
    }

    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> {})
            .authorizeHttpRequests(auth -> auth

                // ✅ PUBLIC ROUTES
                .requestMatchers(
                    "/", 
                    "/admin-dashboard.html",
                    "/admin-login.html",
                    "/user-register.html",
                    "/user-login.html",
                    "/cart.html",
                    "/home.html",
                    "/order-success.html",
                    "/user-dashboard.html",
                    "/style.css",
                    "/script.js",
                    "/images/**",
                    "/assets/**",
                    "/orders.html",
                    "/account.html",
                    "/edit-profile.html",
                    "/api/auth/**"
                ).permitAll()

                // ✅ PUBLIC GET ITEMS
                .requestMatchers("/api/items").permitAll()

                // ❌ REMOVED ROLE CHECK HERE (handled by @PreAuthorize)

                // ✅ USER APIs
                .requestMatchers("/api/cart/**", "/api/orders/**").hasRole("USER")

                // ✅ ADMIN APIs
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // ✅ BOTH USER & ADMIN
                .requestMatchers("/api/orders/**").hasAnyRole("ADMIN", "USER")

                // ✅ OTHER USER APIs
                .requestMatchers("/api/users/**").hasRole("USER")

                // ✅ ALL OTHER REQUESTS
                .anyRequest().authenticated()
            )
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(daoAuthenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
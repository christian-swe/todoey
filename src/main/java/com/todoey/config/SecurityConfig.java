package com.todoey.config;

import com.todoey.service.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * SecurityConfig — configures Spring Security for ToDoey.
 *
 * Security features implemented:
 *   - Login / logout with custom pages
 *   - BCrypt password hashing (one-way, salted)
 *   - Route protection: all /tasks/** and /report require authentication
 *   - Public routes: /login, /register, /css/** only
 *   - CSRF protection enabled by default (all POST forms use th:action)
 *   - User isolation: controllers filter data by authenticated username
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserServiceImpl userServiceImpl;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Configures the authentication provider to use UserServiceImpl
     * (which implements UserDetailsService) and BCrypt for password verification.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userServiceImpl);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    /**
     * Defines URL access rules, login, and logout configuration.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth
                // Public pages — no login required
                .requestMatchers("/login", "/register", "/css/**", "/images/**").permitAll()
                // All other pages require authentication
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")                  // Custom login page
                .loginProcessingUrl("/login")          // Spring Security handles POST /login
                .defaultSuccessUrl("/tasks", true)     // Redirect to dashboard after login
                .failureUrl("/login?error=true")       // Redirect back on failure
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")                  // POST /logout
                .logoutSuccessUrl("/login?logout=true") // Redirect to login after logout
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .permitAll()
            );

        return http.build();
    }
}

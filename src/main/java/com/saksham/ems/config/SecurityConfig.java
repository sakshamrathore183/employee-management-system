package com.saksham.ems.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import java.util.ArrayList;
import java.util.List;

/**
 * Spring Security configuration.
 *
 * Roles:
 *  - ADMIN  : can view AND add / edit / delete employees and departments
 *  - VIEWER : read-only demo account (can only send GET requests)
 *
 * Every page and API needs a logged-in user, except the login page and its assets.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_VIEWER = "VIEWER";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Who can access what (rules are checked top to bottom)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login.html", "/css/**", "/js/login.js", "/favicon.ico", "/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf", "/api/auth/demo-account").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole(ROLE_ADMIN, ROLE_VIEWER)
                        .requestMatchers("/api/**").hasRole(ROLE_ADMIN) // POST, PUT, DELETE
                        .anyRequest().authenticated())

                // 2. Login form: our own page; Spring Security handles POST /login
                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/index.html", true)
                        .failureUrl("/login.html?error")
                        .permitAll())

                // 3. Logout: POST /logout invalidates the session and deletes the cookie
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login.html?logout")
                        .deleteCookies("JSESSIONID")
                        .permitAll())

                // 4. APIs answer with JSON 401/403 instead of redirecting to the login page
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(new ApiAwareAuthenticationEntryPoint("/login.html"))
                        .accessDeniedHandler(new JsonAccessDeniedHandler()));

        // CSRF protection stays ENABLED (the default). The frontend sends the token in a header.
        return http.build();
    }

    /**
     * Users are kept in memory. Passwords are hashed with BCrypt at startup,
     * so plain-text passwords never stay in memory.
     */
    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder,
            @Value("${app.security.admin-username}") String adminUsername,
            @Value("${app.security.admin-password}") String adminPassword,
            @Value("${app.security.demo-enabled}") boolean demoEnabled,
            @Value("${app.security.demo-username}") String demoUsername,
            @Value("${app.security.demo-password}") String demoPassword) {

        if (adminPassword == null || adminPassword.isBlank() || adminPassword.length() < 8) {
            throw new IllegalStateException("Admin password is missing or shorter than 8 characters. "
                    + "Set app.security.admin-password (locally) or the ADMIN_PASSWORD environment variable.");
        }

        List<UserDetails> users = new ArrayList<>();
        users.add(User.withUsername(adminUsername)
                .password(passwordEncoder.encode(adminPassword))
                .roles(ROLE_ADMIN)
                .build());

        if (demoEnabled) {
            users.add(User.withUsername(demoUsername)
                    .password(passwordEncoder.encode(demoPassword))
                    .roles(ROLE_VIEWER)
                    .build());
        }
        return new InMemoryUserDetailsManager(users);
    }

    /** Delegating encoder: uses BCrypt and stores hashes like "{bcrypt}$2a$10$...". */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}

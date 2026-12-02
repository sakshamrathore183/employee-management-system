package com.saksham.ems.controller;

import com.saksham.ems.dto.AuthUserResponse;
import com.saksham.ems.dto.DemoAccountResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Small helper endpoints used by the frontend for login / logout.
 *
 * GET /api/auth/me            -> who is logged in and their roles
 * GET /api/auth/csrf          -> CSRF token to send with POST / PUT / DELETE requests
 * GET /api/auth/demo-account  -> read-only demo credentials shown on the login page
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final boolean demoEnabled;
    private final String demoUsername;
    private final String demoPassword;

    public AuthController(@Value("${app.security.demo-enabled}") boolean demoEnabled,
                          @Value("${app.security.demo-username}") String demoUsername,
                          @Value("${app.security.demo-password}") String demoPassword) {
        this.demoEnabled = demoEnabled;
        this.demoUsername = demoUsername;
        this.demoPassword = demoPassword;
    }

    @GetMapping("/me")
    public ResponseEntity<AuthUserResponse> currentUser(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring("ROLE_".length()))
                .toList();
        return ResponseEntity.ok(new AuthUserResponse(authentication.getName(), roles));
    }

    /** Spring Security injects the CsrfToken of the current session. */
    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> csrfToken(CsrfToken csrfToken) {
        return ResponseEntity.ok(Map.of(
                "headerName", csrfToken.getHeaderName(),
                "parameterName", csrfToken.getParameterName(),
                "token", csrfToken.getToken()));
    }

    @GetMapping("/demo-account")
    public ResponseEntity<DemoAccountResponse> demoAccount() {
        if (!demoEnabled) {
            return ResponseEntity.ok(new DemoAccountResponse(false, null, null));
        }
        return ResponseEntity.ok(new DemoAccountResponse(true, demoUsername, demoPassword));
    }
}

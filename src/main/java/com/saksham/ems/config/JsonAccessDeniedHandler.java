package com.saksham.ems.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;

import java.io.IOException;

/**
 * Called when a logged-in user is not allowed to do something (HTTP 403), for example:
 *  - the read-only VIEWER tries to add, edit or delete
 *  - a POST/PUT/DELETE request without a valid CSRF token
 */
public class JsonAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        String message = (accessDeniedException instanceof CsrfException)
                ? "Your session token is invalid or expired. Please refresh the page and try again."
                : "You don't have permission to do this. The demo account is read-only.";
        JsonErrorWriter.write(response, request, HttpServletResponse.SC_FORBIDDEN, "Forbidden", message);
    }
}

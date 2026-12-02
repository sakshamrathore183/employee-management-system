package com.saksham.ems.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

import java.io.IOException;

/**
 * Called when a user who is NOT logged in requests a protected URL.
 *  - API request  (/api/**) -> 401 JSON, so JavaScript can react to it
 *  - Page request (*.html)  -> redirect to the login page
 */
public class ApiAwareAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final LoginUrlAuthenticationEntryPoint loginPageEntryPoint;

    public ApiAwareAuthenticationEntryPoint(String loginPageUrl) {
        this.loginPageEntryPoint = new LoginUrlAuthenticationEntryPoint(loginPageUrl);
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        if (request.getRequestURI().startsWith("/api/")) {
            JsonErrorWriter.write(response, request, HttpServletResponse.SC_UNAUTHORIZED,
                    "Unauthorized", "Please log in to continue.");
        } else {
            loginPageEntryPoint.commence(request, response, authException);
        }
    }
}

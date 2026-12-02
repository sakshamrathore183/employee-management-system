package com.saksham.ems.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * The same JSON error format is returned for every error, for example:
 * {
 *   "timestamp": "2026-12-02T18:30:00",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "Employee not found with id: 99",
 *   "path": "/api/employees/99",
 *   "validationErrors": null
 * }
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> validationErrors
) {
}

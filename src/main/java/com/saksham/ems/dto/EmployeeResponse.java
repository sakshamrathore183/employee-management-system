package com.saksham.ems.dto;

import com.saksham.ems.entity.EmploymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data returned to the client. We never return the Employee entity directly:
 * the DTO controls exactly which fields are exposed and avoids lazy-loading problems.
 */
public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String phone,
        String designation,
        BigDecimal salary,
        LocalDate joiningDate,
        EmploymentStatus status,
        Long departmentId,
        String departmentName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

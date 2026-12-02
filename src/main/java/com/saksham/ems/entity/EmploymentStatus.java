package com.saksham.ems.entity;

/**
 * Employment status of an employee.
 * Stored in the database as text ("ACTIVE" / "INACTIVE") using @Enumerated(EnumType.STRING).
 */
public enum EmploymentStatus {
    ACTIVE,
    INACTIVE
}

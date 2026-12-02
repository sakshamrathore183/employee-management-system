package com.saksham.ems.dto;

import java.util.List;

/**
 * Statistics shown on the dashboard page.
 */
public record DashboardResponse(
        long totalEmployees,
        long activeEmployees,
        long inactiveEmployees,
        long totalDepartments,
        List<DepartmentCount> employeesPerDepartment
) {

    /** Department name with its number of employees (nested record). */
    public record DepartmentCount(String departmentName, long employeeCount) {
    }
}

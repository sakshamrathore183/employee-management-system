package com.saksham.ems.mapper;

import com.saksham.ems.dto.EmployeeRequest;
import com.saksham.ems.dto.EmployeeResponse;
import com.saksham.ems.entity.Department;
import com.saksham.ems.entity.Employee;

/**
 * Converts between Employee entities and DTOs.
 * Utility class: private constructor + static methods.
 */
public final class EmployeeMapper {

    private EmployeeMapper() {
    }

    public static EmployeeResponse toResponse(Employee employee) {
        Department department = employee.getDepartment();
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getFirstName() + " " + employee.getLastName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getDesignation(),
                employee.getSalary(),
                employee.getJoiningDate(),
                employee.getStatus(),
                department.getId(),
                department.getName(),
                employee.getCreatedAt(),
                employee.getUpdatedAt()
        );
    }

    /** Copies request values into an entity (used for both create and update). */
    public static void updateEntity(Employee employee, EmployeeRequest request, Department department) {
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(request.email().trim().toLowerCase());
        employee.setPhone(request.phone().trim());
        employee.setDesignation(request.designation().trim());
        employee.setSalary(request.salary());
        employee.setJoiningDate(request.joiningDate());
        employee.setStatus(request.status());
        employee.setDepartment(department);
    }
}

package com.saksham.ems.service;

import com.saksham.ems.dto.EmployeeRequest;
import com.saksham.ems.dto.EmployeeResponse;
import com.saksham.ems.entity.EmploymentStatus;

import java.util.List;

public interface EmployeeService {

    /** All filters are optional (null = no filter). */
    List<EmployeeResponse> searchEmployees(String keyword, Long departmentId, EmploymentStatus status);

    EmployeeResponse getEmployeeById(Long id);

    EmployeeResponse createEmployee(EmployeeRequest request);

    EmployeeResponse updateEmployee(Long id, EmployeeRequest request);

    void deleteEmployee(Long id);
}

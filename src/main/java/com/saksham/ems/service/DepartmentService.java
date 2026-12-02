package com.saksham.ems.service;

import com.saksham.ems.dto.DepartmentRequest;
import com.saksham.ems.dto.DepartmentResponse;

import java.util.List;

/**
 * Business operations for departments.
 * The controller depends on this interface, not on the implementation (loose coupling).
 */
public interface DepartmentService {

    List<DepartmentResponse> getAllDepartments();

    DepartmentResponse getDepartmentById(Long id);

    DepartmentResponse createDepartment(DepartmentRequest request);

    DepartmentResponse updateDepartment(Long id, DepartmentRequest request);

    void deleteDepartment(Long id);
}

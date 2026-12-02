package com.saksham.ems.mapper;

import com.saksham.ems.dto.DepartmentRequest;
import com.saksham.ems.dto.DepartmentResponse;
import com.saksham.ems.entity.Department;

public final class DepartmentMapper {

    private DepartmentMapper() {
    }

    public static DepartmentResponse toResponse(Department department, long employeeCount) {
        return new DepartmentResponse(
                department.getId(),
                department.getName(),
                department.getDescription(),
                employeeCount,
                department.getCreatedAt(),
                department.getUpdatedAt()
        );
    }

    public static void updateEntity(Department department, DepartmentRequest request) {
        department.setName(request.name().trim());
        department.setDescription(request.description() == null ? null : request.description().trim());
    }
}

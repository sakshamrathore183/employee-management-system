package com.saksham.ems.service.impl;

import com.saksham.ems.dto.DashboardResponse;
import com.saksham.ems.entity.EmploymentStatus;
import com.saksham.ems.repository.DepartmentRepository;
import com.saksham.ems.repository.EmployeeRepository;
import com.saksham.ems.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public DashboardServiceImpl(EmployeeRepository employeeRepository,
                                DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    @Override
    public DashboardResponse getDashboardStats() {
        List<DashboardResponse.DepartmentCount> perDepartment = employeeRepository.countEmployeesPerDepartment()
                .stream()
                .map(row -> new DashboardResponse.DepartmentCount((String) row[0], ((Number) row[1]).longValue()))
                .toList();

        return new DashboardResponse(
                employeeRepository.count(),
                employeeRepository.countByStatus(EmploymentStatus.ACTIVE),
                employeeRepository.countByStatus(EmploymentStatus.INACTIVE),
                departmentRepository.count(),
                perDepartment
        );
    }
}

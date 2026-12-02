package com.saksham.ems.service.impl;

import com.saksham.ems.dto.EmployeeRequest;
import com.saksham.ems.dto.EmployeeResponse;
import com.saksham.ems.entity.Department;
import com.saksham.ems.entity.EmploymentStatus;
import com.saksham.ems.entity.Employee;
import com.saksham.ems.exception.ConflictException;
import com.saksham.ems.exception.ResourceNotFoundException;
import com.saksham.ems.mapper.EmployeeMapper;
import com.saksham.ems.repository.DepartmentRepository;
import com.saksham.ems.repository.EmployeeRepository;
import com.saksham.ems.service.EmployeeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    @Override
    public List<EmployeeResponse> searchEmployees(String keyword, Long departmentId, EmploymentStatus status) {
        // Treat an empty search box the same as "no keyword"
        String cleanKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return employeeRepository.search(cleanKeyword, departmentId, status)
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    @Override
    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = employeeRepository.findByIdWithDepartment(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        return EmployeeMapper.toResponse(employee);
    }

    @Override
    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        String email = request.email().trim();
        if (employeeRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An employee already exists with email: " + email);
        }
        Department department = findDepartment(request.departmentId());

        Employee employee = new Employee();
        EmployeeMapper.updateEntity(employee, request, department);
        Employee saved = employeeRepository.save(employee);
        return EmployeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));

        String email = request.email().trim();
        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("An employee already exists with email: " + email);
        }
        Department department = findDepartment(request.departmentId());

        EmployeeMapper.updateEntity(employee, request, department);
        // saveAndFlush writes the change now, so updatedAt is filled in the response
        Employee saved = employeeRepository.saveAndFlush(employee);
        return EmployeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        employeeRepository.delete(employee);
    }

    private Department findDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", departmentId));
    }
}

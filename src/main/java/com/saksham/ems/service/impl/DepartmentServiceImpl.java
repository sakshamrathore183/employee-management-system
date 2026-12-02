package com.saksham.ems.service.impl;

import com.saksham.ems.dto.DepartmentRequest;
import com.saksham.ems.dto.DepartmentResponse;
import com.saksham.ems.entity.Department;
import com.saksham.ems.exception.ConflictException;
import com.saksham.ems.exception.ResourceNotFoundException;
import com.saksham.ems.mapper.DepartmentMapper;
import com.saksham.ems.repository.DepartmentRepository;
import com.saksham.ems.repository.EmployeeRepository;
import com.saksham.ems.service.DepartmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true) // default for all methods: read-only transaction
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    /** Constructor injection: Spring passes the repository beans in automatically. */
    public DepartmentServiceImpl(DepartmentRepository departmentRepository,
                                 EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAllByOrderByNameAsc()
                .stream()
                .map(department -> DepartmentMapper.toResponse(
                        department, employeeRepository.countByDepartmentId(department.getId())))
                .toList();
    }

    @Override
    public DepartmentResponse getDepartmentById(Long id) {
        Department department = findDepartment(id);
        return DepartmentMapper.toResponse(department, employeeRepository.countByDepartmentId(id));
    }

    @Override
    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        String name = request.name().trim();
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Department already exists with name: " + name);
        }
        Department department = new Department();
        DepartmentMapper.updateEntity(department, request);
        Department saved = departmentRepository.save(department);
        return DepartmentMapper.toResponse(saved, 0);
    }

    @Override
    @Transactional
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request) {
        Department department = findDepartment(id);
        String name = request.name().trim();
        if (departmentRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("Department already exists with name: " + name);
        }
        DepartmentMapper.updateEntity(department, request);
        Department saved = departmentRepository.saveAndFlush(department);
        return DepartmentMapper.toResponse(saved, employeeRepository.countByDepartmentId(id));
    }

    @Override
    @Transactional
    public void deleteDepartment(Long id) {
        Department department = findDepartment(id);
        if (employeeRepository.existsByDepartmentId(id)) {
            throw new ConflictException("Cannot delete department '" + department.getName()
                    + "' because it still has employees. Move or delete those employees first.");
        }
        departmentRepository.delete(department);
    }

    private Department findDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));
    }
}

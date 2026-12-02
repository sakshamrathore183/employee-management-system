package com.saksham.ems.repository;

import com.saksham.ems.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA generates the implementation of this interface at runtime.
 * JpaRepository already gives us save(), findById(), findAll(), deleteById(), count() ...
 * Extra methods are "derived queries": Spring builds the SQL from the method name.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<Department> findAllByOrderByNameAsc();
}

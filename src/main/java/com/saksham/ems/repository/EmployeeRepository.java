package com.saksham.ems.repository;

import com.saksham.ems.entity.EmploymentStatus;
import com.saksham.ems.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    long countByStatus(EmploymentStatus status);

    long countByDepartmentId(Long departmentId);

    boolean existsByDepartmentId(Long departmentId);

    /**
     * Loads one employee together with its department in a single SQL query
     * (JOIN FETCH avoids an extra query for the LAZY department).
     */
    @Query("SELECT e FROM Employee e JOIN FETCH e.department WHERE e.id = :id")
    Optional<Employee> findByIdWithDepartment(@Param("id") Long id);

    /**
     * Search + filter in one JPQL query. Every filter is optional:
     * when a parameter is null, its condition is skipped.
     *  - keyword      : matches first name, last name, full name, email or exact employee ID
     *  - departmentId : only employees of this department
     *  - status       : only ACTIVE or INACTIVE employees
     */
    @Query("""
            SELECT e FROM Employee e
            JOIN FETCH e.department d
            WHERE (:keyword IS NULL
                   OR LOWER(e.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(CONCAT(e.firstName, ' ', e.lastName)) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(e.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR CAST(e.id AS String) = :keyword)
              AND (:departmentId IS NULL OR d.id = :departmentId)
              AND (:status IS NULL OR e.status = :status)
            ORDER BY e.id
            """)
    List<Employee> search(@Param("keyword") String keyword,
                          @Param("departmentId") Long departmentId,
                          @Param("status") EmploymentStatus status);

    /** Number of employees in each department, used by the dashboard. */
    @Query("""
            SELECT d.name, COUNT(e.id) FROM Department d
            LEFT JOIN Employee e ON e.department = d
            GROUP BY d.id, d.name
            ORDER BY d.name
            """)
    List<Object[]> countEmployeesPerDepartment();
}

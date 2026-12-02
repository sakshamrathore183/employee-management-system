package com.saksham.ems.config;

import com.saksham.ems.entity.Department;
import com.saksham.ems.entity.EmploymentStatus;
import com.saksham.ems.entity.Employee;
import com.saksham.ems.repository.DepartmentRepository;
import com.saksham.ems.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Inserts sample data the first time the application starts (only when the tables are empty),
 * so the dashboard and lists have something to show during a demo.
 * Turn it off with: app.seed-data=false in application.properties
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final boolean seedData;

    public DataSeeder(DepartmentRepository departmentRepository,
                      EmployeeRepository employeeRepository,
                      @Value("${app.seed-data:true}") boolean seedData) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.seedData = seedData;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedData || departmentRepository.count() > 0) {
            return; // data already exists, nothing to do
        }

        Department engineering = departmentRepository.save(
                new Department("Engineering", "Software development and IT infrastructure"));
        Department hr = departmentRepository.save(
                new Department("Human Resources", "Recruitment, onboarding and employee relations"));
        Department finance = departmentRepository.save(
                new Department("Finance", "Accounting, payroll and budgeting"));
        Department marketing = departmentRepository.save(
                new Department("Marketing", "Brand, campaigns and market research"));

        save("Aarav", "Sharma", "aarav.sharma@ems.com", "9876543210", "Senior Software Engineer",
                "95000.00", LocalDate.of(2021, 6, 14), EmploymentStatus.ACTIVE, engineering);
        save("Priya", "Verma", "priya.verma@ems.com", "9876543211", "Software Engineer",
                "70000.00", LocalDate.of(2023, 1, 9), EmploymentStatus.ACTIVE, engineering);
        save("Rohan", "Gupta", "rohan.gupta@ems.com", "9876543212", "QA Engineer",
                "55000.00", LocalDate.of(2022, 3, 21), EmploymentStatus.INACTIVE, engineering);
        save("Ananya", "Iyer", "ananya.iyer@ems.com", "9876543213", "HR Manager",
                "80000.00", LocalDate.of(2020, 8, 3), EmploymentStatus.ACTIVE, hr);
        save("Vikram", "Singh", "vikram.singh@ems.com", "9876543214", "Recruiter",
                "45000.00", LocalDate.of(2024, 2, 12), EmploymentStatus.ACTIVE, hr);
        save("Neha", "Patel", "neha.patel@ems.com", "9876543215", "Financial Analyst",
                "65000.00", LocalDate.of(2022, 11, 1), EmploymentStatus.ACTIVE, finance);
        save("Karan", "Mehta", "karan.mehta@ems.com", "9876543216", "Accountant",
                "50000.00", LocalDate.of(2021, 4, 19), EmploymentStatus.INACTIVE, finance);
        save("Sneha", "Reddy", "sneha.reddy@ems.com", "9876543217", "Marketing Executive",
                "48000.00", LocalDate.of(2023, 7, 24), EmploymentStatus.ACTIVE, marketing);

        log.info("Sample data inserted: {} departments, {} employees",
                departmentRepository.count(), employeeRepository.count());
    }

    private void save(String firstName, String lastName, String email, String phone, String designation,
                      String salary, LocalDate joiningDate, EmploymentStatus status, Department department) {
        Employee employee = new Employee();
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(email);
        employee.setPhone(phone);
        employee.setDesignation(designation);
        employee.setSalary(new BigDecimal(salary));
        employee.setJoiningDate(joiningDate);
        employee.setStatus(status);
        employee.setDepartment(department);
        employeeRepository.save(employee);
    }
}

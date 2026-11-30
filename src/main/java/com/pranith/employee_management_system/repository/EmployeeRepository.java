package com.pranith.employee_management_system.repository;

import com.pranith.employee_management_system.model.Employee;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmail(String email);

    List<Employee> findByNameContainingIgnoreCase(String name, Sort sort);

    List<Employee> findByDepartmentIgnoreCase(String department, Sort sort);

    List<Employee> findByNameContainingIgnoreCaseAndDepartmentIgnoreCase(String name, String department, Sort sort);
}
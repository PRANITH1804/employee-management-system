package com.pranith.employee_management_system.service;

import com.pranith.employee_management_system.exception.DuplicateEmailException;
import com.pranith.employee_management_system.exception.ResourceNotFoundException;
import com.pranith.employee_management_system.model.Employee;
import com.pranith.employee_management_system.repository.EmployeeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class EmployeeService {

    // Only these fields may be used for sorting, so a bad value cannot break the query.
    private static final Set<String> SORTABLE_FIELDS =
            Set.of("id", "name", "email", "department", "designation", "salary");

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public Employee create(Employee employee) {
        if (repository.existsByEmail(employee.getEmail())) {
            throw new DuplicateEmailException("Email already in use: " + employee.getEmail());
        }
        employee.setId(null);
        return repository.save(employee);
    }

    public Employee getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id " + id));
    }

    public List<Employee> getAll(String search, String department, String sortBy, String direction) {
        String field = SORTABLE_FIELDS.contains(sortBy) ? sortBy : "id";
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sort = Sort.by(dir, field);

        boolean hasSearch = search != null && !search.isBlank();
        boolean hasDepartment = department != null && !department.isBlank();

        if (hasSearch && hasDepartment) {
            return repository.findByNameContainingIgnoreCaseAndDepartmentIgnoreCase(search, department, sort);
        }
        if (hasSearch) {
            return repository.findByNameContainingIgnoreCase(search, sort);
        }
        if (hasDepartment) {
            return repository.findByDepartmentIgnoreCase(department, sort);
        }
        return repository.findAll(sort);
    }

    public Employee update(Long id, Employee updated) {
        Employee existing = getById(id);
        boolean emailChanged = !existing.getEmail().equalsIgnoreCase(updated.getEmail());
        if (emailChanged && repository.existsByEmail(updated.getEmail())) {
            throw new DuplicateEmailException("Email already in use: " + updated.getEmail());
        }
        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setDepartment(updated.getDepartment());
        existing.setDesignation(updated.getDesignation());
        existing.setSalary(updated.getSalary());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }
}
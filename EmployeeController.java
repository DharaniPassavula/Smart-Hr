package com.smarthr.controller;

import com.smarthr.entity.Employee;
import com.smarthr.repository.EmployeeRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeRepository repository;
    public EmployeeController(EmployeeRepository repository) { this.repository = repository; }

    @GetMapping public List<Employee> all() { return repository.findAll(); }

    @GetMapping("/{id}")
    public Employee one(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee create(@Valid @RequestBody Employee employee) {
        if (repository.existsByEmail(employee.getEmail()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        employee.setId(null);
        return repository.save(employee);
    }

    @PutMapping("/{id}")
    public Employee update(@PathVariable Long id, @Valid @RequestBody Employee input) {
        Employee current = one(id);
        if (!current.getEmail().equals(input.getEmail()) && repository.existsByEmail(input.getEmail()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        current.setFullName(input.getFullName());
        current.setEmail(input.getEmail());
        current.setDepartment(input.getDepartment());
        current.setDesignation(input.getDesignation());
        current.setJoiningDate(input.getJoiningDate());
        current.setPhone(input.getPhone());
        current.setStatus(input.getStatus());
        return repository.save(current);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { repository.delete(one(id)); }
}

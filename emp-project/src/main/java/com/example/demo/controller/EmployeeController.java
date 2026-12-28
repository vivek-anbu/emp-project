package com.example.demo.controller;

import com.example.demo.entity.Address;
import com.example.demo.entity.Department;
import com.example.demo.entity.Employee;
import com.example.demo.entity.EmployeeRequest;
import com.example.demo.entity.Project;
import com.example.demo.repo.DepartmentRepository;
import com.example.demo.repo.EmployeeRepository;
import com.example.demo.repo.ProjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/employees")
public class EmployeeController {
    private final EmployeeRepository employees;
    private final DepartmentRepository departments;
    private final ProjectRepository projects;

    public EmployeeController(EmployeeRepository employees,
                              DepartmentRepository departments,
                              ProjectRepository projects) {
        this.employees = employees;
        this.departments = departments;
        this.projects = projects;
    }

    @GetMapping
    public List<Employee> all() {
        return employees.findAll();
    }

    @GetMapping("/{id}")
    public Employee one(@PathVariable Long id) {
        return employees.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Employee create(@RequestBody EmployeeRequest request) {
        Employee employee = new Employee(request.getName(), request.getSalary());
        applyRequest(employee, request);
        return employees.save(employee);
    }

    @PutMapping("/{id}")
    @Transactional
    public Employee update(@PathVariable Long id, @RequestBody EmployeeRequest request) {
        Employee employee = one(id);
        employee.setName(request.getName());
        employee.setSalary(request.getSalary());
        applyRequest(employee, request);
        return employees.save(employee);
    }

    @PutMapping("/{id}/projects/{projectId}")
    @Transactional
    public Employee assignProject(@PathVariable Long id, @PathVariable Long projectId) {
        Employee employee = one(id);
        employee.getProjects().add(findProject(projectId));
        return employee;
    }

    @GetMapping({"/by-project/{projectId}", "/projects/{projectId}/employees"})
    public Set<Employee> byProject(@PathVariable Long projectId) {
        return findProject(projectId).getEmployees();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        employees.delete(one(id));
    }

    private void applyRequest(Employee employee, EmployeeRequest request) {
        if (request.getCity() == null || request.getCity().isBlank()) {
            employee.setAddress(null);
        } else if (employee.getAddress() == null) {
            employee.setAddress(new Address(request.getCity()));
        } else {
            employee.getAddress().setCity(request.getCity());
        }

        Department department = request.getDepartmentId() == null
                ? null
                : departments.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found"));
        employee.setDepartment(department);

        Set<Project> selectedProjects = request.getProjectIds() == null
                ? Set.of()
                : request.getProjectIds().stream().map(this::findProject).collect(Collectors.toSet());
        employee.getProjects().clear();
        employee.getProjects().addAll(selectedProjects);
    }

    private Project findProject(Long id) {
        return projects.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }
}

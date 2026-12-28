package com.example.demo.config;

import com.example.demo.entity.Address;
import com.example.demo.entity.Department;
import com.example.demo.entity.Employee;
import com.example.demo.entity.Project;
import com.example.demo.repo.DepartmentRepository;
import com.example.demo.repo.EmployeeRepository;
import com.example.demo.repo.ProjectRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {
    private final DepartmentRepository departments;
    private final DepartmentRepository departments;
    private final DepartmentRepository departments;
    private final ProjectRepository projects;
    private final EmployeeRepository employees;

    public DataLoader(DepartmentRepository d, ProjectRepository p, EmployeeRepository e) {
        this.departments = d;
        this.projects = p;
        this.employees = e;
    }

    @Override
    public void run(String... args) {
        Department it = departments.save(new Department("IT"));
        Project bank = projects.save(new Project("Banking App"));
        Project shop = projects.save(new Project("Shopping Site"));

        Employee ravi = new Employee("Ravi", 30000);
        ravi.setAddress(new Address("Chennai"));
        ravi.setDepartment(it);
        ravi.getProjects().add(bank);
        ravi.getProjects().add(shop);
        employees.save(ravi);

        Employee priya = new Employee("Priya", 35000);
        priya.setAddress(new Address("Madurai"));
        priya.setDepartment(it);
        priya.getProjects().add(bank);
        employees.save(priya);
    }
}

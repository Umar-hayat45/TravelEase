package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final JdbcTemplate jdbcTemplate;

    public EmployeeController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> getAllEmployees() {
        return jdbcTemplate.queryForList("SELECT * FROM Employee");
    }

    @PostMapping
    public Map<String, String> addEmployee(@RequestBody Map<String, Object> e) {

        jdbcTemplate.update(
            "INSERT INTO Employee (Name, Job_Title, Phone, Hire_Date, Salary, Manager_ID) VALUES (?, ?, ?, ?, ?, ?)",
            e.get("Name"),
            e.get("Job_Title"),
            e.get("Phone"),
            e.get("Hire_Date"),
            e.get("Salary"),
            e.get("Manager_ID")
        );

        return Map.of("message", "Employee added successfully.");
    }

    @PutMapping("/{id}")
    public Map<String, String> updateEmployee(
            @PathVariable int id,
            @RequestBody Map<String, Object> e) {

        int rows = jdbcTemplate.update(
            "UPDATE Employee SET Name=?, Job_Title=?, Phone=?, Hire_Date=?, Salary=?, Manager_ID=? WHERE Employee_ID=?",
            e.get("Name"),
            e.get("Job_Title"),
            e.get("Phone"),
            e.get("Hire_Date"),
            e.get("Salary"),
            e.get("Manager_ID"),
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Employee not found.");
        }

        return Map.of("message", "Employee updated successfully.");
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteEmployee(@PathVariable int id) {

        int rows = jdbcTemplate.update(
            "DELETE FROM Employee WHERE Employee_ID=?",
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Employee not found.");
        }

        return Map.of("message", "Employee deleted successfully.");
    }
}

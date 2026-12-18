package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final JdbcTemplate jdbcTemplate;

    public CustomerController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // GET: Display all customers
    @GetMapping
    public List<Map<String, Object>> getAllCustomers() {
        return jdbcTemplate.queryForList(
            "SELECT * FROM Customer"
        );
    }

    // POST: Add customer
    @PostMapping
    public Map<String, String> addCustomer(
            @RequestBody Map<String, Object> customer) {

        String sql = """
            INSERT INTO Customer
            (Name, CNIC_Passport_No, Phone, Email, Address)
            VALUES (?, ?, ?, ?, ?)
            """;

        jdbcTemplate.update(
            sql,
            customer.get("Name"),
            customer.get("CNIC_Passport_No"),
            customer.get("Phone"),
            customer.get("Email"),
            customer.get("Address")
        );

        return Map.of("message", "Customer added successfully.");
    }

    // PUT: Update customer
    @PutMapping("/{id}")
    public Map<String, String> updateCustomer(
            @PathVariable int id,
            @RequestBody Map<String, Object> customer) {

        String sql = """
            UPDATE Customer
            SET Name = ?, CNIC_Passport_No = ?,
                Phone = ?, Email = ?, Address = ?
            WHERE Customer_ID = ?
            """;

        int rows = jdbcTemplate.update(
            sql,
            customer.get("Name"),
            customer.get("CNIC_Passport_No"),
            customer.get("Phone"),
            customer.get("Email"),
            customer.get("Address"),
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Customer not found.");
        }

        return Map.of("message", "Customer updated successfully.");
    }

    // DELETE: Remove customer
    @DeleteMapping("/{id}")
    public Map<String, String> deleteCustomer(
            @PathVariable int id) {

        int rows = jdbcTemplate.update(
            "DELETE FROM Customer WHERE Customer_ID = ?",
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Customer not found.");
        }

        return Map.of("message", "Customer deleted successfully.");
    }
}

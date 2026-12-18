package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/packages")
public class PackageController {

    private final JdbcTemplate jdbcTemplate;

    public PackageController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> getAllPackages() {
        return jdbcTemplate.queryForList(
            "SELECT * FROM Tour_Package"
        );
    }

    @PostMapping
    public Map<String, String> addPackage(
            @RequestBody Map<String, Object> p) {

        jdbcTemplate.update(
            "INSERT INTO Tour_Package (Destination_ID, Package_Name, Duration_Days, Price) VALUES (?, ?, ?, ?)",
            p.get("Destination_ID"),
            p.get("Package_Name"),
            p.get("Duration_Days"),
            p.get("Price")
        );

        return Map.of("message", "Package added successfully.");
    }

    @PutMapping("/{id}")
    public Map<String, String> updatePackage(
            @PathVariable int id,
            @RequestBody Map<String, Object> p) {

        int rows = jdbcTemplate.update(
            "UPDATE Tour_Package SET Destination_ID=?, Package_Name=?, Duration_Days=?, Price=? WHERE Package_ID=?",
            p.get("Destination_ID"),
            p.get("Package_Name"),
            p.get("Duration_Days"),
            p.get("Price"),
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Package not found.");
        }

        return Map.of("message", "Package updated successfully.");
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deletePackage(@PathVariable int id) {

        int rows = jdbcTemplate.update(
            "DELETE FROM Tour_Package WHERE Package_ID=?",
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Package not found.");
        }

        return Map.of("message", "Package deleted successfully.");
    }
}

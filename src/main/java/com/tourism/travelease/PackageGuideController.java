package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/packageGuides")
public class PackageGuideController {

    private final JdbcTemplate jdbcTemplate;

    public PackageGuideController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> getAllAssignments() {
        return jdbcTemplate.queryForList(
            "SELECT * FROM Package_Guide"
        );
    }

    @PostMapping
    public Map<String, String> addAssignment(
            @RequestBody Map<String, Object> a) {

        try {
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM Package_Guide WHERE Package_ID=? AND Guide_ID=?",
                Integer.class,
                a.get("Package_ID"),
                a.get("Guide_ID")
            );

            if (count != null && count > 0) {
                throw new DuplicateKeyException(
                    "This guide is already assigned to this package."
                );
            }

            jdbcTemplate.update(
                "INSERT INTO Package_Guide (Package_ID, Guide_ID, Assigned_Date) VALUES (?, ?, ?)",
                a.get("Package_ID"),
                a.get("Guide_ID"),
                a.get("Assigned_Date")
            );

            return Map.of(
                "message",
                "Package guide assigned successfully."
            );

        } catch (DuplicateKeyException e) {
            throw e;
        }
    }

    @PutMapping("/{id}")
    public Map<String, String> updateAssignment(
            @PathVariable int id,
            @RequestBody Map<String, Object> a) {

        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM Package_Guide WHERE Package_ID=? AND Guide_ID=? AND Assignment_ID<>?",
            Integer.class,
            a.get("Package_ID"),
            a.get("Guide_ID"),
            id
        );

        if (count != null && count > 0) {
            throw new DuplicateKeyException(
                "This guide is already assigned to this package."
            );
        }

        int rows = jdbcTemplate.update(
            "UPDATE Package_Guide SET Package_ID=?, Guide_ID=?, Assigned_Date=? WHERE Assignment_ID=?",
            a.get("Package_ID"),
            a.get("Guide_ID"),
            a.get("Assigned_Date"),
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Package guide assignment not found."
            );
        }

        return Map.of(
            "message",
            "Package guide assignment updated successfully."
        );
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteAssignment(
            @PathVariable int id) {

        int rows = jdbcTemplate.update(
            "DELETE FROM Package_Guide WHERE Assignment_ID=?",
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Package guide assignment not found."
            );
        }

        return Map.of(
            "message",
            "Package guide assignment deleted successfully."
        );
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Map<String, String>> handleDuplicate(
            DuplicateKeyException e) {

        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(Map.of(
                "message",
                "This guide is already assigned to this package. Please select a different combination."
            ));
    }
}

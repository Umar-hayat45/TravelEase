package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/guides")
public class TourGuideController {

    private final JdbcTemplate jdbcTemplate;

    public TourGuideController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> getAllGuides() {
        return jdbcTemplate.queryForList("SELECT * FROM Tour_Guide");
    }

    @PostMapping
    public Map<String, String> addGuide(@RequestBody Map<String, Object> g) {

        jdbcTemplate.update(
            "INSERT INTO Tour_Guide (Employee_ID, Experience_Years) VALUES (?, ?)",
            g.get("Employee_ID"),
            g.get("Experience_Years")
        );

        return Map.of("message", "Tour guide added successfully.");
    }

    @PutMapping("/{id}")
    public Map<String, String> updateGuide(
            @PathVariable int id,
            @RequestBody Map<String, Object> g) {

        int rows = jdbcTemplate.update(
            "UPDATE Tour_Guide SET Employee_ID=?, Experience_Years=? WHERE Guide_ID=?",
            g.get("Employee_ID"),
            g.get("Experience_Years"),
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Tour guide not found.");
        }

        return Map.of("message", "Tour guide updated successfully.");
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteGuide(@PathVariable int id) {

        int rows = jdbcTemplate.update(
            "DELETE FROM Tour_Guide WHERE Guide_ID=?",
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Tour guide not found.");
        }

        return Map.of("message", "Tour guide deleted successfully.");
    }
}

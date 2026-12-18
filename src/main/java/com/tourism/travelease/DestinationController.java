package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/destinations")
public class DestinationController {

    private final JdbcTemplate jdbcTemplate;

    public DestinationController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> getAllDestinations() {
        return jdbcTemplate.queryForList(
            "SELECT * FROM Destination"
        );
    }

    @PostMapping
    public Map<String, String> addDestination(
            @RequestBody Map<String, Object> d) {

        jdbcTemplate.update(
            "INSERT INTO Destination (Destination_Name, Country, City, Description) VALUES (?, ?, ?, ?)",
            d.get("Destination_Name"),
            d.get("Country"),
            d.get("City"),
            d.get("Description")
        );

        return Map.of("message", "Destination added successfully.");
    }

    @PutMapping("/{id}")
    public Map<String, String> updateDestination(
            @PathVariable int id,
            @RequestBody Map<String, Object> d) {

        int rows = jdbcTemplate.update(
            "UPDATE Destination SET Destination_Name=?, Country=?, City=?, Description=? WHERE Destination_ID=?",
            d.get("Destination_Name"),
            d.get("Country"),
            d.get("City"),
            d.get("Description"),
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Destination not found.");
        }

        return Map.of("message", "Destination updated successfully.");
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteDestination(@PathVariable int id) {

        int rows = jdbcTemplate.update(
            "DELETE FROM Destination WHERE Destination_ID=?",
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Destination not found.");
        }

        return Map.of("message", "Destination deleted successfully.");
    }
}

package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transports")
public class TransportationController {

    private final JdbcTemplate jdbcTemplate;

    public TransportationController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> getAllTransports() {
        return jdbcTemplate.queryForList("SELECT * FROM Transportation");
    }

    @PostMapping
    public Map<String, String> addTransport(@RequestBody Map<String, Object> t) {

        jdbcTemplate.update(
            "INSERT INTO Transportation (Package_ID, Transport_Type, Provider_Name, Departure, Arrival, Fare) VALUES (?, ?, ?, ?, ?, ?)",
            t.get("Package_ID"),
            t.get("Transport_Type"),
            t.get("Provider_Name"),
            t.get("Departure"),
            t.get("Arrival"),
            t.get("Fare")
        );

        return Map.of("message", "Transportation added successfully.");
    }

    @PutMapping("/{id}")
    public Map<String, String> updateTransport(
            @PathVariable int id,
            @RequestBody Map<String, Object> t) {

        int rows = jdbcTemplate.update(
            "UPDATE Transportation SET Package_ID=?, Transport_Type=?, Provider_Name=?, Departure=?, Arrival=?, Fare=? WHERE Transport_ID=?",
            t.get("Package_ID"),
            t.get("Transport_Type"),
            t.get("Provider_Name"),
            t.get("Departure"),
            t.get("Arrival"),
            t.get("Fare"),
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Transportation record not found.");
        }

        return Map.of("message", "Transportation updated successfully.");
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteTransport(@PathVariable int id) {

        int rows = jdbcTemplate.update(
            "DELETE FROM Transportation WHERE Transport_ID=?",
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Transportation record not found.");
        }

        return Map.of("message", "Transportation deleted successfully.");
    }
}

package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {

    private final JdbcTemplate jdbcTemplate;

    public HotelController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> getAllHotels() {
        return jdbcTemplate.queryForList("SELECT * FROM Hotel");
    }

    @PostMapping
    public Map<String, String> addHotel(@RequestBody Map<String, Object> h) {

        jdbcTemplate.update(
            "INSERT INTO Hotel (Destination_ID, Hotel_Name, Contact_No, Rating) VALUES (?, ?, ?, ?)",
            h.get("Destination_ID"),
            h.get("Hotel_Name"),
            h.get("Contact_No"),
            h.get("Rating")
        );

        return Map.of("message", "Hotel added successfully.");
    }

    @PutMapping("/{id}")
    public Map<String, String> updateHotel(
            @PathVariable int id,
            @RequestBody Map<String, Object> h) {

        int rows = jdbcTemplate.update(
            "UPDATE Hotel SET Destination_ID=?, Hotel_Name=?, Contact_No=?, Rating=? WHERE Hotel_ID=?",
            h.get("Destination_ID"),
            h.get("Hotel_Name"),
            h.get("Contact_No"),
            h.get("Rating"),
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Hotel not found.");
        }

        return Map.of("message", "Hotel updated successfully.");
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteHotel(@PathVariable int id) {

        int rows = jdbcTemplate.update(
            "DELETE FROM Hotel WHERE Hotel_ID=?",
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Hotel not found.");
        }

        return Map.of("message", "Hotel deleted successfully.");
    }
}

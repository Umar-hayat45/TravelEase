package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final JdbcTemplate jdbcTemplate;

    public ReviewController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> getAllReviews() {
        return jdbcTemplate.queryForList("SELECT * FROM Review");
    }

    @PostMapping
    public Map<String, String> addReview(@RequestBody Map<String, Object> r) {

        jdbcTemplate.update(
            "INSERT INTO Review (Customer_ID, Destination_ID, Rating, Comments, Review_Date) VALUES (?, ?, ?, ?, ?)",
            r.get("Customer_ID"),
            r.get("Destination_ID"),
            r.get("Rating"),
            r.get("Comments"),
            r.get("Review_Date")
        );

        return Map.of("message", "Review added successfully.");
    }

    @PutMapping("/{id}")
    public Map<String, String> updateReview(
            @PathVariable int id,
            @RequestBody Map<String, Object> r) {

        int rows = jdbcTemplate.update(
            "UPDATE Review SET Customer_ID=?, Destination_ID=?, Rating=?, Comments=?, Review_Date=? WHERE Review_ID=?",
            r.get("Customer_ID"),
            r.get("Destination_ID"),
            r.get("Rating"),
            r.get("Comments"),
            r.get("Review_Date"),
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Review not found.");
        }

        return Map.of("message", "Review updated successfully.");
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteReview(@PathVariable int id) {

        int rows = jdbcTemplate.update(
            "DELETE FROM Review WHERE Review_ID=?",
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Review not found.");
        }

        return Map.of("message", "Review deleted successfully.");
    }
}

package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final JdbcTemplate jdbcTemplate;

    public BookingController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> getAllBookings() {
        return jdbcTemplate.queryForList("SELECT * FROM Booking");
    }

    @PostMapping
    public Map<String, String> addBooking(@RequestBody Map<String, Object> b) {

        jdbcTemplate.update(
            "INSERT INTO Booking (Customer_ID, Package_ID, Booking_Date, Number_of_People, Booking_Status) VALUES (?, ?, ?, ?, ?)",
            b.get("Customer_ID"),
            b.get("Package_ID"),
            b.get("Booking_Date"),
            b.get("Number_of_People"),
            b.get("Booking_Status")
        );

        return Map.of("message", "Booking added successfully.");
    }

    @PutMapping("/{id}")
    public Map<String, String> updateBooking(
            @PathVariable int id,
            @RequestBody Map<String, Object> b) {

        int rows = jdbcTemplate.update(
            "UPDATE Booking SET Customer_ID=?, Package_ID=?, Booking_Date=?, Number_of_People=?, Booking_Status=? WHERE Booking_ID=?",
            b.get("Customer_ID"),
            b.get("Package_ID"),
            b.get("Booking_Date"),
            b.get("Number_of_People"),
            b.get("Booking_Status"),
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Booking not found.");
        }

        return Map.of("message", "Booking updated successfully.");
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteBooking(@PathVariable int id) {

        int rows = jdbcTemplate.update(
            "DELETE FROM Booking WHERE Booking_ID=?",
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Booking not found.");
        }

        return Map.of("message", "Booking deleted successfully.");
    }
}

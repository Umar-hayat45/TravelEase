package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final JdbcTemplate jdbcTemplate;

    public PaymentController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> getAllPayments() {
        return jdbcTemplate.queryForList("SELECT * FROM Payment");
    }

    @PostMapping
    public Map<String, String> addPayment(@RequestBody Map<String, Object> p) {

        jdbcTemplate.update(
            "INSERT INTO Payment (Booking_ID, Payment_Date, Amount, Payment_Method) VALUES (?, ?, ?, ?)",
            p.get("Booking_ID"),
            p.get("Payment_Date"),
            p.get("Amount"),
            p.get("Payment_Method")
        );

        return Map.of("message", "Payment added successfully.");
    }

    @PutMapping("/{id}")
    public Map<String, String> updatePayment(
            @PathVariable int id,
            @RequestBody Map<String, Object> p) {

        int rows = jdbcTemplate.update(
            "UPDATE Payment SET Booking_ID=?, Payment_Date=?, Amount=?, Payment_Method=? WHERE Payment_ID=?",
            p.get("Booking_ID"),
            p.get("Payment_Date"),
            p.get("Amount"),
            p.get("Payment_Method"),
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Payment not found.");
        }

        return Map.of("message", "Payment updated successfully.");
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deletePayment(@PathVariable int id) {

        int rows = jdbcTemplate.update(
            "DELETE FROM Payment WHERE Payment_ID=?",
            id
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Payment not found.");
        }

        return Map.of("message", "Payment deleted successfully.");
    }
}

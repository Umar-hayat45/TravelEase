package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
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

    /**
     * Same rule as the trg_payment_no_overpay_* triggers: a booking can never
     * be paid more than its total amount. Checked here too so the rule still
     * holds on MySQL hosts where triggers cannot be created (they need the
     * SUPER privilege when binary logging is on).
     */
    private void checkNotOverpaid(Object bookingId, Object amount, Integer excludePaymentId) {
        if (bookingId == null || amount == null) {
            return;
        }
        BigDecimal newAmount = new BigDecimal(String.valueOf(amount));
        List<BigDecimal> totals = jdbcTemplate.queryForList(
            "SELECT tp.Price * b.Number_of_People FROM Booking b " +
            "INNER JOIN Tour_Package tp ON b.Package_ID = tp.Package_ID WHERE b.Booking_ID = ?",
            BigDecimal.class, bookingId);
        if (totals.isEmpty() || totals.get(0) == null) {
            return;
        }
        BigDecimal paid = excludePaymentId == null
            ? jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(Amount), 0) FROM Payment WHERE Booking_ID = ?",
                BigDecimal.class, bookingId)
            : jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(Amount), 0) FROM Payment WHERE Booking_ID = ? AND Payment_ID <> ?",
                BigDecimal.class, bookingId, excludePaymentId);
        if (paid.add(newAmount).compareTo(totals.get(0)) > 0) {
            throw new IllegalArgumentException(
                "Payment rejected: total payments would exceed the booking amount.");
        }
    }

    @PostMapping
    public Map<String, String> addPayment(@RequestBody Map<String, Object> p) {

        checkNotOverpaid(p.get("Booking_ID"), p.get("Amount"), null);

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

        checkNotOverpaid(p.get("Booking_ID"), p.get("Amount"), id);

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

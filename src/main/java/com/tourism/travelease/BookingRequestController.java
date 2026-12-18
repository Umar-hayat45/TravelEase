package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * New Booking form: saves Customer + Booking + Payment in ONE transaction.
 * If any step fails, nothing is saved (rollback).
 */
@RestController
@RequestMapping("/api/booking-requests")
public class BookingRequestController {

    private final JdbcTemplate jdbcTemplate;

    public BookingRequestController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostMapping
    @Transactional
    public Map<String, Object> createBooking(@RequestBody Map<String, Object> request) {

        Map<String, Object> customer = section(request, "customer");
        Map<String, Object> booking = section(request, "booking");
        Map<String, Object> payment = section(request, "payment");

        // ---- validation ----
        String name = text(customer.get("Name"));
        String cnic = text(customer.get("CNIC_Passport_No")).replace("-", "").replace(" ", "");
        String phone = text(customer.get("Phone"));

        if (name.isEmpty()) {
            throw new IllegalArgumentException("Please enter the customer's name.");
        }
        if (!cnic.matches("[0-9]{13}")) {
            throw new IllegalArgumentException("CNIC must contain exactly 13 digits.");
        }
        if (!phone.matches("[0-9]{11}")) {
            throw new IllegalArgumentException("Phone number must contain exactly 11 digits.");
        }

        int people = number(booking.get("Number_of_People"), "Number of people").intValue();
        if (people < 1) {
            throw new IllegalArgumentException("Number of people must be at least 1.");
        }
        BigDecimal amount = number(payment.get("Amount"), "Payment amount");

        List<Map<String, Object>> packages = jdbcTemplate.queryForList(
            "SELECT Price FROM Tour_Package WHERE Package_ID = ?", booking.get("Package_ID"));
        if (packages.isEmpty()) {
            throw new IllegalArgumentException("Please select a valid tour package.");
        }
        BigDecimal total = ((BigDecimal) packages.get(0).get("Price"))
            .multiply(BigDecimal.valueOf(people));
        if (amount.signum() <= 0 || amount.compareTo(total) > 0) {
            throw new IllegalArgumentException(
                "Payment must be above 0 and not more than the total (" + total + ").");
        }

        // ---- 1. customer: reuse when the CNIC already exists ----
        boolean existing = false;
        Integer customerId;
        List<Map<String, Object>> found = jdbcTemplate.queryForList(
            "SELECT Customer_ID, Name FROM Customer WHERE CNIC_Passport_No = ?", cnic);

        if (!found.isEmpty()) {
            existing = true;
            String savedName = String.valueOf(found.get(0).get("Name"));
            if (!savedName.equalsIgnoreCase(name)) {
                throw new IllegalArgumentException("This CNIC already belongs to " + savedName + ".");
            }
            customerId = ((Number) found.get(0).get("Customer_ID")).intValue();
        } else {
            jdbcTemplate.update(
                "INSERT INTO Customer (Name, CNIC_Passport_No, Phone, Email, Address) VALUES (?, ?, ?, ?, ?)",
                name, cnic, phone, customer.get("Email"), customer.get("Address"));
            customerId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Integer.class);
        }

        // ---- 2. booking ----
        jdbcTemplate.update(
            "INSERT INTO Booking (Customer_ID, Package_ID, Booking_Date, Number_of_People, Booking_Status) VALUES (?, ?, ?, ?, ?)",
            customerId, booking.get("Package_ID"), booking.get("Booking_Date"),
            people, booking.get("Booking_Status"));
        Integer bookingId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Integer.class);

        // ---- 3. first payment ----
        jdbcTemplate.update(
            "INSERT INTO Payment (Booking_ID, Payment_Date, Amount, Payment_Method) VALUES (?, ?, ?, ?)",
            bookingId, payment.get("Payment_Date"), amount, payment.get("Payment_Method"));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", existing
            ? "Booking #" + bookingId + " saved. Existing customer record was used."
            : "Booking #" + bookingId + " saved. New customer registered.");
        response.put("customerId", customerId);
        response.put("bookingId", bookingId);
        return response;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> section(Map<String, Object> request, String key) {
        Object value = request.get(key);
        if (!(value instanceof Map)) {
            throw new IllegalArgumentException(
                "Booking details are incomplete. Please fill in all sections.");
        }
        return (Map<String, Object>) value;
    }

    private String text(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private BigDecimal number(Object value, String label) {
        try {
            return new BigDecimal(text(value));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a number.");
        }
    }
}

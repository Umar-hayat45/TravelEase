package com.tourism.travelease;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns MySQL errors (constraints, foreign keys, wrong data types) into
 * short readable messages that the frontend shows on screen.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Map<String, String> CHECK_MESSAGES = Map.ofEntries(
        Map.entry("chk_customer_cnic", "CNIC must be exactly 13 digits."),
        Map.entry("chk_customer_phone", "Phone number must be exactly 11 digits."),
        Map.entry("chk_employee_phone", "Phone number must be exactly 11 digits."),
        Map.entry("chk_hotel_contact", "Contact number must be exactly 11 digits."),
        Map.entry("chk_customer_name", "Name cannot be empty."),
        Map.entry("chk_employee_name", "Name cannot be empty."),
        Map.entry("chk_package_price", "Price must be greater than 0."),
        Map.entry("chk_package_duration", "Duration must be at least 1 day."),
        Map.entry("chk_hotel_rating", "Hotel rating must be between 1 and 5."),
        Map.entry("chk_review_rating", "Review rating must be between 1 and 5."),
        Map.entry("chk_booking_people", "Number of people must be at least 1."),
        Map.entry("chk_payment_amount", "Payment amount must be greater than 0."),
        Map.entry("chk_transport_fare", "Fare must be greater than 0."),
        Map.entry("chk_transport_route", "Departure and arrival must be different."),
        Map.entry("chk_employee_salary", "Salary must be greater than 0."),
        Map.entry("chk_guide_experience", "Experience cannot be negative.")
    );

    private static final Pattern CHECK_NAME = Pattern.compile("Check constraint '([^']+)'");

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
        return reply(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> database(DataAccessException e) {
        String raw = String.valueOf(e.getMostSpecificCause().getMessage());

        if (raw.contains("Cannot delete or update a parent row")) {
            return reply(HttpStatus.CONFLICT,
                "Cannot delete or change this record: other records depend on it (foreign key).");
        }
        if (raw.contains("Cannot add or update a child row")) {
            return reply(HttpStatus.BAD_REQUEST,
                "Invalid reference: the selected related record does not exist (foreign key).");
        }
        if (raw.contains("Duplicate entry")) {
            return reply(HttpStatus.CONFLICT,
                "Duplicate value: this record already exists (UNIQUE / PRIMARY KEY). " + raw);
        }
        Matcher m = CHECK_NAME.matcher(raw);
        if (m.find()) {
            String name = m.group(1);
            return reply(HttpStatus.BAD_REQUEST,
                CHECK_MESSAGES.getOrDefault(name, "Value rejected by a CHECK constraint.")
                    + " (" + name + ")");
        }
        if (raw.contains("cannot be null") || raw.contains("doesn't have a default value")) {
            return reply(HttpStatus.BAD_REQUEST, "A required field is empty (NOT NULL).");
        }
        if (raw.contains("Incorrect") || raw.contains("Data truncated")
                || raw.contains("Data too long") || raw.contains("Out of range")) {
            return reply(HttpStatus.BAD_REQUEST,
                "Invalid value: wrong data type, wrong format or too long for the column.");
        }
        // messages written by triggers (SIGNAL) and anything else
        return reply(HttpStatus.BAD_REQUEST, raw);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> other(Exception e) {
        return reply(HttpStatus.INTERNAL_SERVER_ERROR, "Server error: " + e.getMessage());
    }

    private ResponseEntity<Map<String, String>> reply(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }
}

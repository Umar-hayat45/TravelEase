package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/guideLanguages")
public class GuideLanguageController {

    private final JdbcTemplate jdbcTemplate;

    public GuideLanguageController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> getAllLanguages() {
        return jdbcTemplate.queryForList(
            "SELECT * FROM Guide_Language"
        );
    }

    @PostMapping
    public Map<String, String> addLanguage(
            @RequestBody Map<String, Object> data) {

        jdbcTemplate.update(
            "INSERT INTO Guide_Language (Guide_ID, Language) VALUES (?, ?)",
            data.get("Guide_ID"),
            data.get("Language")
        );

        return Map.of("message", "Guide language added successfully.");
    }

    @PutMapping("/{guideId}/{language}")
    public Map<String, String> updateLanguage(
            @PathVariable int guideId,
            @PathVariable String language,
            @RequestBody Map<String, Object> data) {

        int rows = jdbcTemplate.update(
            "UPDATE Guide_Language SET Guide_ID=?, Language=? WHERE Guide_ID=? AND Language=?",
            data.get("Guide_ID"),
            data.get("Language"),
            guideId,
            language
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Guide language not found.");
        }

        return Map.of("message", "Guide language updated successfully.");
    }

    @DeleteMapping("/{guideId}/{language}")
    public Map<String, String> deleteLanguage(
            @PathVariable int guideId,
            @PathVariable String language) {

        int rows = jdbcTemplate.update(
            "DELETE FROM Guide_Language WHERE Guide_ID=? AND Language=?",
            guideId,
            language
        );

        if (rows == 0) {
            throw new IllegalArgumentException("Guide language not found.");
        }

        return Map.of("message", "Guide language deleted successfully.");
    }
}

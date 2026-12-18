package com.tourism.travelease;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Lists the catalog queries and runs one of them on MySQL. */
@RestController
@RequestMapping("/api/queries")
public class QueryController {

    private final JdbcTemplate jdbcTemplate;

    public QueryController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> list() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (QueryCatalog.Q q : QueryCatalog.ALL) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("key", q.key());
            m.put("category", q.category());
            m.put("title", q.title());
            m.put("sql", q.sql());
            m.put("paramType", q.paramType());
            m.put("paramLabel", q.paramLabel());
            m.put("sample", q.sample());
            result.add(m);
        }
        return result;
    }

    @GetMapping("/{key}")
    public Map<String, Object> run(@PathVariable String key,
                                   @RequestParam(required = false) String value) {

        QueryCatalog.Q q = QueryCatalog.find(key).orElseThrow(
            () -> new IllegalArgumentException("Unknown query: " + key));

        List<Map<String, Object>> rows;
        if (q.paramType() == null) {
            rows = jdbcTemplate.queryForList(q.sql());
        } else {
            Object parameter = bind(q, value);
            rows = jdbcTemplate.queryForList(q.sql(), parameter);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("sql", q.sql());
        response.put("rows", rows);
        return response;
    }

    /** Converts the text typed by the user into the right Java type. */
    private Object bind(QueryCatalog.Q q, String raw) {
        String v = raw == null ? "" : raw.trim();
        if (v.isEmpty()) {
            throw new IllegalArgumentException("Please enter a value: " + q.paramLabel());
        }
        try {
            switch (q.paramType()) {
                case "int":     return Integer.valueOf(v);
                case "decimal": return new BigDecimal(v);
                case "like":    return "%" + v + "%";
                case "date":    return java.sql.Date.valueOf(LocalDate.parse(v));
                default:        return v;
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid number.");
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Enter the date as YYYY-MM-DD.");
        }
    }
}

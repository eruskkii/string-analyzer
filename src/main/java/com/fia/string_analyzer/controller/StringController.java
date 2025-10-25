package com.fia.string_analyzer.controller;

import com.fia.string_analyzer.dto.CreateStringRequest;
import com.fia.string_analyzer.dto.ListResponse;
import com.fia.string_analyzer.dto.NaturalLanguageResponse;
import com.fia.string_analyzer.dto.StringRecord;
import com.fia.string_analyzer.service.NaturalLanguageParser;
import com.fia.string_analyzer.service.StringService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE)
public class StringController {

    private final StringService service;

    private final NaturalLanguageParser nlp;

    public StringController(StringService service, NaturalLanguageParser nlp) {
        this.service = service;
        this.nlp = nlp;
    }

    @GetMapping("/")
    public String home() { return "String Analyzer us running. Use /strings";}

    // 1) Create /analyse
    @PostMapping(value = "/strings", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public StringRecord create(@Valid @RequestBody CreateStringRequest req) {
        try {
            return service.create(req.value());

        } catch (IllegalStateException e) {
            if ("already_exists".equals(e.getMessage())) {
                throw new ConflictException("String already exists in the system");
            }
            throw e;
        }
    }

    @GetMapping("/strings/{value}")
    public StringRecord getByValue (@PathVariable("value") String value) {
        return service.getByValue(value)
                .orElseThrow(() -> new NotFoundException ("String does not exist in the system"));
    }

    @GetMapping("/strings")
    public ListResponse list(
            @RequestParam(value = "is_palindrome", required = false) Boolean isPalindrome,
            @RequestParam(value = "min_length", required = false) Integer minLength,
            @RequestParam(value = "max_length", required = false) Integer maxLength,
            @RequestParam(value = "word_count", required = false) Integer wordCount,
            @RequestParam(value = "contains_character", required = false) String containsChar
    ) {
        if (containsChar != null && containsChar.length() != 1) {
            throw new BadRequestException("contains_character must be a single character");
        }

        List<StringRecord> data = service.filter(isPalindrome, minLength, maxLength, wordCount, containsChar);
        Map<String, Object> filters = new LinkedHashMap<>();
        if (isPalindrome != null) filters.put("is_palindrome", isPalindrome);
        if (minLength != null) filters.put("min_length", minLength);
        if (maxLength != null) filters.put("max_length", maxLength);
        if (wordCount != null) filters.put("word_count", wordCount);
        if (containsChar != null) filters.put("contains_character", containsChar);
        return new ListResponse(data, data.size(), filters);
    }

    @GetMapping("/strings/filter-by-natural-language")
    public NaturalLanguageResponse byNatural (@RequestParam("query") String query) {
        try {
            Map<String,Object> parsed = nlp.parse(query);
            var data = service.filter(
                    (Boolean) parsed.get("is_palindrome"),
                    (Integer) parsed.get("min_length"),
                    (Integer) parsed.get("max_length"),
                    (Integer) parsed.get("word_count"),
                    (String) parsed.get("contains_character")
            );
            Map<String,Object> interpreted = new LinkedHashMap<>();
            interpreted.put("original", parsed.getOrDefault("original", query));
            Map<String,Object> pf = new LinkedHashMap<>();
            if (parsed.containsKey("word_count")) pf.put("word_count", parsed.get("word_count"));
            if (parsed.containsKey("is_palindrome")) pf.put("is_palindrome", parsed.get("is_palindrome"));
            if (parsed.containsKey("min_length")) pf.put("min_length", parsed.get("min_length"));
            if (parsed.containsKey("max_length")) pf.put("max_length", parsed.get("max_length"));
            if (parsed.containsKey("contains_character")) pf.put("contains_character", parsed.get("contains_character"));
            interpreted.put("parsed_filters", pf);

            return new NaturalLanguageResponse(data, data.size(), interpreted);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Unable to parse natural language query");
        }
    }

    @DeleteMapping("/strings/{value}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("value") String value) {
        boolean ok = service.deleteByValue(value);
        if (!ok) throw new NotFoundException("String does not exist in the system");

    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    private static class BadRequestException extends RuntimeException {
        public BadRequestException(String m) { super(m);}
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    private static class ConflictException extends RuntimeException {
        public ConflictException(String m) { super(m);}
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    private static class NotFoundException extends RuntimeException {
        public NotFoundException(String m) { super(m);}
    }

}

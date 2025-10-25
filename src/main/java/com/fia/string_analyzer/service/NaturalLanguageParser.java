package com.fia.string_analyzer.service;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class NaturalLanguageParser {

    public Map<String, Object> parse (String query) {
        if (query == null || query.isBlank()) throw new IllegalArgumentException("empty query");

        String q = query.toLowerCase(Locale.ROOT).trim();
        Map<String, Object> filters = new HashMap<>();
        filters.put("original", query);

        if (q.contains("palindromic") || q.contains("palindrome")) {
            filters.put("is_palindrome", true);
        }

        if (q.contains("single word") || q.contains("one word")) {
            filters.put("word_count", 1);
        }

        Matcher longer = Pattern.compile("longer than (\\d+) characters?").matcher(q);
        if (longer.find()) {
            int n = Integer.parseInt(longer.group(1));
            filters.put("min_length", n + 1);
        }

        Matcher containsLetter = Pattern.compile("containing the letter ([a-z])").matcher(q);
        if (containsLetter.find()) {
            filters.put("contains_character", containsLetter.group(1));
        }

        Matcher containsZ = Pattern.compile("containing the letter z|letter z|contains z| containing z").matcher(q);

        if (q.contains("first vowel")) {
            filters.put("contains_character", "a");

        }

        boolean any = filters.keySet().stream().anyMatch(k ->
                k.equals("is_palindrome") || k.equals("word_count") ||
                k.equals("min_length") || k.equals("max_length") ||
                k.equals("contains_character"));
        if (!any) throw new IllegalArgumentException("unparsable");

        return filters;

    }

    public Optional<String> conflicting(Map<String, Object> f) {
        return Optional.empty();
    }
}

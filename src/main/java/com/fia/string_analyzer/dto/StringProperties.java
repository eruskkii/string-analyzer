package com.fia.string_analyzer.dto;

import java.util.Map;

public record StringProperties(
        int length,
        boolean is_palindrome,
        int unique_characters,
        int word_count,
        String sha256_hash,
        Map<String, Integer> character_frequency_map
) {}

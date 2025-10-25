package com.fia.string_analyzer.util;

import com.fia.string_analyzer.dto.StringProperties;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class Analyser {

    private Analyser() {}

    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Unable to hash value", e);
        }
    }
    public static boolean isPalindromeCaseInsensitive(String s) {
        if (s == null) return false;

        String cleaned = s.toLowerCase(Locale.ROOT);
        int i = 0, j = cleaned.length() - 1;
        while (i < j) {
            if (cleaned.charAt(i++) != cleaned.charAt(j--)) return false;
        }
        return true;
    }

    public static int uniqueChars (String s) {
        if (s == null) return 0;
        return (int) s.chars().distinct().count();
    }

    public static int wordCount (String s) {
        if (s == null || s.trim().isEmpty()) return 0;
        return (int) Arrays.stream(s.trim().split("\\s+")).count();
    }

    public static Map<String, Integer> charFrequency (String s) {
        Map<String, Integer> map = new LinkedHashMap<>();
        if (s == null) return map;
        for (int i = 0; i < s.length(); i++){
            String ch = String.valueOf(s.charAt(i));
            map.merge(ch, 1, Integer::sum);
        }
        return map;
    }

    public static String nowIsoUtc() {
        return Instant.now().toString();
    }

    public static StringProperties computeProps (String value) {
        String hash = sha256(value);
        return new StringProperties(
                value.length(),
                isPalindromeCaseInsensitive(value),
                uniqueChars(value),
                wordCount(value),
                hash,
                charFrequency(value)
        );
    }
}

package com.fia.string_analyzer.service;

import com.fia.string_analyzer.dto.StringProperties;
import com.fia.string_analyzer.dto.StringRecord;
import com.fia.string_analyzer.repo.InMemoryStore;
import com.fia.string_analyzer.util.Analyser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
public class StringService {

    private final InMemoryStore store = new InMemoryStore();

    public StringRecord create(String value) {
        if (value == null) throw new IllegalArgumentException("value must be provided");
        if (store.existsValue(value)) {
            throw new IllegalStateException("already_exists");
        }

        StringProperties props = Analyser.computeProps(value);
        StringRecord rec = new StringRecord(
                props.sha256_hash(),
                value,
                props,
                Analyser.nowIsoUtc()
        );
        store.save(rec);
        return rec;
    }

    public Optional<StringRecord> getByValue(String value) {
        return store.findByValue(value);
    }

    public boolean deleteByValue(String value) {
        return store.deleteByValue(value);
    }

    public List<StringRecord> filter(Boolean isPalindrome,
                                     Integer minLength,
                                     Integer maxLength,
                                     Integer wordCount,
                                     String containsCharacter){
        Predicate<StringRecord> p = r -> true;
        if (isPalindrome != null) {
            p = p.and(r -> r.properties().is_palindrome() == isPalindrome);
        }
        if (minLength != null) {
            p = p.and(r -> r.properties().length() >= minLength);
        }

        if (maxLength != null) {
            p = p.and(r -> r.properties().length() <= maxLength);
        }

        if (wordCount != null) {
            p = p.and(r -> r.properties().word_count() == wordCount);
        }
        if (containsCharacter != null && !containsCharacter.isEmpty()) {
            String ch = containsCharacter;
            p = p.and(r -> r.value().contains(ch));

        }

        return store.all().stream().filter(p).collect(Collectors.toList());
    }
}

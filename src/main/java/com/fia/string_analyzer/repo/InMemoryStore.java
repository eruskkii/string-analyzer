package com.fia.string_analyzer.repo;

import com.fia.string_analyzer.dto.StringRecord;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryStore {

    private final Map<String, StringRecord> byHash = new ConcurrentHashMap<>();
    private final Map<String, StringRecord> byValue = new ConcurrentHashMap<>();

    public Optional<StringRecord> findByValue (String value) {
        return Optional.ofNullable(byValue.get(value));
    }

    public Optional<StringRecord> findByHash (String hash){
        return Optional.ofNullable(byHash.get(hash));
    }

    public void save(StringRecord record) {
        byHash.put(record.id(), record);
        byValue.put(record.value(), record);
    }

    public boolean existsValue(String value) {
        return byValue.containsKey(value);

    }

    public boolean deleteByValue(String value) {
        StringRecord rec = byValue.remove(value);
        if (rec != null) {
            byHash.remove(rec.id());
            return true;
        }
        return false;
    }

    public Collection<StringRecord> all() {
        return byHash.values();
    }
}

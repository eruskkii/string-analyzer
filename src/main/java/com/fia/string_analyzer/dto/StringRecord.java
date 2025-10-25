package com.fia.string_analyzer.dto;

public record StringRecord(
        String id,
        String value,
        StringProperties properties,
        String created_at // ISO 8601 UTC
) {}

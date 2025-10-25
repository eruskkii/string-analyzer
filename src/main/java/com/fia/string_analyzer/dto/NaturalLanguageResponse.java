package com.fia.string_analyzer.dto;

import java.util.List;
import java.util.Map;

public record NaturalLanguageResponse(
        List<StringRecord> data,
        int count,
        Map<String,Object> interpreted_query
) {

}

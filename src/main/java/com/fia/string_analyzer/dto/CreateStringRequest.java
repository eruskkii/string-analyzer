package com.fia.string_analyzer.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateStringRequest(
        @NotBlank(message = "\"value\" is required")
        String value
        ) {

}

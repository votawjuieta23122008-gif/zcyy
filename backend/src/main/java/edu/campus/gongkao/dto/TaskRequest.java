package edu.campus.gongkao.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskRequest(@NotBlank @Size(max=160) String title,
                          @Size(max=40) String subject,
                          @NotBlank String taskDate,
                          @Min(1) @Max(600) Integer estimatedMinutes) { }

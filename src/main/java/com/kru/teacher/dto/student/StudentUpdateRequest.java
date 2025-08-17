package com.kru.teacher.dto.student;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StudentUpdateRequest(
        @NotBlank String fullName,
        @NotNull @Positive Integer numberInClass,
        @NotBlank String classroomAssigned,
        @NotBlank String role,
        @NotBlank String gender,
        @NotNull LocalDate birthDate,
        String note,
        String avatarUrl,
        @NotNull Long updateBy,
        Long isActive // optional: 1 active, 0 inactive
) {}

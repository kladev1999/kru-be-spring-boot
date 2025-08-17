package com.kru.teacher.dto;

public record LessonUpsertReq(
        String dayOfWeek,
        String date,
        String startTime,
        String endTime,
        Long subjectId,
        Long classroomId,
        Long isActive,
        Long create_by,
        String lessonType,
        Boolean isRecurring,
        String notes,
        String academicYear,
        String term
) {}

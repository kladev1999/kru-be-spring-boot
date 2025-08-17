package com.kru.teacher.dto;

public record LessonDto(
        Long id,
        String dayOfWeek,
        String date,
        String startTime,
        String endTime,
        Long subjectId,
        String subjectName,
        Long classroomId,
        String classroomName,
        String lessonType,
        boolean isRecurring,
        String notes,
        String academicYear,
        String term
) {}

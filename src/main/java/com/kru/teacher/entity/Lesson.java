package com.kru.teacher.entity;

import com.kru.teacher.common.BaseAudit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "lessons")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Lesson extends BaseAudit {
    @Id @GeneratedValue
    private Long id;

    @Column(name="teacher_id", nullable=false)
    private Long teacherId;

    @Column(name="subject_id", nullable=false)
    private Long subjectId;

    @Column(name="classroom_id", nullable=false)
    private Long classroomId;

    @Column(name="day_of_week", nullable=false)
    private String dayOfWeek; // Monday..Sunday

    @Column(name="date") // nullable for recurring
    private String date;

    @Column(name="start_time", nullable=false)
    private String startTime;

    @Column(name="end_time", nullable=false)
    private String endTime;

    @Column(name="lesson_type", nullable=false)
    private String lessonType = "Normal";

    @Column(name="is_recurring", nullable=false)
    private Boolean isRecurring = false;

    @Column(name="notes")
    private String notes;

    @Column(name="academic_year", nullable=false)
    private String academicYear;

    @Column(name="term", nullable=false)
    private String term;
}

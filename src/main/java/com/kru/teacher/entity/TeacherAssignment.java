package com.kru.teacher.entity;


import com.kru.teacher.common.BaseAudit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "teacher_assignments",
       uniqueConstraints = @UniqueConstraint(columnNames = {"teacher_id","subject_id","classroom_id","academic_year","term"}))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class TeacherAssignment extends BaseAudit {
    @Id @GeneratedValue
    private Long id;

    @Column(name="teacher_id", nullable=false)
    private Long teacherId;

    @Column(name="subject_id", nullable=false)
    private Long subjectId;

    @Column(name="classroom_id", nullable=false)
    private Long classroomId;

    @Column(name="academic_year", nullable=false)
    private String academicYear;

    @Column(name="term", nullable=false)
    private String term;
}


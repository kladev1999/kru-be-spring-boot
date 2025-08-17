package com.kru.teacher.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kru.teacher.entity.TeacherAssignment;

public interface TeacherAssignmentRepo extends JpaRepository<TeacherAssignment, Long> {
   List<TeacherAssignment> findByTeacherIdAndAcademicYearAndTermAndIsActive(
    Long teacherId, String year, String term, Long isActive);

}

package com.kru.teacher.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kru.teacher.dto.LessonWeeklyRow;
import com.kru.teacher.entity.Lesson;

public interface LessonRepo extends JpaRepository<Lesson, Long> {

    // ───────────────── overlap: TEACHER ─────────────────
    @Query("""
            select l
            from Lesson l
            where l.teacherId = :teacherId
              and l.academicYear = :year
              and l.term = :term
              and l.dayOfWeek = :dayOfWeek
              and (
                     (l.date is null and :date is null)
                     or (l.date is null and :date is not null)
                     or (l.date is not null and :date is null)
                     or (l.date is not null and :date is not null and l.date = :date)
                  )
              and ( :excludeId is null or l.id <> :excludeId )
              and ( l.startTime < :endTime and l.endTime > :startTime )
              and ( l.isActive is null or l.isActive = 1 )
            """)
    List<Lesson> findOverlapForTeacher(
            @Param("teacherId") Long teacherId,
            @Param("year") String academicYear,
            @Param("term") String term,
            @Param("dayOfWeek") String dayOfWeek,
            @Param("date") String date, // null ได้ (สำหรับ recurring)
            @Param("startTime") String startTime,
            @Param("endTime") String endTime,
            @Param("excludeId") Long excludeId);

    // ───────────────── overlap: CLASSROOM ─────────────────
    @Query("""
            select l
            from Lesson l
            where l.classroomId = :classroomId
              and l.academicYear = :year
              and l.term = :term
              and l.dayOfWeek = :dayOfWeek
              and (
                     (l.date is null and :date is null)
                     or (l.date is null and :date is not null)
                     or (l.date is not null and :date is null)
                     or (l.date is not null and :date is not null and l.date = :date)
                  )
              and ( :excludeId is null or l.id <> :excludeId )
              and ( l.startTime < :endTime and l.endTime > :startTime )
              and ( l.isActive is null or l.isActive = 1 )
            """)
    List<Lesson> findOverlapForClassroom(
            @Param("classroomId") Long classroomId,
            @Param("year") String academicYear,
            @Param("term") String term,
            @Param("dayOfWeek") String dayOfWeek,
            @Param("date") String date,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime,
            @Param("excludeId") Long excludeId);

    // ───────────────── weekly view: by TEACHER ─────────────────
    @Query("""
            select l
            from Lesson l
            where l.teacherId = :teacherId
              and l.academicYear = :year
              and l.term = :term
              and (
                   (l.date between :startDate and :endDate)
                   or (l.date is null and l.dayOfWeek in :days)
              )
              and ( l.isActive is null or l.isActive = 1 )
            order by l.dayOfWeek, l.startTime
            """)
    List<Lesson> findWeeklyForTeacher(
            @Param("teacherId") Long teacherId,
            @Param("year") String academicYear,
            @Param("term") String term,
            @Param("days") Collection<String> daysOfWeek, // e.g. ["Monday", ...]
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // ───────────────── weekly view: (ตัวเลือกเสริม) by CLASSROOM ─────────────────
    @Query("""
            select l
            from Lesson l
            where l.classroomId = :classroomId
              and l.academicYear = :year
              and l.term = :term
              and (
                   (l.date between :startDate and :endDate)
                   or (l.date is null and l.dayOfWeek in :days)
              )
              and ( l.isActive is null or l.isActive = 1 )
            order by l.dayOfWeek, l.startTime
            """)
    List<Lesson> findWeeklyForClassroom(
            @Param("classroomId") Long classroomId,
            @Param("year") String academicYear,
            @Param("term") String term,
            @Param("days") Collection<String> daysOfWeek,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // LessonRepo.java
@Query("""
        select new com.kru.teacher.dto.LessonWeeklyRow(
            l.id, l.teacherId, l.subjectId, l.classroomId,
            l.dayOfWeek, l.date, l.startTime, l.endTime,
            l.lessonType, l.isRecurring, l.notes, l.academicYear, l.term,
            s.subjectName, c.classCode
        )
        from com.kru.teacher.entity.Lesson l
          join com.kru.teacher.entity.Subject s on s.id = l.subjectId
          join com.kru.teacher.entity.Classroom c on c.id = l.classroomId
        where l.teacherId = :teacherId
          and l.academicYear = :year
          and l.term = :term
          and (
               (l.date between :startDate and :endDate)
               or (l.isRecurring = true and l.dayOfWeek is not null)
          )
          and (l.isActive is null or l.isActive = 1)
        order by l.dayOfWeek, l.startTime
        """)
    List<LessonWeeklyRow> findWeekly(
            @Param("teacherId") Long teacherId,
            @Param("year") String academicYear,
            @Param("term") String term,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );


}

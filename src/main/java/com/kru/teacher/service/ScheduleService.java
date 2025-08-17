package com.kru.teacher.service;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kru.teacher.dto.LessonDto;
import com.kru.teacher.dto.LessonUpsertReq;
import com.kru.teacher.dto.LessonWeeklyRow;
import com.kru.teacher.entity.Lesson;
import com.kru.teacher.entity.TeacherAssignment;
import com.kru.teacher.repository.LessonRepo;
import com.kru.teacher.repository.TeacherAssignmentRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final LessonRepo lessonRepo;
    private final TeacherAssignmentRepo assignmentRepo;

    private Long currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (Long) authentication.getPrincipal();
    }

    public List<LessonWeeklyRow> getWeekly(String year, String term, String start, String end) {
        Long userId = currentUserId();
        List<LessonWeeklyRow> l = lessonRepo.findWeekly(userId, year, term, start, end);
        // แปลงชื่อวิชา/ห้อง ให้ไปเติมใน Controller จากตาราง subjects/classrooms
        // ถ้าต้องการ
        return l;
    }

    public List<Map<String, Object>> getMySubjects(String year, String term) {
      Long userId = currentUserId();
        List<TeacherAssignment> assigns = assignmentRepo.findByTeacherIdAndAcademicYearAndTermAndIsActive(userId, year, term, 1L);

        return assigns.stream()
                .map(a -> Map.<String, Object>of("subjectId", a.getSubjectId()))
                .distinct()
                .toList();
    }

    public List<Map<String, Object>> getMyClassrooms(String year, String term) {
       Long userId = currentUserId();
        List<TeacherAssignment> assigns = assignmentRepo.findByTeacherIdAndAcademicYearAndTermAndIsActive(userId, year, term, 1L);

        return assigns.stream()
                .map(a -> Map.<String, Object>of("classroomId", a.getClassroomId()))
                .distinct()
                .toList();
    }

    public Lesson create(LessonUpsertReq req) {
        Long userId = currentUserId();
        // ensureAssigned(userId, req);

        // ensureNoOverlap(userId, null, req);

        Lesson l = Lesson.builder()
                .teacherId(userId)
                .subjectId(req.subjectId())
                .classroomId(req.classroomId())
                .dayOfWeek(req.dayOfWeek())
                .date(req.isRecurring() != null && req.isRecurring() ? null : req.date())
                .startTime(req.startTime())
                .endTime(req.endTime())
                .lessonType(Objects.requireNonNullElse(req.lessonType(), "Normal"))
                .isRecurring(Objects.requireNonNullElse(req.isRecurring(), false))
                .notes(req.notes())
                .academicYear(req.academicYear())
                .term(req.term())
                .build();
           l.setCreateBy(userId);
           l.setIsActive(1L);
        l = lessonRepo.save(l);
        return l;
    }

    @Transactional
    public LessonDto update(Long id, LessonUpsertReq req) {
        Long userId = currentUserId();
        Lesson l = lessonRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Lesson not found"));
        if (!l.getTeacherId().equals(userId))
            throw new SecurityException("Forbidden");

        ensureAssigned(userId, req);
        ensureNoOverlap(userId, l.getId(), req);

        l.setSubjectId(req.subjectId());
        l.setClassroomId(req.classroomId());
        l.setDayOfWeek(req.dayOfWeek());
        l.setDate(req.isRecurring() != null && req.isRecurring() ? null : req.date());
        l.setStartTime(req.startTime());
        l.setEndTime(req.endTime());
        l.setLessonType(Objects.requireNonNullElse(req.lessonType(), "Normal"));
        l.setIsRecurring(Objects.requireNonNullElse(req.isRecurring(), false));
        l.setNotes(req.notes());
        l.setAcademicYear(req.academicYear());
        l.setTerm(req.term());
        return toDtoLite(lessonRepo.save(l));
    }

    @Transactional
    public void delete(Long id) {
        var userId = AuthUtils.getCurrentUserId();
        Lesson l = lessonRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Lesson not found"));
        if (!l.getTeacherId().equals(userId))
            throw new SecurityException("Forbidden");
        lessonRepo.delete(l);
    }

    private void ensureAssigned(Long teacherId, LessonUpsertReq req) {
        boolean ok = assignmentRepo
                .findByTeacherIdAndAcademicYearAndTermAndIsActive(teacherId, req.academicYear(), req.term(),1L)
                .stream()
                .anyMatch(a -> a.getSubjectId().equals(req.subjectId())
                        && a.getClassroomId().equals(req.classroomId()));
        if (!ok)
            throw new SecurityException("Not assigned to subject/classroom for this term.");
    }

    private void ensureNoOverlap(Long teacherId, Long excludeId, LessonUpsertReq req) {
        if (req.startTime().compareTo(req.endTime()) >= 0) {
            throw new IllegalArgumentException("startTime must be before endTime");
        }
        var overlapsT = lessonRepo.findOverlapForTeacher(
                teacherId, req.academicYear(), req.term(), req.dayOfWeek(), req.date(),
                req.startTime(), req.endTime(), excludeId);
        if (!overlapsT.isEmpty())
            throw new IllegalStateException("Time conflict with your other lesson.");

        var overlapsC = lessonRepo.findOverlapForClassroom(
                req.classroomId(), req.academicYear(), req.term(), req.dayOfWeek(), req.date(),
                req.startTime(), req.endTime(), excludeId);
        if (!overlapsC.isEmpty())
            throw new IllegalStateException("Time conflict in the classroom.");
    }

    private LessonDto toDtoLite(Lesson l) {
        return new LessonDto(
                l.getId(),
                l.getDayOfWeek(),
                l.getDate(),
                l.getStartTime(),
                l.getEndTime(),
                l.getSubjectId(),
                null, // เติมชื่อใน Controller
                l.getClassroomId(),
                null, // เติมชื่อใน Controller
                l.getLessonType(),
                Boolean.TRUE.equals(l.getIsRecurring()),
                l.getNotes(),
                l.getAcademicYear(),
                l.getTerm());
    }
}

package com.kru.teacher.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kru.teacher.dto.ClassroomDTO;
import com.kru.teacher.entity.Classroom;
import com.kru.teacher.repository.ClassroomRepository;

@Service
@Transactional
public class ClassroomService {

    @Autowired
    private ClassroomRepository classroomRepository;

    private Long currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (Long) authentication.getPrincipal();
    }

    // Create
    public Classroom createClassroom(ClassroomDTO dto) {
        Long userId = currentUserId();

        if (classroomRepository.existsByClassCodeAndClassTypeAndAcademicYearAndCreateBy(
                dto.getClassCode(), dto.getClassType(), dto.getAcademicYear(), userId)) {
            throw new RuntimeException("ชั้นเรียนนี้มีอยู่แล้ว");
        }

        Classroom classroom = new Classroom();
        classroom.setClassCode(dto.getClassCode());
        classroom.setClassType(dto.getClassType());
        classroom.setAcademicYear(dto.getAcademicYear());
        classroom.setCreateBy(userId);
        classroom.setIsActive(1L);

        return classroomRepository.save(classroom);
    }

    // Read (with pagination and filtering) — เฉพาะของ user
    public Page<Classroom> getClassrooms(String keyword, String classType,
                                         String academicYear, Pageable pageable) {
        Long userId = currentUserId();

        if ((keyword != null && !keyword.isBlank()) || classType != null || academicYear != null) {
            String kw = (keyword == null || keyword.isBlank()) ? null : "%" + keyword.toLowerCase() + "%";
            List<Classroom> filtered = classroomRepository.searchClassrooms(
                    userId, keyword, kw, classType, academicYear);
            return convertListToPage(filtered, pageable);
        }

        return classroomRepository.findByCreateBy(userId, pageable);
    }

    // ทั้งหมด (สำหรับ dropdown) — เฉพาะของ user และ active
    public List<Classroom> getClassroomAll() {
        Long userId = currentUserId();
        return classroomRepository.findByCreateByAndIsActive(userId, 1L);
    }

    // Get by ID — เช็คความเป็นเจ้าของ
    public Classroom getClassroomById(Long id) {
        Long userId = currentUserId();
        return classroomRepository.findByIdAndCreateBy(id, userId)
                .orElseThrow(() -> new RuntimeException("ไม่พบชั้นเรียนของคุณ"));
    }

    // Update — อนุญาตเฉพาะเจ้าของ
    public Classroom updateClassroom(Long id, ClassroomDTO dto) {
        Long userId = currentUserId();
        Classroom classroom = getClassroomById(id); // already checks owner

        classroom.setClassCode(dto.getClassCode());
        classroom.setClassType(dto.getClassType());
        classroom.setAcademicYear(dto.getAcademicYear());
        classroom.setUpdateBy(userId);

        return classroomRepository.save(classroom);
    }

    // Delete — เฉพาะเจ้าของ
    public void deleteClassroom(Long id) {
        Long userId = currentUserId();
        if (!classroomRepository.existsByIdAndCreateBy(id, userId)) {
            throw new RuntimeException("ไม่มีสิทธิ์ลบหรือไม่พบชั้นเรียน");
        }
        classroomRepository.deleteById(id);
    }

    private Page<Classroom> convertListToPage(List<Classroom> list, Pageable pageable) {
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());
        List<Classroom> sub = start > end ? List.of() : list.subList(start, end);
        return new PageImpl<>(sub, pageable, list.size());
    }
}

package com.kru.teacher.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.kru.teacher.dto.student.StudentRequest;
import com.kru.teacher.dto.student.StudentUpdateRequest;
import com.kru.teacher.entity.Student;
import com.kru.teacher.repository.StudentRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository repo;

    private Long currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (Long) authentication.getPrincipal();
    }

    public Student create(StudentRequest req) {
        Long userId = currentUserId();
        Student s = Student.builder()
                .fullName(req.fullName())
                .numberInClass(req.numberInClass())
                .classroomAssigned(req.classroomAssigned())
                .role(req.role())
                .gender(req.gender())
                .birthDate(req.birthDate())
                .note(req.note())
                .avatarUrl(req.avatarUrl())
                .build();
        s.setCreateBy(userId);
        s.setIsActive(1L);
        return repo.save(s);
    }

    public Page<Student> search(String q, Integer numberInClass, String classroom,
                                String role, String gender, Pageable pageable) {
        Long userId = currentUserId();
        String pattern = (q == null || q.isBlank()) ? null : "%" + q.toLowerCase() + "%";
        return repo.search(userId, pattern, numberInClass, classroom, role, gender, pageable);
    }

    public Student get(Long id) {
        Long userId = currentUserId();
        return repo.findByIdAndCreateBy(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found"));
    }

    public Student update(Long id, StudentUpdateRequest req) {
        Long userId = currentUserId();
        Student s = get(id); // ตรวจสิทธิ์เจ้าของแล้ว
        s.setFullName(req.fullName());
        s.setNumberInClass(req.numberInClass());
        s.setClassroomAssigned(req.classroomAssigned());
        s.setRole(req.role());
        s.setGender(req.gender());
        s.setBirthDate(req.birthDate());
        s.setNote(req.note());
        s.setAvatarUrl(req.avatarUrl());
        s.setUpdateBy(userId);
        if (req.isActive() != null) s.setIsActive(req.isActive());
        return repo.save(s);
    }

    public void delete(Long id) {
        Long userId = currentUserId();
        repo.deleteById(id);
    }
}

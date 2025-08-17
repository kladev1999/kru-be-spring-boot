package com.kru.teacher.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kru.teacher.dto.SubjectDTO;
import com.kru.teacher.entity.Subject;
import com.kru.teacher.repository.SubjectRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class SubjectService {

    private final SubjectRepository repo;

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // โปรเจกต์ของคุณใช้ principal = userId (Long)
        return (Long) auth.getPrincipal();
    }

    public Subject create(SubjectDTO dto) {
        Long userId = currentUserId();

        if (repo.existsBySubjectCodeAndCreateBy(dto.subjectCode(), userId)) {
            throw new IllegalArgumentException("รหัสวิชานี้ถูกใช้แล้ว");
        }

        Subject s = Subject.builder()
                .subjectCode(dto.subjectCode())
                .subjectName(dto.subjectName())
                .build();
        s.setCreateBy(userId);
        s.setIsActive(1L);

        return repo.save(s);
    }

    public Page<Subject> search(String keyword, Pageable pageable) {
        Long userId = currentUserId();
        String kw = (keyword == null || keyword.isBlank())
                ? null
                : "%" + keyword.trim().toLowerCase(java.util.Locale.ROOT) + "%";
        return repo.searchNative(userId, kw, pageable);
    }

    public Subject get(Long id) {
        Long userId = currentUserId();
        return repo.findByIdAndCreateBy(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("ไม่พบข้อมูลวิชาเรียน"));
    }

    public List<Subject> getAll() {
        Long userId = currentUserId();
        return repo.findAllByCreateByAndIsActive(userId, 1L);
    }

    public Subject update(Long id, SubjectDTO dto) {
        Long userId = currentUserId();
        Subject s = repo.findByIdAndCreateBy(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("ไม่พบข้อมูลวิชาเรียน"));

        // กันชนกรณีเปลี่ยนรหัสเป็นของคนอื่นใช้แล้ว
        if (!s.getSubjectCode().equals(dto.subjectCode())
                && repo.existsBySubjectCodeAndCreateBy(dto.subjectCode(), userId)) {
            throw new IllegalArgumentException("รหัสวิชานี้ถูกใช้แล้ว");
        }

        s.setSubjectCode(dto.subjectCode());
        s.setSubjectName(dto.subjectName());
        s.setUpdateBy(userId);
        return repo.save(s);
    }

    public void delete(Long id) {
        Long userId = currentUserId();
        Subject s = repo.findByIdAndCreateBy(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("ไม่พบข้อมูลวิชาเรียน"));
        repo.delete(s);
    }
}

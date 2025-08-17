package com.kru.teacher.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.kru.teacher.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Query("""
        select s from Student s
        where s.createBy = :userId
          and (:q is null or lower(s.fullName) like :q)
          and (:numberInClass is null or s.numberInClass = :numberInClass)
          and (:classroom is null or s.classroomAssigned = :classroom)
          and (:role is null or s.role = :role)
          and (:gender is null or s.gender = :gender)
          and (s.isActive is null or s.isActive = 1)
    """)
    Page<Student> search(Long userId, String q, Integer numberInClass, String classroom,
                         String role, String gender, Pageable pageable);

    Optional<Student> findByIdAndCreateBy(Long id, Long createBy);

    boolean existsByIdAndCreateBy(Long id, Long createBy);

    long deleteByIdAndCreateBy(Long id, Long createBy);

    boolean existsByClassroomAssignedAndNumberInClass(String classroomAssigned, Integer numberInClass);
}


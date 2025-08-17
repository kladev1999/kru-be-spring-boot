package com.kru.teacher.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kru.teacher.entity.Subject;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    boolean existsBySubjectCodeAndCreateBy(String subjectCode, Long createBy);

    Optional<Subject> findByIdAndCreateBy(Long id, Long createBy);

    List<Subject> findAllByCreateByAndIsActive(Long createBy, Long isActive);

    @Query(value = """
            select s.*
            from subjects s
            where s.create_by = :userId
              and (
                   :kw is null
                   or lower(s.subject_code) like :kw
                   or lower(s.subject_name) like :kw
              )
              and (s.is_active is null or s.is_active = 1)
            """, countQuery = """
            select count(*)
            from subjects s
            where s.create_by = :userId
              and (
                   :kw is null
                   or lower(s.subject_code) like :kw
                   or lower(s.subject_name) like :kw
              )
              and (s.is_active is null or s.is_active = 1)
            """, nativeQuery = true)
    Page<Subject> searchNative(@Param("userId") Long userId,
            @Param("kw") String kw,
            Pageable pageable);

}

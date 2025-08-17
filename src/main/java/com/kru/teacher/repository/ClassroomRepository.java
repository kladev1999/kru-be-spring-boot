package com.kru.teacher.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.kru.teacher.entity.Classroom;

@Repository
public interface ClassroomRepository extends JpaRepository<Classroom, Long> {

    // ป้องกันซ้ำ: ผูกกับเจ้าของข้อมูล
    boolean existsByClassCodeAndClassTypeAndAcademicYearAndCreateBy(
            String classCode, String classType, String academicYear, Long createBy);

    // ดึงเฉพาะของ user
    Page<Classroom> findByCreateBy(Long createBy, org.springframework.data.domain.Pageable pageable);

    List<Classroom> findByCreateByAndIsActive(Long createBy, Long isActive);

    Optional<Classroom> findByIdAndCreateBy(Long id, Long createBy);

    boolean existsByIdAndCreateBy(Long id, Long createBy);

    @Query("""
        select c from Classroom c
        where c.createBy = :userId
          and (:keyword is null or
              lower(c.classCode) like :kw or
              lower(c.classType) like :kw or
              c.academicYear like :kw)
          and (:classType is null or c.classType = :classType)
          and (:academicYear is null or c.academicYear = :academicYear)
    """)
    List<Classroom> searchClassrooms(
            @Param("userId") Long userId,
            @Param("keyword") String keyword,
            @Param("kw") String kw,
            @Param("classType") String classType,
            @Param("academicYear") String academicYear
    );
}

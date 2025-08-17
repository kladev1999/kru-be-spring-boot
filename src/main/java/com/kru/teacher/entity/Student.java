package com.kru.teacher.entity;

import java.time.LocalDate;

import com.kru.teacher.common.BaseAudit;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "students")
public class Student extends BaseAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ชื่อ-นามสกุล */
    @NotBlank
    @Size(max = 255)
    private String fullName;

    @Size(max = 120)
    private String studentCode;

    /** เลขที่ */
    @NotNull
    @Positive
    private Integer numberInClass;

    /** ห้องเรียนที่สังกัด (เช่น "ป.1/1 ปี 2566 ภาค 1") */
    @NotBlank
    private String classroomAssigned;

    /** ตำแหน่ง (หัวหน้าห้อง/รองหัวหน้า/กรรมการ/เลขาฯ/อื่นๆ) */
    @NotBlank
    private String role;

    /** เพศ (ชาย/หญิง/อื่นๆ) */
    @NotBlank
    private String gender;

    private LocalDate birthDate;

    /** หมายเหตุ */
    @Size(max = 2000)
    private String note;

    /** url รูปโปรไฟล์ (ถ้าไม่ได้อัปโหลดเก็บเป็นลิงก์/ไฟล์ภายหลัง) */
    private String avatarUrl;
}

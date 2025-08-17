package com.kru.teacher.entity;

import com.kru.teacher.common.BaseAudit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "subjects",
       uniqueConstraints = {
         // กันซ้ำ “รหัสวิชา” ต่อผู้ใช้ผู้สร้าง
         @UniqueConstraint(name="uk_subject_code_by_owner",
           columnNames = {"subject_code", "createBy"})
       })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Subject extends BaseAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="subject_code", nullable=false, length=100)
    private String subjectCode;

    @Column(name="subject_name", nullable=false, length=255)
    private String subjectName;
}

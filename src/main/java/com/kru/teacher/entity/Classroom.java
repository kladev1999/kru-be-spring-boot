package com.kru.teacher.entity;

import com.kru.teacher.common.BaseAudit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "classrooms")
public class Classroom extends BaseAudit {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "class_code", unique = true, nullable = false)
    private String classCode; 
    
    @Column(name = "class_type", nullable = false)
    private String classType; 
    
    @Column(name = "academic_year", nullable = false)
    private String academicYear;

}
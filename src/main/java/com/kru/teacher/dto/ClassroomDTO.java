package com.kru.teacher.dto;

import lombok.Data;

@Data
public class ClassroomDTO {
    private String classCode;
    private String classType;
    private String academicYear;
    private Long ceateBy;
    private String createdAt;
}
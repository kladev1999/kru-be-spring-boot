package com.kru.teacher.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kru.teacher.dto.ClassroomDTO;
import com.kru.teacher.entity.Classroom;
import com.kru.teacher.service.ClassroomService;


@RestController
@RequestMapping("/api/classrooms")
public class ClassroomController {

    @Autowired
    private ClassroomService classroomService;

    // Create new classroom
    @PostMapping
    public ResponseEntity<Classroom> createClassroom(@RequestBody ClassroomDTO dto) {
        Classroom created = classroomService.createClassroom(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    // Get all classrooms with filtering and pagination
    @GetMapping
    public ResponseEntity<Page<Classroom>> getClassrooms(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String classType,
            @RequestParam(required = false) String academicYear,
            Pageable pageable) {
        Page<Classroom> classrooms = classroomService.getClassrooms(
                keyword, classType, academicYear, pageable);
        return ResponseEntity.ok(classrooms);
    }

   @GetMapping("/getAllClassrooms")
    public ResponseEntity<List<Classroom>> getAllClassrooms() {
        List<Classroom> classrooms = classroomService.getClassroomAll();
        return ResponseEntity.ok(classrooms);
    }

    // Get classroom by ID
    @GetMapping("/{id}")
    public ResponseEntity<Classroom> getClassroom(@PathVariable Long id) {
        Classroom classroom = classroomService.getClassroomById(id);
        return ResponseEntity.ok(classroom);
    }

    // Update classroom
    @PutMapping("/{id}")
    public ResponseEntity<Classroom> updateClassroom(
            @PathVariable Long id,
            @RequestBody ClassroomDTO dto) {
        Classroom updated = classroomService.updateClassroom(id, dto);
        return ResponseEntity.ok(updated);
    }

    // Delete classroom
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClassroom(@PathVariable Long id) {
        classroomService.deleteClassroom(id);
        return ResponseEntity.noContent().build();
    }
}
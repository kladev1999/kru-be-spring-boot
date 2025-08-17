package com.kru.teacher.controller;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.kru.teacher.dto.student.StudentRequest;
import com.kru.teacher.dto.student.StudentUpdateRequest;
import com.kru.teacher.entity.Student;
import com.kru.teacher.imports.ImportResult;
import com.kru.teacher.service.ExcelStudentService;
import com.kru.teacher.service.StudentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@CrossOrigin
public class StudentController {

    private final StudentService service;

    @PostMapping
    public Student create(@Valid @RequestBody StudentRequest req) {
        return service.create(req);
    }

    @GetMapping
    public Page<Student> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer numberInClass,
            @RequestParam(required = false) String classroom,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String gender,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return service.search(q, numberInClass, classroom, role, gender, pageable);
    }

    @GetMapping("/{id}")
    public Student get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @Valid @RequestBody StudentUpdateRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    private final ExcelStudentService excelStudentService;

    @GetMapping("/template")
    public ResponseEntity<ByteArrayResource> downloadTemplate(
            @RequestParam Long classroomId,
            @RequestParam(defaultValue = "40") int count) {
        byte[] bytes = excelStudentService.generateTemplate(classroomId, Math.max(1, Math.min(200, count)));
        ByteArrayResource res = new ByteArrayResource(bytes);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("StudentTemplate_" + classroomId + ".xlsx")
                .build());

        return new ResponseEntity<>(res, headers, HttpStatus.OK);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportResult> importExcel(@RequestPart("file") MultipartFile file) {
        ImportResult result = excelStudentService.importStudents(file);
        if (result.getErrors().isEmpty()) {
            return ResponseEntity.ok(result);
        }
        // มี error → 400 พร้อมรายละเอียด
        return ResponseEntity.badRequest().body(result);
    }
}

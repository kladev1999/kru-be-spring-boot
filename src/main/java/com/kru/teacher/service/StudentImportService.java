package com.kru.teacher.service;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.kru.teacher.entity.Student;
import com.kru.teacher.repository.StudentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentImportService {
    private final StudentRepository studentRepo;

    public int importFromExcel(MultipartFile file) throws Exception {
        try (InputStream in = file.getInputStream();
             Workbook wb = WorkbookFactory.create(in)) {
            Sheet sh = wb.getSheetAt(0);
            if (sh.getPhysicalNumberOfRows() <= 1) return 0; // header only

            List<Student> batch = new ArrayList<>();
            for (int r = 1; r <= sh.getLastRowNum(); r++) {
                Row row = sh.getRow(r);
                if (row == null) continue;

                String classroomId = getString(row, 0);
                String academicYear = getString(row, 1);
                String term = getString(row, 2);
                Integer seatNo = getInt(row, 3);

                String code = getString(row, 4);
                String first = getString(row, 5);
                String last = getString(row, 6);
                String gender = getString(row, 7);
                String dobStr = getString(row, 8);
                String role = getString(row, 9);
                String note = getString(row,10);

                // Skip แถวว่าง ๆ
                if ((first == null || first.isBlank()) && (last == null || last.isBlank())) {
                    continue;
                }

                // validate minimum
                if (classroomId == null || academicYear == null || term == null || seatNo == null
                        || first == null || last == null || gender == null || dobStr == null) {
                    throw new IllegalArgumentException("ข้อมูลไม่ครบที่แถว " + (r+1));
                }

                LocalDate dob = LocalDate.parse(dobStr); // yyyy-MM-dd

                Student s = new Student();
                s.setClassroomAssigned(classroomId);
                s.setNumberInClass(seatNo);
                s.setStudentCode(code);
                s.setFullName(first);
                s.setGender(gender);
                s.setBirthDate(dob);
                s.setRole(role);
                s.setNote(note);
                s.setIsActive(1L);

                batch.add(s);
            }

            if (!batch.isEmpty()) studentRepo.saveAll(batch);
            return batch.size();
        }
    }

    private String getString(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) return null;
        cell.setCellType(CellType.STRING);
        String v = cell.getStringCellValue();
        return v != null ? v.trim() : null;
    }

    private Integer getInt(Row row, int col) {
        String s = getString(row, col);
        if (s == null || s.isBlank()) return null;
        return Integer.parseInt(s);
    }

    private Long getLong(Row row, int col) {
        String s = getString(row, col);
        if (s == null || s.isBlank()) return null;
        return Long.parseLong(s);
    }
}

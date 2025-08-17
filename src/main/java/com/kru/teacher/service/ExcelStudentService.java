package com.kru.teacher.service;

import static com.kru.teacher.imports.StudentImportTypes.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.kru.teacher.entity.Classroom;
import com.kru.teacher.entity.Student;
import com.kru.teacher.imports.ImportErrorItem;
import com.kru.teacher.imports.ImportResult;
import com.kru.teacher.repository.ClassroomRepository;
import com.kru.teacher.repository.StudentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExcelStudentService {

    private final ClassroomRepository classroomRepo;
    private final StudentRepository studentRepo;

    public byte[] generateTemplate(Long classroomId, int count) {
        Classroom c = classroomRepo.findById(classroomId)
                .orElseThrow(() -> new IllegalArgumentException("ไม่พบห้องเรียน id=" + classroomId));

        String assigned = toAssigned(c); // "ป.1/1 ปี 2566 ภาค 1"

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("เทมเพลตนำเข้านักเรียน");

            // Header style
            XSSFCellStyle headerStyle = wb.createCellStyle();
            XSSFFont headerFont = wb.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);

            // Date style
            XSSFCellStyle dateStyle = wb.createCellStyle();
            CreationHelper ch = wb.getCreationHelper();
            dateStyle.setDataFormat(ch.createDataFormat().getFormat("yyyy-mm-dd"));

            // Header row
            XSSFRow row0 = sheet.createRow(0);
            for (int i = 0; i < HEADER.size(); i++) {
                XSSFCell cell = row0.createCell(i);
                cell.setCellValue(HEADER.get(i));
                cell.setCellStyle(headerStyle);
                sheet.autoSizeColumn(i);
            }

            // Data validation: Role & Gender dropdown
            DataValidationHelper dvHelper = sheet.getDataValidationHelper();

            // Role dropdown in column index of COL_ROLE
            int colRole = HEADER.indexOf(COL_ROLE);
            String[] roles = ALLOWED_ROLES.toArray(new String[0]);
            setDropdown(sheet, dvHelper, colRole, roles, 1, count);

            // Gender dropdown
            int colGender = HEADER.indexOf(COL_GENDER);
            String[] genders = ALLOWED_GENDERS.toArray(new String[0]);
            setDropdown(sheet, dvHelper, colGender, genders, 1, count);

            // Prefill rows
            for (int r = 1; r <= count; r++) {
                XSSFRow row = sheet.createRow(r);
                // classroom_id
                row.createCell(HEADER.indexOf(COL_CLASSROOM_ID)).setCellValue(c.getId());
                // classroom name (readonly for humans)
                XSSFCell nameCell = row.createCell(HEADER.indexOf(COL_CLASSROOM_NAME));
                nameCell.setCellValue(assigned);

                // date column style
                XSSFCell dCell = row.createCell(HEADER.indexOf(COL_BIRTHDATE));
                dCell.setCellStyle(dateStyle);
            }

            // Freeze header
            sheet.createFreezePane(0, 1);

            // Autosize (again after filled)
            for (int i = 0; i < HEADER.size(); i++) sheet.autoSizeColumn(i);

            try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                wb.write(bos);
                return bos.toByteArray();
            }
        } catch (IOException e) {
            throw new RuntimeException("สร้างเทมเพลตล้มเหลว", e);
        }
    }

    private static void setDropdown(Sheet sheet, DataValidationHelper helper, int colIdx, String[] list, int startRow, int count) {
        if (colIdx < 0) return;
        CellRangeAddressList addr = new CellRangeAddressList(startRow, startRow + count - 1, colIdx, colIdx);
        DataValidationConstraint constraint = helper.createExplicitListConstraint(list);
        DataValidation validation = helper.createValidation(constraint, addr);
        validation.setShowErrorBox(true);
        sheet.addValidationData(validation);
    }

    private String toAssigned(Classroom c) {
        // รูปแบบเดียวกับฝั่ง FE: "classCode ปี academicYear ภาค <termNo>"
        String termNo = c.getClassType() != null && c.getClassType().contains("ที่")
                ? c.getClassType().substring(c.getClassType().indexOf("ที่") + 1).trim()
                : c.getClassType();
        return c.getClassCode() + " ปี " + c.getAcademicYear() + " ภาค " + termNo;
    }

    public ImportResult importStudents(MultipartFile file) {
        if (file == null || file.isEmpty())
            throw new IllegalArgumentException("ไฟล์ว่าง");

        if (!file.getOriginalFilename().toLowerCase().endsWith(".xlsx"))
            throw new IllegalArgumentException("รองรับเฉพาะไฟล์ .xlsx");

        ImportResult result = new ImportResult();

        try (XSSFWorkbook wb = new XSSFWorkbook(file.getInputStream())) {
            XSSFSheet sheet = wb.getSheetAt(0);
            if (sheet == null) throw new IllegalArgumentException("ไม่พบชีตข้อมูล");

            // Validate header
            Map<String, Integer> colIndex = readAndValidateHeader(sheet.getRow(0), result);
            if (!result.getErrors().isEmpty()) {
                result.setFailed(result.getErrors().size());
                return result;
            }

            List<Student> toInsert = new ArrayList<>();
            Set<String> dupInFileKey = new HashSet<>(); // key = classroomAssigned + "#" + numberInClass

            int last = sheet.getLastRowNum();
            result.setTotalRows(Math.max(0, last)); // ไม่รวม header

            for (int r = 1; r <= last; r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                // อ่านค่า
                String classroomIdStr = getString(row.getCell(colIndex.get(COL_CLASSROOM_ID)));
                String fullName = getString(row.getCell(colIndex.get(COL_FULLNAME)));
                String studentCode = getString(row.getCell(colIndex.get(COL_STUDENT_CODE)));
                String numberInClassStr = getString(row.getCell(colIndex.get(COL_NUMBER_IN_CLASS)));
                String role = getString(row.getCell(colIndex.get(COL_ROLE)));
                String gender = getString(row.getCell(colIndex.get(COL_GENDER)));
                String birthDateStr = getString(row.getCell(colIndex.get(COL_BIRTHDATE)));
                String note = getString(row.getCell(colIndex.get(COL_NOTE)));

                boolean rowHasError = false;

                // required: classroomId, fullName, numberInClass, role, gender
                Long classroomId = null;
                if (classroomIdStr == null || classroomIdStr.isBlank()) {
                    addErr(result, r+1, COL_CLASSROOM_ID, "จำเป็นต้องมี");
                    rowHasError = true;
                } else {
                    try {
                        classroomId = Long.parseLong(classroomIdStr.trim());
                        if (!classroomRepo.existsById(classroomId)) {
                            addErr(result, r+1, COL_CLASSROOM_ID, "ไม่พบในระบบ");
                            rowHasError = true;
                        }
                    } catch (NumberFormatException ex) {
                        addErr(result, r+1, COL_CLASSROOM_ID, "ต้องเป็นตัวเลข");
                        rowHasError = true;
                    }
                }

                if (fullName == null || fullName.isBlank()) {
                    addErr(result, r+1, COL_FULLNAME, "จำเป็นต้องมี");
                    rowHasError = true;
                }

                Integer numberInClass = null;
                if (numberInClassStr == null || numberInClassStr.isBlank()) {
                    addErr(result, r+1, COL_NUMBER_IN_CLASS, "จำเป็นต้องมี");
                    rowHasError = true;
                } else {
                    try {
                        numberInClass = Integer.parseInt(numberInClassStr.trim());
                        if (numberInClass <= 0) {
                            addErr(result, r+1, COL_NUMBER_IN_CLASS, "ต้องมากกว่า 0");
                            rowHasError = true;
                        }
                    } catch (NumberFormatException ex) {
                        addErr(result, r+1, COL_NUMBER_IN_CLASS, "ต้องเป็นตัวเลข");
                        rowHasError = true;
                    }
                }

                if (role == null || role.isBlank() || !ALLOWED_ROLES.contains(role)) {
                    addErr(result, r+1, COL_ROLE, "ต้องเป็นหนึ่งใน " + ALLOWED_ROLES);
                    rowHasError = true;
                }

                if (gender == null || gender.isBlank() || !ALLOWED_GENDERS.contains(gender)) {
                    addErr(result, r+1, COL_GENDER, "ต้องเป็นหนึ่งใน " + ALLOWED_GENDERS);
                    rowHasError = true;
                }

                LocalDate birthDate = null;
                if (birthDateStr != null && !birthDateStr.isBlank()) {
                    try {
                        // อนุญาตทั้ง cell date และ text yyyy-MM-dd
                        birthDate = parseDateCell(row.getCell(colIndex.get(COL_BIRTHDATE)));
                    } catch (DateTimeParseException | IllegalArgumentException ex) {
                        addErr(result, r+1, COL_BIRTHDATE, "รูปแบบต้องเป็น yyyy-MM-dd");
                        rowHasError = true;
                    }
                }

                if (rowHasError) continue;

                // สร้าง classroomAssigned
                Classroom c = classroomRepo.findById(classroomId).orElseThrow();
                String assigned = toAssigned(c);

                // duplicate ในไฟล์
                String k = assigned + "#" + numberInClass;
                if (!dupInFileKey.add(k)) {
                    addErr(result, r+1, COL_NUMBER_IN_CLASS, "ซ้ำกับแถวอื่นในไฟล์เดียวกัน (ห้องเดียวกันต้องไม่ซ้ำเลขที่)");
                    continue;
                }

                // duplicate ใน DB
                if (studentRepo.existsByClassroomAssignedAndNumberInClass(assigned, numberInClass)) {
                    addErr(result, r+1, COL_NUMBER_IN_CLASS, "ซ้ำกับข้อมูลในระบบ (ห้องเดียวกันต้องไม่ซ้ำเลขที่)");
                    continue;
                }

                // map เป็น Student entity
                Student s = new Student();
                s.setFullName(fullName.trim());
                s.setStudentCode((studentCode == null || studentCode.isBlank()) ? null : studentCode.trim());
                s.setNumberInClass(numberInClass);
                s.setClassroomAssigned(assigned);
                s.setRole(role);
                s.setGender(gender);
                s.setBirthDate(birthDate);
                s.setNote((note == null || note.isBlank()) ? null : note.trim());
                // createBy/updateBy/isActive ให้ระบบ Auditing จัดการ หรือ set ตามที่คุณใช้

                toInsert.add(s);
            }

            if (!result.getErrors().isEmpty()) {
                result.setFailed(result.getErrors().size());
                return result; // ไม่ insert ถ้ามี error
            }

            studentRepo.saveAll(toInsert);
            result.setSuccess(toInsert.size());
            return result;

        } catch (IOException e) {
            throw new RuntimeException("อ่านไฟล์ล้มเหลว", e);
        }
    }

    private Map<String, Integer> readAndValidateHeader(Row headerRow, ImportResult result) {
        Map<String, Integer> map = new HashMap<>();
        if (headerRow == null) {
            result.getErrors().add(new ImportErrorItem(1, "HEADER", "ไม่พบแถวหัวตาราง"));
            return map;
        }
        for (int i = 0; i < HEADER.size(); i++) {
            Cell cell = headerRow.getCell(i);
            String v = getString(cell);
            if (!Objects.equals(v, HEADER.get(i))) {
                result.getErrors().add(new ImportErrorItem(1, String.valueOf((char)('A'+i)),
                        "หัวคอลัมน์คาดว่า \"" + HEADER.get(i) + "\" แต่พบ \"" + (v==null?"":v) + "\""));
            } else {
                map.put(v, i);
            }
        }
        return map;
    }

    private static String getString(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    // ให้ไป parse ใน parseDateCell
                    yield null;
                } else {
                    double d = cell.getNumericCellValue();
                    // ตัด .0 ออก
                    if (d == Math.rint(d)) yield String.valueOf((long)d);
                    yield String.valueOf(d);
                }
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> null;
        };
    }

    private static LocalDate parseDateCell(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate();
        }
        if (cell.getCellType() == CellType.STRING) {
            return LocalDate.parse(cell.getStringCellValue().trim()); // yyyy-MM-dd
        }
        throw new IllegalArgumentException("invalid date cell");
    }

    private static void addErr(ImportResult result, int row, String col, String msg) {
        result.getErrors().add(new ImportErrorItem(row, col, msg));
    }
}

package com.kru.teacher.imports;

import java.util.List;
import java.util.Set;

public final class StudentImportTypes {
    private StudentImportTypes() {}

    // ชื่อคอลัมน์ภาษาไทยใน Template (เรียงตามจริง)
    public static final String COL_CLASSROOM_ID   = "รหัสห้องเรียน";
    public static final String COL_CLASSROOM_NAME = "ห้องเรียนที่สังกัด (อ่านอย่างเดียว)";
    public static final String COL_FULLNAME       = "ชื่อ-นามสกุล";
    public static final String COL_STUDENT_CODE   = "รหัสนักเรียน";
    public static final String COL_NUMBER_IN_CLASS= "เลขที่";
    public static final String COL_ROLE           = "ตำแหน่ง";
    public static final String COL_GENDER         = "เพศ";
    public static final String COL_BIRTHDATE      = "วันเกิด (yyyy-MM-dd)";
    public static final String COL_NOTE           = "หมายเหตุ";

    public static final List<String> HEADER = List.of(
            COL_CLASSROOM_ID, COL_CLASSROOM_NAME, COL_FULLNAME, COL_STUDENT_CODE,
            COL_NUMBER_IN_CLASS, COL_ROLE, COL_GENDER, COL_BIRTHDATE, COL_NOTE
    );

    public static final Set<String> ALLOWED_ROLES = Set.of("หัวหน้าห้อง", "รองหัวหน้า", "เหรัญญิก", "เลขานุการ", "กรรมการ", "อื่นๆ");
    public static final Set<String> ALLOWED_GENDERS = Set.of("ชาย", "หญิง", "อื่นๆ");
}

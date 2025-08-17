package com.kru.teacher.dto;

public class LessonWeeklyRow {
    public LessonWeeklyRow(
            Long id,
            Long teacherId,
            Long subjectId,
            Long classroomId,
            String dayOfWeek,
            String date,
            String startTime,
            String endTime,
            String lessonType,
            Boolean isRecurring,
            String notes,
            String academicYear,
            String term,
            String subjectName,
            String classCode
    ) {
        this.id = id;
        this.teacherId = teacherId;
        this.subjectId = subjectId;
        this.classroomId = classroomId;
        this.dayOfWeek = dayOfWeek;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.lessonType = lessonType;
        this.isRecurring = isRecurring;
        this.notes = notes;
        this.academicYear = academicYear;
        this.term = term;
        this.subjectName = subjectName;
        this.classCode = classCode;
    }

    private Long id;
    private Long teacherId;
    private Long subjectId;
    private Long classroomId;
    private String dayOfWeek;
    private String date;
    private String startTime;
    private String endTime;
    private String lessonType;
    private Boolean isRecurring;
    private String notes;
    private String academicYear;
    private String term;

    // from joins
    private String subjectName;
    private String classCode;

    // getters (optional: lombok @Getter ก็ได้ถ้าคุณใช้ lombok ที่ DTO นี้)
    public Long getId() { return id; }
    public Long getTeacherId() { return teacherId; }
    public Long getSubjectId() { return subjectId; }
    public Long getClassroomId() { return classroomId; }
    public String getDayOfWeek() { return dayOfWeek; }
    public String getDate() { return date; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getLessonType() { return lessonType; }
    public Boolean getIsRecurring() { return isRecurring; }
    public String getNotes() { return notes; }
    public String getAcademicYear() { return academicYear; }
    public String getTerm() { return term; }
    public String getSubjectName() { return subjectName; }
    public String getClassCode() { return classCode; }
}

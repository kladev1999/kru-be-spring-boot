package com.kru.teacher.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kru.teacher.dto.LessonDto;
import com.kru.teacher.dto.LessonUpsertReq;
import com.kru.teacher.dto.LessonWeeklyRow;
import com.kru.teacher.entity.Lesson;
import com.kru.teacher.service.ScheduleService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/schedule")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @GetMapping("/subjects/my")
    public List<Map<String, Object>> mySubjects(@RequestParam String year, @RequestParam String term) {
        return scheduleService.getMySubjects(year, term);
    }

    @GetMapping("/lessons")
    public List<LessonWeeklyRow> weeklyLessons(
            @RequestParam String year,
            @RequestParam String term,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return scheduleService.getWeekly(year, term, startDate, endDate);
    }

    @GetMapping("classrooms/my")
    public List<Map<String, Object>> myClassrooms(@RequestParam String year, @RequestParam String term) {
        return scheduleService.getMyClassrooms(year, term);
    }

    @PostMapping("/lessons")
    public Lesson create(@RequestBody LessonUpsertReq req) {
        return scheduleService.create(req);
    }

    @PutMapping("/lessons/{id}")
    public LessonDto update(@PathVariable Long id, @RequestBody LessonUpsertReq req) {
        return scheduleService.update(id, req);
    }

    @DeleteMapping("/lessons/{id}")
    public void delete(@PathVariable Long id) {
        scheduleService.delete(id);
    }
}

package com.educash.controller;

import com.educash.model.Lesson;
import com.educash.service.LessonService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses/{courseId}/lessons")
public class LessonController {
    private final LessonService service;
    public LessonController(LessonService service) { this.service = service; }

    @GetMapping
    public List<Lesson> list(@PathVariable Long courseId) { return service.findByCourse(courseId); }

    @PostMapping
    public Lesson create(@PathVariable Long courseId, @RequestBody Lesson l) { return service.save(courseId, l); }
}

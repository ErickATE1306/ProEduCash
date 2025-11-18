package com.educash.controller;

import com.educash.model.Course;
import com.educash.service.CourseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService service;
    public CourseController(CourseService service) { this.service = service; }

    @GetMapping
    public List<Course> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public Course get(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    public Course create(@RequestBody Course c) { return service.save(c); }

    @PutMapping("/{id}")
    public Course update(@PathVariable Long id, @RequestBody Course c) { return service.update(id, c); }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { service.delete(id); }
}

package com.educash.controller;

import com.educash.model.Enrollment;
import com.educash.service.EnrollmentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {
    private final EnrollmentService service;
    public EnrollmentController(EnrollmentService service) { this.service = service; }

    @PostMapping("/enroll")
    public Enrollment enroll(@RequestParam Long userId, @RequestParam Long courseId) {
        return service.enroll(userId, courseId);
    }

    @GetMapping
    public List<Enrollment> all() { return service.findAll(); }
}

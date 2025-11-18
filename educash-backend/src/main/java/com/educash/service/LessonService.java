package com.educash.service;

import com.educash.model.Lesson;
import com.educash.model.Course;
import com.educash.repository.LessonRepository;
import com.educash.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LessonService {
    private final LessonRepository repo;
    private final CourseRepository courseRepo;

    public LessonService(LessonRepository repo, CourseRepository courseRepo) { this.repo = repo; this.courseRepo = courseRepo; }

    public List<Lesson> findByCourse(Long courseId) {
        Course c = courseRepo.findById(courseId).orElseThrow(() -> new RuntimeException("Course not found"));
        return c.getLessons();
    }

    public Lesson save(Long courseId, Lesson l) {
        Course c = courseRepo.findById(courseId).orElseThrow(() -> new RuntimeException("Course not found"));
        l.setCourse(c);
        return repo.save(l);
    }
}

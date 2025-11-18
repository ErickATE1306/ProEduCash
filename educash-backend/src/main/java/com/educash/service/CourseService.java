package com.educash.service;

import com.educash.model.Course;
import com.educash.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository repo;

    public CourseService(CourseRepository repo) {
        this.repo = repo;
    }

    public List<Course> findAll() { return repo.findAll(); }

    public Course findById(Long id) { return repo.findById(id).orElseThrow(() -> new RuntimeException("Course not found")); }

    public Course save(Course c) { return repo.save(c); }

    public Course update(Long id, Course c) {
        Course existing = findById(id);
        existing.setTitle(c.getTitle());
        existing.setDescription(c.getDescription());
        existing.setPrice(c.getPrice());
        return repo.save(existing);
    }

    public void delete(Long id) { repo.deleteById(id); }
}

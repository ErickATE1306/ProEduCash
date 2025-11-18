package com.educash.service;

import com.educash.model.Enrollment;
import com.educash.model.UserAccount;
import com.educash.model.Course;
import com.educash.repository.EnrollmentRepository;
import com.educash.repository.UserRepository;
import com.educash.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnrollmentService {
    private final EnrollmentRepository repo;
    private final UserRepository userRepo;
    private final CourseRepository courseRepo;

    public EnrollmentService(EnrollmentRepository repo, UserRepository userRepo, CourseRepository courseRepo) {
        this.repo = repo; this.userRepo = userRepo; this.courseRepo = courseRepo;
    }

    public Enrollment enroll(Long userId, Long courseId) {
        UserAccount u = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Course c = courseRepo.findById(courseId).orElseThrow(() -> new RuntimeException("Course not found"));
        Enrollment e = new Enrollment();
        e.setStudent(u);
        e.setCourse(c);
        e.setStatus("ACTIVE");
        return repo.save(e);
    }

    public List<Enrollment> findAll() { return repo.findAll(); }
}

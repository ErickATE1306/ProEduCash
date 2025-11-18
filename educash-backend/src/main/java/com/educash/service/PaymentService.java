package com.educash.service;

import com.educash.model.Payment;
import com.educash.model.UserAccount;
import com.educash.model.Course;
import com.educash.repository.PaymentRepository;
import com.educash.repository.UserRepository;
import com.educash.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository repo;
    private final UserRepository userRepo;
    private final CourseRepository courseRepo;

    public PaymentService(PaymentRepository repo, UserRepository userRepo, CourseRepository courseRepo) {
        this.repo = repo; this.userRepo = userRepo; this.courseRepo = courseRepo;
    }

    public Payment pay(Long userId, Long courseId, Payment p) {
        UserAccount u = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Course c = courseRepo.findById(courseId).orElseThrow(() -> new RuntimeException("Course not found"));
        p.setStudent(u);
        p.setCourse(c);
        return repo.save(p);
    }

    public List<Payment> findAll() { return repo.findAll(); }
}

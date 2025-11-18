package com.educash.controller;

import com.educash.model.Payment;
import com.educash.service.PaymentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService service;
    public PaymentController(PaymentService service) { this.service = service; }

    @PostMapping
    public Payment pay(@RequestParam Long userId, @RequestParam Long courseId, @RequestBody Payment p) {
        return service.pay(userId, courseId, p);
    }

    @GetMapping
    public List<Payment> all() { return service.findAll(); }
}

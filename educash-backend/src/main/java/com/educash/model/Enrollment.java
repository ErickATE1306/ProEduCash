package com.educash.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private UserAccount student;

    @ManyToOne
    private Course course;

    private Instant enrolledAt = Instant.now();
    private String status; // e.g. ACTIVE, CANCELLED, COMPLETED
}

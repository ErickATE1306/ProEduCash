package com.educash.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private UserAccount student;

    @ManyToOne
    private Course course;

    private BigDecimal  amount;
    private Instant paidAt = Instant.now();
    private String method; // e.g. CARD, TRANSFER
}

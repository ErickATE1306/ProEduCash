package com.educash.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "user_account")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    private String fullName;

    private String password;

    private Instant createdAt = Instant.now();

    // === PREFERENCIAS / SETTINGS ===

    // notificaciones
    private Boolean notifTransactions = true;
    private Boolean notifBudgetAlerts = true;
    private Boolean notifSavingsGoals = true;
    private Boolean notifAiTips = false;
    private Boolean notifEmail = true;

    // apariencia
    private String theme = "dark";   // "dark" | "light"
    private Boolean animations = true;
    private String language = "es";  // "es" | "en"
}

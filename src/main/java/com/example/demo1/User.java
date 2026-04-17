package com.example.demo1;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "User Entity Model")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Unique user identifier", example = "1")
    private Long id;

    @NotBlank(message = "Name is required")
    @Column(nullable = false)
    @Schema(description = "User's full name", example = "Ramu Bedadam")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Column(nullable = false, unique = true)
    @Schema(description = "User's email address", example = "ramu@example.com")
    private String email;

    @NotBlank(message = "Phone is required")
    @Column(nullable = false)
    @Schema(description = "User's phone number", example = "9876543210")
    private String phone;

    @Column(name = "created_at", nullable = false)
    @Schema(description = "User creation timestamp", example = "2026-04-17T19:30:00")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @Schema(description = "User last update timestamp", example = "2026-04-17T19:35:00")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
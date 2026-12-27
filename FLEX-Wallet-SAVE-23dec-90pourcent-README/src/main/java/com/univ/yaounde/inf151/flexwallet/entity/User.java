package com.univ.yaounde.inf151.flexwallet.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    // emailOrUsername supprimé - on authentifie via username uniquement

    @JsonIgnore
    private String passwordHashOrDemoPin;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private String pin;

    private String status;

    @Column(nullable = false)
    private String username;

    public User() {}

    public User(String fullName, String email, String passwordHashOrDemoPin) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHashOrDemoPin = passwordHashOrDemoPin;
        this.createdAt = LocalDateTime.now();
        this.status = "ACTIVE";
    }

    public User(String fullName, String email, String pin, String username) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHashOrDemoPin = pin;
        this.username = username;
        this.createdAt = LocalDateTime.now();
        this.status = "ACTIVE";
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHashOrDemoPin() { return passwordHashOrDemoPin; }
    public void setPasswordHashOrDemoPin(String passwordHashOrDemoPin) { this.passwordHashOrDemoPin = passwordHashOrDemoPin; }

    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
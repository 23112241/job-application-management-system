package com.jobportal.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name="users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false,length=100)
    private String name;

    @Column(nullable = false,unique = true, length=150)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false,length=30)
    private String role="JOB_SEEKER";

    @Column(name="created_at",nullable = false)
    private LocalDateTime createdAt;

    public User() {}
    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }
    @PrePersist
    public void oncreate() {
        this.createdAt = LocalDateTime.now();
    }
    public long getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getEmail() {
        return email;
    }
    public String getPassword() {
        return password;
    }
    public String getRole() {
        return role;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

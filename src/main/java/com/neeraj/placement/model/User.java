package com.neeraj.placement.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "users") @Getter @Setter
public class User {
    public enum Role { STUDENT, OFFICER }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String email;
    @JsonIgnore
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    private Role role;
    private String branch;
    private double cgpa;
    private int backlogs;
}

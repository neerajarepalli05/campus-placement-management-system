package com.neeraj.placement.model;

import jakarta.persistence.*;
import lombok.*;

@Entity @Getter @Setter
public class Drive {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String company;
    private String jobRole;
    private double minCgpa;
    private int maxBacklogs;
    private String branches; // comma separated: CSE,ECE
}

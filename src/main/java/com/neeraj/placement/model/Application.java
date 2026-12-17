package com.neeraj.placement.model;

import jakarta.persistence.*;
import lombok.*;

@Entity @Getter @Setter
@Table(name = "applications",
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "drive_id"}))
public class Application {
    public enum Status { APPLIED, SHORTLISTED, INTERVIEW, SELECTED, REJECTED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private User student;
    @ManyToOne(optional = false)
    private Drive drive;
    @ManyToOne
    private InterviewSlot slot;
    @Enumerated(EnumType.STRING)
    private Status status = Status.APPLIED;
    @Version
    private Long version;
}

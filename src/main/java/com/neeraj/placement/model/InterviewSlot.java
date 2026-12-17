package com.neeraj.placement.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Getter @Setter
public class InterviewSlot {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Drive drive;
    private LocalDateTime startsAt;
    private int capacity;
    private int booked;
    @Version
    private Long version; // optimistic lock
}

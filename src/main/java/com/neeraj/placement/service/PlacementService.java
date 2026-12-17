package com.neeraj.placement.service;

import com.neeraj.placement.model.*;
import com.neeraj.placement.model.Application.Status;
import com.neeraj.placement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service @RequiredArgsConstructor
public class PlacementService {
    private final UserRepository users;
    private final DriveRepository drives;
    private final SlotRepository slots;
    private final ApplicationRepository applications;

    public List<Drive> listDrives() { return drives.findAll(); }

    public Drive createDrive(Drive d) { return drives.save(d); }

    public List<InterviewSlot> listSlots(Long driveId) { return slots.findByDriveId(driveId); }

    public InterviewSlot createSlot(Long driveId, LocalDateTime startsAt, int capacity) {
        InterviewSlot s = new InterviewSlot();
        s.setDrive(drives.findById(driveId).orElseThrow(() -> notFound("Drive")));
        s.setStartsAt(startsAt);
        s.setCapacity(capacity);
        return slots.save(s);
    }

    public List<Application> forDrive(Long driveId) { return applications.findByDriveId(driveId); }

    public List<Application> mine(String email) { return applications.findByStudentEmail(email); }

    @Transactional
    public Application apply(String email, Long driveId) {
        User student = users.findByEmail(email).orElseThrow(() -> notFound("User"));
        Drive drive = drives.findById(driveId).orElseThrow(() -> notFound("Drive"));

        boolean branchOk = Arrays.stream(drive.getBranches().split(","))
                .anyMatch(b -> b.trim().equalsIgnoreCase(student.getBranch()));
        if (!branchOk || student.getCgpa() < drive.getMinCgpa()
                || student.getBacklogs() > drive.getMaxBacklogs())
            throw bad("You are not eligible for this drive");
        if (applications.existsByStudentIdAndDriveId(student.getId(), driveId))
            throw bad("Already applied");

        Application app = new Application();
        app.setStudent(student);
        app.setDrive(drive);
        return applications.save(app);
    }

    @Transactional
    public Application book(String email, Long applicationId, Long slotId) {
        Application app = applications.findById(applicationId).orElseThrow(() -> notFound("Application"));
        if (!app.getStudent().getEmail().equals(email)) throw notFound("Application");
        InterviewSlot slot = slots.findById(slotId).orElseThrow(() -> notFound("Slot"));

        if (app.getStatus() != Status.SHORTLISTED) throw bad("Only shortlisted students can book");
        if (!slot.getDrive().getId().equals(app.getDrive().getId())) throw bad("Slot is for another drive");
        if (slot.getBooked() >= slot.getCapacity()) throw bad("Slot is full");

        slot.setBooked(slot.getBooked() + 1); // @Version rejects a concurrent stale update
        app.setSlot(slot);
        app.setStatus(Status.INTERVIEW);
        return app;
    }

    @Transactional
    public Application changeStatus(Long applicationId, Status next) {
        Application app = applications.findById(applicationId).orElseThrow(() -> notFound("Application"));
        boolean allowed = switch (app.getStatus()) {
            case APPLIED -> next == Status.SHORTLISTED || next == Status.REJECTED;
            case SHORTLISTED -> next == Status.REJECTED;
            case INTERVIEW -> next == Status.SELECTED || next == Status.REJECTED;
            default -> false;
        };
        if (!allowed) throw bad("Invalid status change");
        app.setStatus(next);
        return app;
    }

    private ResponseStatusException bad(String msg) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
    }

    private ResponseStatusException notFound(String what) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " not found");
    }
}

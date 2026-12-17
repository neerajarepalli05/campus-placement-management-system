package com.neeraj.placement.controller;

import com.neeraj.placement.model.*;
import com.neeraj.placement.service.PlacementService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class PlacementController {
    private final PlacementService service;

    record NewDrive(@NotBlank String company, @NotBlank String jobRole,
                    @DecimalMin("0") @DecimalMax("10") double minCgpa,
                    @Min(0) int maxBacklogs, @NotBlank String branches) {}
    record NewSlot(@NotNull @Future LocalDateTime startsAt, @Min(1) int capacity) {}

    @GetMapping("/drives")
    List<Drive> drives() { return service.listDrives(); }

    @PostMapping("/drives")
    Drive createDrive(@Valid @RequestBody NewDrive r) {
        Drive d = new Drive();
        d.setCompany(r.company());
        d.setJobRole(r.jobRole());
        d.setMinCgpa(r.minCgpa());
        d.setMaxBacklogs(r.maxBacklogs());
        d.setBranches(r.branches());
        return service.createDrive(d);
    }

    @GetMapping("/drives/{id}/slots")
    List<InterviewSlot> slots(@PathVariable Long id) { return service.listSlots(id); }

    @PostMapping("/drives/{id}/slots")
    InterviewSlot createSlot(@PathVariable Long id, @Valid @RequestBody NewSlot r) {
        return service.createSlot(id, r.startsAt(), r.capacity());
    }

    @PostMapping("/drives/{id}/apply")
    Application apply(@PathVariable Long id, Principal me) { return service.apply(me.getName(), id); }

    @GetMapping("/drives/{id}/applications")
    List<Application> forDrive(@PathVariable Long id) { return service.forDrive(id); }

    @GetMapping("/applications/mine")
    List<Application> mine(Principal me) { return service.mine(me.getName()); }

    @PostMapping("/applications/{id}/book/{slotId}")
    Application book(@PathVariable Long id, @PathVariable Long slotId, Principal me) {
        return service.book(me.getName(), id, slotId);
    }

    @PatchMapping("/applications/{id}/status")
    Application status(@PathVariable Long id, @RequestParam Application.Status value) {
        return service.changeStatus(id, value);
    }
}

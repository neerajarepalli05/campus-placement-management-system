package com.neeraj.placement.repository;

import com.neeraj.placement.model.InterviewSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SlotRepository extends JpaRepository<InterviewSlot, Long> {
    List<InterviewSlot> findByDriveId(Long driveId);
}

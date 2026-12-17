package com.neeraj.placement.repository;

import com.neeraj.placement.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByStudentIdAndDriveId(Long studentId, Long driveId);
    List<Application> findByStudentEmail(String email);
    List<Application> findByDriveId(Long driveId);
}

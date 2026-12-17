package com.neeraj.placement;

import com.neeraj.placement.model.*;
import com.neeraj.placement.repository.*;
import com.neeraj.placement.service.PlacementService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlacementServiceTest {
    @Mock UserRepository users;
    @Mock DriveRepository drives;
    @Mock SlotRepository slots;
    @Mock ApplicationRepository applications;
    @InjectMocks PlacementService service;

    private void given(double cgpa) {
        User u = new User();
        u.setId(1L);
        u.setBranch("CSE");
        u.setCgpa(cgpa);
        Drive d = new Drive();
        d.setBranches("CSE");
        d.setMinCgpa(7);
        when(users.findByEmail("a@b.com")).thenReturn(Optional.of(u));
        when(drives.findById(5L)).thenReturn(Optional.of(d));
    }

    @Test
    void blocksIneligibleStudent() {
        given(6);
        assertThrows(ResponseStatusException.class, () -> service.apply("a@b.com", 5L));
    }

    @Test
    void blocksDuplicateApplication() {
        given(8);
        when(applications.existsByStudentIdAndDriveId(1L, 5L)).thenReturn(true);
        assertThrows(ResponseStatusException.class, () -> service.apply("a@b.com", 5L));
    }

    @Test
    void blocksFullSlot() {
        User u = new User();
        u.setEmail("a@b.com");
        Drive d = new Drive();
        d.setId(5L);
        Application a = new Application();
        a.setStudent(u);
        a.setDrive(d);
        a.setStatus(Application.Status.SHORTLISTED);
        InterviewSlot s = new InterviewSlot();
        s.setDrive(d);
        s.setCapacity(1);
        s.setBooked(1);
        when(applications.findById(2L)).thenReturn(Optional.of(a));
        when(slots.findById(3L)).thenReturn(Optional.of(s));
        assertThrows(ResponseStatusException.class, () -> service.book("a@b.com", 2L, 3L));
    }
}

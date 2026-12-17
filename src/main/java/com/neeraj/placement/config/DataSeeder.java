package com.neeraj.placement.config;

import com.neeraj.placement.model.*;
import com.neeraj.placement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final DriveRepository drives;
    private final PasswordEncoder encoder;

    @Value("${app.officer-password}") private String officerPassword;
    @Value("${app.student-password}") private String studentPassword;

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;
        save("officer@demo.com", officerPassword, User.Role.OFFICER);
        save("student@demo.com", studentPassword, User.Role.STUDENT);

        Drive d = new Drive();
        d.setCompany("Demo Tech");
        d.setJobRole("Java Developer");
        d.setMinCgpa(7.0);
        d.setMaxBacklogs(0);
        d.setBranches("CSE,IT");
        drives.save(d);
    }

    private void save(String email, String password, User.Role role) {
        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(password));
        u.setRole(role);
        u.setBranch("CSE");
        u.setCgpa(8.5);
        users.save(u);
    }
}

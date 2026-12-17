package com.neeraj.placement.service;

import com.neeraj.placement.model.User;
import com.neeraj.placement.repository.UserRepository;
import com.neeraj.placement.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@Service @RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public User register(String email, String password, String branch, double cgpa, int backlogs) {
        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(password));
        u.setRole(User.Role.STUDENT); // nobody can self-register as officer
        u.setBranch(branch);
        u.setCgpa(cgpa);
        u.setBacklogs(backlogs);
        return users.save(u);
    }

    public Map<String, String> login(String email, String password) {
        User u = users.findByEmail(email)
                .filter(x -> encoder.matches(password, x.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return Map.of("token", jwt.create(u), "role", u.getRole().name());
    }
}

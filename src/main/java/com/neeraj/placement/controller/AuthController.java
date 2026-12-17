package com.neeraj.placement.controller;

import com.neeraj.placement.model.User;
import com.neeraj.placement.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {
    private final AuthService auth;

    record Register(@Email @NotBlank String email, @Size(min = 8) @NotNull String password,
                    @NotBlank String branch, @DecimalMin("0") @DecimalMax("10") double cgpa,
                    @Min(0) int backlogs) {}
    record Login(@NotBlank String email, @NotBlank String password) {}

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    User register(@Valid @RequestBody Register r) {
        return auth.register(r.email(), r.password(), r.branch(), r.cgpa(), r.backlogs());
    }

    @PostMapping("/login")
    Map<String, String> login(@Valid @RequestBody Login r) {
        return auth.login(r.email(), r.password());
    }
}

package com.neeraj.placement.security;

import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, JwtService jwt) throws Exception {
        return http
            .csrf(c -> c.disable()) // token is sent in a header, not a cookie
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/", "/*.html", "/css/**", "/js/**", "/error", "/api/auth/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/drives", "/api/drives/*/slots").hasRole("OFFICER")
                .requestMatchers(HttpMethod.GET, "/api/drives/*/applications").hasRole("OFFICER")
                .requestMatchers(HttpMethod.PATCH, "/api/applications/*/status").hasRole("OFFICER")
                .requestMatchers(HttpMethod.POST, "/api/drives/*/apply", "/api/applications/*/book/*").hasRole("STUDENT")
                .requestMatchers("/api/applications/mine").hasRole("STUDENT")
                .anyRequest().authenticated())
            .addFilterBefore(new JwtFilter(jwt), UsernamePasswordAuthenticationFilter.class)
            .build();
    }
}

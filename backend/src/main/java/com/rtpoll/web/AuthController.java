package com.rtpoll.web;

import com.rtpoll.security.JwtService;
import com.rtpoll.service.OrganizerService;
import com.rtpoll.web.dto.AuthDtos.LoginRequest;
import com.rtpoll.web.dto.AuthDtos.RegisterRequest;
import com.rtpoll.web.dto.AuthDtos.AuthResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final OrganizerService organizerService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(OrganizerService organizerService, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.organizerService = organizerService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Validated @RequestBody RegisterRequest request) {
        organizerService.register(request.email(), request.password());
        String token = jwtService.generateToken(request.email(), Map.of("role", "ORGANIZER"));
        return ResponseEntity.ok(new AuthResponse(token));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Validated @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.email(), request.password()
        ));
        String token = jwtService.generateToken(request.email(), Map.of("role", "ORGANIZER"));
        return ResponseEntity.ok(new AuthResponse(token));
    }
}



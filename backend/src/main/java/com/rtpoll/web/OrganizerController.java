package com.rtpoll.web;

import com.rtpoll.domain.Question;
import com.rtpoll.domain.Session;
import com.rtpoll.repository.SessionRepository;
import com.rtpoll.service.SessionService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizer")
public class OrganizerController {

    private final SessionService sessionService;
    private final SessionRepository sessionRepository;

    public OrganizerController(SessionService sessionService, SessionRepository sessionRepository) {
        this.sessionService = sessionService;
        this.sessionRepository = sessionRepository;
    }

    @PostMapping("/sessions")
    public ResponseEntity<Session> createSession(Authentication auth, @RequestParam @NotBlank String title) {
        String email = auth.getName();
        if (email == null || email.isBlank()) {
            return ResponseEntity.status(401).build();
        }
        Session s = sessionService.createSessionByEmail(email, title);
        return ResponseEntity.ok(s);
    }

    @PostMapping("/sessions/{id}/start")
    public ResponseEntity<Void> start(@PathVariable Long id) {
        sessionService.startSession(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/sessions/{id}/stop")
    public ResponseEntity<Void> stop(@PathVariable Long id) {
        sessionService.stopSession(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/sessions/{id}/questions")
    public ResponseEntity<Question> addQuestion(@PathVariable Long id, @RequestParam String text, @RequestBody List<String> options) {
        Question q = sessionService.addQuestion(id, text, options);
        return ResponseEntity.ok(q);
    }
}



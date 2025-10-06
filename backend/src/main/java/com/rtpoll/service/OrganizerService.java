package com.rtpoll.service;

import com.rtpoll.domain.Organizer;
import com.rtpoll.repository.OrganizerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizerService {

    private final OrganizerRepository organizerRepository;
    private final PasswordEncoder passwordEncoder;

    public OrganizerService(OrganizerRepository organizerRepository, PasswordEncoder passwordEncoder) {
        this.organizerRepository = organizerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Organizer register(String email, String rawPassword) {
        if (organizerRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already in use");
        }
        Organizer o = new Organizer();
        o.setEmail(email);
        o.setPasswordHash(passwordEncoder.encode(rawPassword));
        return organizerRepository.save(o);
    }
}



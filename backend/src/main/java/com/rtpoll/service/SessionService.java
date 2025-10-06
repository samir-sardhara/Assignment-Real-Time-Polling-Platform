package com.rtpoll.service;

import com.rtpoll.domain.*;
import com.rtpoll.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final OrganizerRepository organizerRepository;

    public SessionService(SessionRepository sessionRepository, QuestionRepository questionRepository, OptionRepository optionRepository, OrganizerRepository organizerRepository) {
        this.sessionRepository = sessionRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.organizerRepository = organizerRepository;
    }

    @Transactional
    public Session createSession(Long organizerId, String title) {
        Organizer organizer = organizerRepository.findById(organizerId)
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found"));
        Session session = new Session();
        session.setOrganizer(organizer);
        session.setTitle(title);
        session.setJoinCode(generateJoinCode());
        return sessionRepository.save(session);
    }

    @Transactional
    public Session createSessionByEmail(String email, String title) {
        Organizer organizer = organizerRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found"));
        Session session = new Session();
        session.setOrganizer(organizer);
        session.setTitle(title);
        session.setJoinCode(generateJoinCode());
        return sessionRepository.save(session);
    }

    @Transactional
    public void startSession(Long sessionId) {
        Session s = sessionRepository.findById(sessionId).orElseThrow();
        s.setActive(true);
    }

    @Transactional
    public void stopSession(Long sessionId) {
        Session s = sessionRepository.findById(sessionId).orElseThrow();
        s.setActive(false);
    }

    @Transactional
    public Question addQuestion(Long sessionId, String text, List<String> optionTexts) {
        Session s = sessionRepository.findById(sessionId).orElseThrow();
        Question q = new Question();
        q.setSession(s);
        q.setText(text);
        q = questionRepository.save(q);
        for (String ot : optionTexts) {
            Option o = new Option();
            o.setQuestion(q);
            o.setText(ot);
            optionRepository.save(o);
        }
        return q;
    }

    public Session requireActiveByJoinCode(String joinCode) {
        Session s = sessionRepository.findByJoinCode(joinCode).orElseThrow();
        if (!s.isActive()) throw new IllegalStateException("Session not active");
        return s;
    }

    private String generateJoinCode() {
        SecureRandom rnd = new SecureRandom();
        byte[] bytes = new byte[4];
        rnd.nextBytes(bytes);
        String code = HexFormat.of().formatHex(bytes).toUpperCase();
        // Ensure uniqueness
        if (sessionRepository.existsByJoinCode(code)) {
            return generateJoinCode();
        }
        return code;
    }
}



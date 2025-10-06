package com.rtpoll.web;

import com.rtpoll.domain.Option;
import com.rtpoll.domain.Question;
import com.rtpoll.domain.Session;
import com.rtpoll.repository.SessionRepository;
import org.springframework.context.event.EventListener;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/results")
public class ResultsController {

    private final SessionRepository sessionRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public ResultsController(SessionRepository sessionRepository, SimpMessagingTemplate messagingTemplate) {
        this.sessionRepository = sessionRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @GetMapping("/sessions/{joinCode}")
    public ResponseEntity<Map<String, Object>> getResults(@PathVariable String joinCode) {
        Session s = sessionRepository.findByJoinCode(joinCode).orElseThrow();
        Map<String, Object> payload = buildResultsPayload(s);
        return ResponseEntity.ok(payload);
    }

    @EventListener
    public void onVoteRecorded(com.rtpoll.service.VoteService.VoteRecordedEvent event) {
        sessionRepository.findById(event.sessionId()).ifPresent(s -> {
            Map<String, Object> payload = buildResultsPayload(s);
            messagingTemplate.convertAndSend("/topic/results." + s.getJoinCode(), payload);
        });
    }

    private Map<String, Object> buildResultsPayload(Session s) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("session", s.getJoinCode());
        List<Map<String, Object>> questions = new java.util.ArrayList<>();
        for (Question q : s.getQuestions()) {
            Map<String, Object> qm = new HashMap<>();
            qm.put("id", q.getId());
            qm.put("text", q.getText());
            List<Map<String, Object>> opts = new java.util.ArrayList<>();
            for (Option o : q.getOptions()) {
                Map<String, Object> om = new HashMap<>();
                om.put("id", o.getId());
                om.put("text", o.getText());
                om.put("votes", o.getVoteCount());
                opts.add(om);
            }
            qm.put("options", opts);
            questions.add(qm);
        }
        payload.put("questions", questions);
        return payload;
    }
}



package com.rtpoll.service;

import com.rtpoll.domain.*;
import com.rtpoll.repository.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class VoteService {

    private final VoteRepository voteRepository;
    private final SessionRepository sessionRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final ApplicationEventPublisher events;

    public VoteService(VoteRepository voteRepository, SessionRepository sessionRepository, QuestionRepository questionRepository, OptionRepository optionRepository, ApplicationEventPublisher events) {
        this.voteRepository = voteRepository;
        this.sessionRepository = sessionRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.events = events;
    }

    public boolean hasVoted(Session session, String participantId) {
        return voteRepository.existsBySessionAndParticipantId(session, participantId);
    }

    @Async
    @Transactional
    public void processVoteAsync(Long sessionId, String participantId, Map<Long, Long> questionIdToOptionId) {
        Session session = sessionRepository.findById(sessionId).orElseThrow();
        if (!session.isActive()) return;
        if (voteRepository.existsBySessionAndParticipantId(session, participantId)) return;

        Vote vote = new Vote();
        vote.setSession(session);
        vote.setParticipantId(participantId);
        vote = voteRepository.save(vote);

        // Validate and increment counts
        for (Map.Entry<Long, Long> e : questionIdToOptionId.entrySet()) {
            Long questionId = e.getKey();
            Long optionId = e.getValue();
            Question q = questionRepository.findById(questionId).orElseThrow();
            if (!q.getSession().getId().equals(sessionId)) continue;
            Option opt = optionRepository.findById(optionId).orElseThrow();
            if (!opt.getQuestion().getId().equals(questionId)) continue;
            opt.setVoteCount(opt.getVoteCount() + 1);
        }

        // Publish event for real-time updates
        events.publishEvent(new VoteRecordedEvent(this, sessionId));
    }

    public record VoteRecordedEvent(Object source, Long sessionId) {}
}



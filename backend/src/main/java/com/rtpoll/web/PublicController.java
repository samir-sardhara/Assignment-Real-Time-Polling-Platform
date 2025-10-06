package com.rtpoll.web;

import com.rtpoll.domain.Option;
import com.rtpoll.domain.Question;
import com.rtpoll.domain.Session;
import com.rtpoll.repository.SessionRepository;
import com.rtpoll.service.SessionService;
import com.rtpoll.service.VoteService;
import com.rtpoll.web.dto.PublicDtos.OptionDto;
import com.rtpoll.web.dto.PublicDtos.QuestionDto;
import com.rtpoll.web.dto.PublicDtos.SessionDto;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final SessionRepository sessionRepository;
    private final SessionService sessionService;
    private final VoteService voteService;
    private final SimpMessagingTemplate messagingTemplate;

    public PublicController(SessionRepository sessionRepository, SessionService sessionService, VoteService voteService, SimpMessagingTemplate messagingTemplate) {
        this.sessionRepository = sessionRepository;
        this.sessionService = sessionService;
        this.voteService = voteService;
        this.messagingTemplate = messagingTemplate;
    }

    @GetMapping("/sessions/{joinCode}")
    public ResponseEntity<SessionDto> getSession(@PathVariable String joinCode) {
        Session s = sessionRepository.findWithQuestionsByJoinCode(joinCode)
                .orElseThrow();
        if (!s.isActive()) {
            return ResponseEntity.status(409).build();
        }
        List<QuestionDto> qDtos = s.getQuestions().stream().map(q -> new QuestionDto(
                q.getId(),
                q.getText(),
                q.getOptions().stream().map(o -> new OptionDto(o.getId(), o.getText(), o.getVoteCount())).toList()
        )).toList();
        SessionDto dto = new SessionDto(s.getId(), s.getTitle(), s.getJoinCode(), s.isActive(), qDtos);
        return ResponseEntity.ok(dto);
    }

    public record VoteRequest(@NotBlank String participantId, Map<Long, Long> answers) {}

    @PostMapping("/sessions/{joinCode}/vote")
    public ResponseEntity<Void> vote(@PathVariable String joinCode, @RequestBody VoteRequest request) {
        Session s = sessionService.requireActiveByJoinCode(joinCode);
        // immediate response to client
        ResponseEntity<Void> accepted = ResponseEntity.accepted().build();
        // async
        Map<Long, Long> answers = request.answers() != null ? request.answers() : new HashMap<>();
        voteService.processVoteAsync(s.getId(), request.participantId(), answers);
        return accepted;
    }
}



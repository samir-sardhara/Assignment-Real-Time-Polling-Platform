package com.rtpoll.repository;

import com.rtpoll.domain.Session;
import com.rtpoll.domain.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VoteRepository extends JpaRepository<Vote, Long> {
    Optional<Vote> findBySessionAndParticipantId(Session session, String participantId);
    boolean existsBySessionAndParticipantId(Session session, String participantId);
}



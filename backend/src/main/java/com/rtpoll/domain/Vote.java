package com.rtpoll.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "votes", indexes = {
        @Index(name = "idx_vote_session_participant", columnList = "session_id,participant_id", unique = true)
})
@Getter
@Setter
public class Vote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Session session;

    @Column(name = "participant_id", nullable = false, length = 64)
    private String participantId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}



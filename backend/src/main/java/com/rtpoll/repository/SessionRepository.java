package com.rtpoll.repository;

import com.rtpoll.domain.Session;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Long> {
    Optional<Session> findByJoinCode(String joinCode);
    boolean existsByJoinCode(String joinCode);

    @EntityGraph(attributePaths = {"questions", "questions.options"})
    Optional<Session> findWithQuestionsByJoinCode(String joinCode);
}



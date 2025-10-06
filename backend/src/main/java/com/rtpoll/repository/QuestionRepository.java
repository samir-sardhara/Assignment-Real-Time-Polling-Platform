package com.rtpoll.repository;

import com.rtpoll.domain.Question;
import com.rtpoll.domain.Session;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findBySession(Session session);
}



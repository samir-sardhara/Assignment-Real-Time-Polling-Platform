package com.rtpoll.repository;

import com.rtpoll.domain.Option;
import com.rtpoll.domain.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OptionRepository extends JpaRepository<Option, Long> {
    List<Option> findByQuestion(Question question);
}



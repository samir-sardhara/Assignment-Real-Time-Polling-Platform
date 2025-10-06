package com.rtpoll.web.dto;

import java.util.List;

public class PublicDtos {
    public record OptionDto(Long id, String text, long voteCount) {}
    public record QuestionDto(Long id, String text, List<OptionDto> options) {}
    public record SessionDto(Long id, String title, String joinCode, boolean active, List<QuestionDto> questions) {}
}


